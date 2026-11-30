# 📚 TachiyomiX

Tachiyomi-based extensions library used in [Mihon](https://github.com/mihonapp/mihon).

## 📦 Usage

Add `jitpack.io` repository to your root `build.gradle.kts` file:
```kotlin
dependencyResolutionManagement {
    repositories {
        maven(url = "https://www.jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    compileOnly("com.github.mihonapp:tachiyomix:1.6")
}
```
> [!NOTE]
>
> `compileOnly` is used because `tachiyomix` provides stub interfaces only. The actual implementations are included in the host app.

## 🔧 App Dependency Requirements

Host apps using `tachiyomix` must include the following dependencies (or newer compatible versions) to ensure compatibility with version **1.6**:

| Dependency            | Artifact(s)                                                                                                                                                                 | Version  |
|-----------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------|
| Kotlin                | `org.jetbrains.kotlin:kotlin-stdlib`                                                                                                                                        | `2.4.0`  |
| kotlinx.coroutines    | `org.jetbrains.kotlinx:kotlinx-coroutines-core`                                                                                                                             | `1.10.2` |
| kotlinx.serialization | `org.jetbrains.kotlinx:kotlinx-serialization-json` <br> `org.jetbrains.kotlinx:kotlinx-serialization-json-okio` <br> `org.jetbrains.kotlinx:kotlinx-serialization-protobuf` | `1.7.3`  |
| OkHttp                | `com.squareup.okhttp3:okhttp` <br> `com.squareup.okhttp3:okhttp-brotli` <br> `com.squareup.okhttp3:okhttp-zstd`                                                             | `5.4.0`  |
| jsoup                 | `org.jsoup:jsoup`                                                                                                                                                           | `1.22.2` |
| Injekt                | `com.github.mihonapp:injekt`                                                                                                                                                | `1.0.0`  |

## 🧪 Preview API

Members and types annotated `@PreviewApi` are new API that apps implement on their own schedule. They ship
inside the current lib version; `libVersion` doesn't change.

**Extensions**: an app without a preview member doesn't have it at all, and a direct use fails there with
`NoSuchMethodError` or `NoClassDefFoundError`. An extension therefore uses a preview member only through a guard that
checks once whether the app has it and otherwise falls back to the member's absent value; keiyoushi's core provides
that guard. The absent values:

- a setter or `Unit` function does nothing;
- a getter or function gives `null` for a nullable type, an empty `List`/`Set`/`Map`, `false` or `0`, or for a
  non-null `String`, enum or sealed type the value named by `@PreviewApi(absent = ...)`;
- a preview constructor falls back to the existing constructor matching its leading parameters, the extra arguments
  dropped;
- a function of a preview service the app lacks entirely (`ImageDecoder`) throws the exception its documentation
  names (`IOException`);
- an open method the extension overrides is never called;
- a preview value type (enum, data class, sealed type) has no class on such an app, so the guard holds the value in
  its own type;
- a preview interface, and a source implementing it, takes effect only on apps that have the interface.

**Members**:

| Member | Type | Meaning | Absent | From |
|---|---|---|---|---|
| [`Source.language`](library/src/main/java/eu/kanade/tachiyomi/source/Source.kt) | `String` | Primary language of the source (BCP 47) | `""` for the inherited default; overrides unaffected | tachiyomix 1.7.0-pr1 |
| [`SManga.altTitles`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `List<String>` | Alternative titles | empty | tachiyomix 1.7.0-pr1 |
| [`SManga.banner`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `String?` | Banner image URL | `null` | tachiyomix 1.7.0-pr1 |
| [`SManga.language`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `String?` | Primary language of the manga (BCP 47) | `null` | tachiyomix 1.7.0-pr1 |
| [`SManga.sexualContent`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `SManga.SexualContent` | Sexual content level, `Safe` to `Pornographic` | `Safe` | tachiyomix 1.7.0-pr1 |
| [`SManga.score`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `Int?` | Rating as a percentile | `null` | tachiyomix 1.7.0-pr1 |
| [`SManga.genres`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `List<String>` | Genres, one per item | empty | tachiyomix 1.7.0-pr1 |
| [`SManga.readingMode`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `SManga.ReadingMode?` | Preferred reading mode | `null` | tachiyomix 1.7.0-pr1 |
| [`SChapter.number`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `String?` | Chapter number | `null` | tachiyomix 1.7.0-pr1 |
| [`SChapter.volume`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `String?` | Volume number | `null` | tachiyomix 1.7.0-pr1 |
| [`SChapter.scanlators`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `List<String>` | Scanlators, one per item | empty | tachiyomix 1.7.0-pr1 |
| [`SChapter.language`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `String?` | Language of the chapter (BCP 47) | `null` | tachiyomix 1.7.0-pr1 |
| [`SChapter.contentAccess`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `SChapter.ContentAccess` | Open, unlocked, locked or scheduled to unlock | `Open` | tachiyomix 1.7.0-pr1 |
| [`SChapter.note`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `String?` | Note shown with the chapter | `null` | tachiyomix 1.7.0-pr1 |
| [`SChapter.thumbnail`](library/src/main/java/eu/kanade/tachiyomi/source/model/SChapter.kt) | `ThumbnailInfo?` | Chapter thumbnail | `null` | [tachiyomix #41](https://github.com/mihonapp/tachiyomix/pull/41) |
| [`SManga.DROPPED, SManga.UPCOMING`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `Int` constants | New `status` values | inlined | [tachiyomix #38](https://github.com/mihonapp/tachiyomix/pull/38) |
| [`SMangaUpdate(manga, chapters, related)`](library/src/main/java/eu/kanade/tachiyomi/source/model/SMangaUpdate.kt) | constructor | Update carrying related manga | `SMangaUpdate(manga, chapters)` | [tachiyomix #37](https://github.com/mihonapp/tachiyomix/pull/37) |
| [`SMangaUpdate.related`](library/src/main/java/eu/kanade/tachiyomi/source/model/SMangaUpdate.kt) | `(suspend () -> List<SManga>)?` | Related manga, fetched on demand | `null` | [tachiyomix #37](https://github.com/mihonapp/tachiyomix/pull/37) |
| [`Source.getMigrations`](library/src/main/java/eu/kanade/tachiyomi/source/Source.kt) | `List<Migration>` | Self-migrations of library entries | never called | [tachiyomix #31](https://github.com/mihonapp/tachiyomix/pull/31) |
| [`tachiyomix.source.Migration`](library/src/main/java/tachiyomix/source/Migration.kt) | interface | One self-migration step | takes effect only on apps that have it | [tachiyomix #31](https://github.com/mihonapp/tachiyomix/pull/31) |
| [`ResolvableSource`](library/src/main/java/eu/kanade/tachiyomi/source/ResolvableSource.kt) | interface | Source that resolves a URL to a manga or chapter | takes effect only on apps that have it | [tachiyomix #18](https://github.com/mihonapp/tachiyomix/pull/18) |
| [`HttpSource.getFullChapter`](library/src/main/java/eu/kanade/tachiyomi/source/online/HttpSource.kt) | `suspend (SChapter) -> Response` | Chapter as one archive file | never called | [tachiyomix #17](https://github.com/mihonapp/tachiyomix/pull/17) |
| [`ImageDecoder.decode`](library/src/main/java/eu/kanade/tachiyomi/util/ImageDecoder.kt) | `(InputStream) -> Bitmap` | Decode with the app's image decoder | throws `IOException` | [tachiyomix #39](https://github.com/mihonapp/tachiyomix/pull/39) |
| [`SManga.originalLanguage`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `String?` | Language of original publication (BCP 47) | `null` | keiyoushi |
| [`SManga.rating`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `SManga.Rating?` | Site rating on its own scale, with votes | `null` | keiyoushi |
| [`SManga.trackers`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `Map<String, String>` | Tracker ids, keyed by tracker | empty | keiyoushi |
| [`SManga.links`](library/src/main/java/eu/kanade/tachiyomi/source/model/SManga.kt) | `List<SManga.Link>` | The site's links for the series | empty | keiyoushi |
| [`Page.backgroundMusicUrl`](library/src/main/java/eu/kanade/tachiyomi/source/model/Page.kt) | `String?` | Audio to play while the page is shown | `null` | keiyoushi |

**Apps** support a preview member by having it: declare it on the same type with the same name and JVM signature
as this stub, and follow its documented contract. No handshake or capability list. Apps adopt members one at a
time. A member on a type extensions extend or implement (`Source`, `CatalogueSource`, `HttpSource`, any interface
with a default) needs a default implementation in the app: extensions built before the member don't override it,
and an abstract declaration throws `AbstractMethodError` on them. Preview members mirror `tachiyomix` 1.7 where it
has them, so an app built on `tachiyomix` 1.7 already has those.

An app that declares a preview member presents its value to the user; sources may then leave that value out of
other text, such as the description.

**Graduation**: once every supported app has a member, `@PreviewApi` comes off and it becomes regular API.
`PreviewApi` stays in the class files (binary retention) on the class, constructor, function, property accessor or
constant;
`PreviewApiTest` checks the published classes for it against the stable API in `library/src/test/resources/stable.api`.

## 📄 License

TachiyomiX is distributed under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).
