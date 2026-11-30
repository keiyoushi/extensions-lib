package eu.kanade.tachiyomi.annotations

import org.junit.Assert.assertTrue
import org.junit.Test
import org.objectweb.asm.AnnotationVisitor
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.FieldVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Checks the release AAR's classes: every public or protected class and member that isn't in the stable API
 * ([STABLE_API], the 1.6 dump) carries [PreviewApi] in its own bytecode, or belongs to a class that does.
 * To graduate a member, add it to the stable API.
 */
class PreviewApiTest {

    private class ClassInfo(
        val name: String,
        val access: Int,
        val preview: Boolean,
        val members: List<Member>,
    )

    private class Member(val key: String, val access: Int, val preview: Boolean)

    private val annotationDesc = "L$ANNOTATION;"

    @Test
    fun previewMembersCarryTheAnnotation() {
        val stable = stableApi()
        val classes = readClasses().associateBy { it.name }
        assertTrue("no classes read", classes.size > 20)

        fun inPreviewClass(name: String): Boolean {
            var current: String? = name
            while (current != null) {
                if (classes[current]?.preview == true) return true
                current = current.substringBeforeLast('$', "").ifEmpty { null }
            }
            return false
        }

        val missing = mutableListOf<String>()
        var previewCount = 0
        for (cls in classes.values) {
            if (!cls.access.isApi() || cls.access and Opcodes.ACC_SYNTHETIC != 0 || cls.name == ANNOTATION) continue
            if (inPreviewClass(cls.name)) {
                previewCount++
                continue
            }
            if (cls.name !in stable.keys) {
                missing += "class ${cls.name}"
                continue
            }
            val stableMembers = stable.getValue(cls.name)
            for (member in cls.members) {
                if (!member.access.isApi() || member.access and SYNTHETIC_OR_BRIDGE != 0) continue
                if (member.preview) {
                    previewCount++
                    continue
                }
                if (member.key in stableMembers) continue
                missing += "${cls.name}.${member.key}"
            }
        }
        assertTrue("not in the stable API and not @PreviewApi:\n" + missing.joinToString("\n"), missing.isEmpty())
        assertTrue("no @PreviewApi members found", previewCount > 0)
    }

    @Test
    fun bridgesOfPreviewDefaultsCarryTheAnnotation() {
        val classes = readClasses().associateBy { it.name }
        val expected = mapOf(
            "eu/kanade/tachiyomi/source/online/HttpSource" to listOf(
                "getLanguage ()Ljava/lang/String;",
                "getMigrations ()Ljava/util/List;",
            ),
            "eu/kanade/tachiyomi/source/Source\$DefaultImpls" to listOf(
                "getMigrations (Leu/kanade/tachiyomi/source/Source;)Ljava/util/List;",
            ),
            "eu/kanade/tachiyomi/source/CatalogueSource\$DefaultImpls" to listOf(
                "getLanguage (Leu/kanade/tachiyomi/source/CatalogueSource;)Ljava/lang/String;",
                "getMigrations (Leu/kanade/tachiyomi/source/CatalogueSource;)Ljava/util/List;",
            ),
        )
        val missing = expected.flatMap { (cls, keys) ->
            val members = classes.getValue(cls).members.associateBy { it.key }
            keys.filter { members[it]?.preview != true }.map { "$cls.$it" }
        }
        assertTrue("bridge without @PreviewApi:\n" + missing.joinToString("\n"), missing.isEmpty())
    }

    @Test
    fun noPreviewAnnotationOnPropertyHolders() {
        val misplaced = readClasses().flatMap { cls ->
            cls.members.filter { it.preview && it.key.substringBefore(' ').endsWith("\$annotations") }
                .map { "${cls.name}.${it.key}" }
        }
        assertTrue("@PreviewApi on a property instead of its accessors:\n" + misplaced.joinToString("\n"), misplaced.isEmpty())
    }

    private fun Int.isApi() = this and (Opcodes.ACC_PUBLIC or Opcodes.ACC_PROTECTED) != 0

    private fun stableApi(): Map<String, Set<String>> {
        val text = javaClass.classLoader!!.getResourceAsStream(STABLE_API)!!.bufferedReader().readText()
        val result = mutableMapOf<String, MutableSet<String>>()
        var current: MutableSet<String>? = null
        for (line in text.lines()) {
            val classMatch = CLASS_LINE.find(line)
            when {
                classMatch != null -> current = result.getOrPut(classMatch.groupValues[1]) { mutableSetOf() }

                line.startsWith("\t") -> {
                    val member = MEMBER_LINE.find(line) ?: continue
                    current?.add("${member.groupValues[1]} ${member.groupValues[2]}")
                }
            }
        }
        return result
    }

    private fun readClasses(): List<ClassInfo> {
        val aar = File(System.getProperty("previewApi.aar") ?: error("previewApi.aar not set"))
        val classesJar = ZipInputStream(aar.inputStream()).use { zip ->
            generateSequence { zip.nextEntry }.first { it.name == "classes.jar" }
            zip.readBytes()
        }
        val result = mutableListOf<ClassInfo>()
        ZipInputStream(classesJar.inputStream()).use { zip ->
            generateSequence { zip.nextEntry }.filter { it.name.endsWith(".class") }.forEach {
                result += readClass(zip.readBytes())
            }
        }
        return result
    }

    private fun readClass(bytes: ByteArray): ClassInfo {
        var name = ""
        var access = 0
        var preview = false
        val members = mutableListOf<Member>()
        ClassReader(bytes).accept(
            object : ClassVisitor(Opcodes.ASM9) {
                override fun visit(v: Int, acc: Int, n: String, s: String?, sup: String?, ifs: Array<out String>?) {
                    name = n
                    access = acc
                }

                override fun visitInnerClass(n: String, outer: String?, inner: String?, acc: Int) {
                    if (n == name) access = acc
                }

                override fun visitAnnotation(desc: String, visible: Boolean): AnnotationVisitor? {
                    if (desc == annotationDesc) preview = true
                    return null
                }

                override fun visitMethod(
                    acc: Int,
                    n: String,
                    desc: String,
                    s: String?,
                    e: Array<out String>?,
                ): MethodVisitor {
                    val index = members.size
                    members += Member("$n $desc", acc, preview = false)
                    return object : MethodVisitor(Opcodes.ASM9) {
                        override fun visitAnnotation(d: String, visible: Boolean): AnnotationVisitor? {
                            if (d == annotationDesc) {
                                members[index] = Member("$n $desc", acc, preview = true)
                            }
                            return null
                        }
                    }
                }

                override fun visitField(acc: Int, n: String, desc: String, s: String?, value: Any?): FieldVisitor {
                    val index = members.size
                    members += Member("$n $desc", acc, preview = false)
                    return object : FieldVisitor(Opcodes.ASM9) {
                        override fun visitAnnotation(d: String, visible: Boolean): AnnotationVisitor? {
                            if (d == annotationDesc) members[index] = Member("$n $desc", acc, preview = true)
                            return null
                        }
                    }
                }
            },
            ClassReader.SKIP_CODE,
        )
        return ClassInfo(name, access, preview, members)
    }

    private companion object {
        const val STABLE_API = "stable.api"
        const val ANNOTATION = "eu/kanade/tachiyomi/annotations/PreviewApi"
        const val SYNTHETIC_OR_BRIDGE = Opcodes.ACC_SYNTHETIC or Opcodes.ACC_BRIDGE
        val CLASS_LINE = Regex("""^public .*?class ([\w/$]+)""")
        val MEMBER_LINE = Regex("""(?:fun|field) (\S+) (\S+)$""")
    }
}
