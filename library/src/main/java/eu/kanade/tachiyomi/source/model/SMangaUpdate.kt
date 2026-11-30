package eu.kanade.tachiyomi.source.model

import eu.kanade.tachiyomi.annotations.PreviewApi

@Suppress("Unused")
class SMangaUpdate(val manga: SManga, val chapters: List<SChapter>) {

    /**
     * An update that also carries manga related to [manga].
     *
     * On an app without it, this falls back to the constructor matching the leading parameters,
     * `SMangaUpdate(manga, chapters)`, and [related] is dropped.
     *
     * @param related manga related to [manga], or `null` if the source doesn't provide related manga. An empty list
     * means the source found none.
     */
    @PreviewApi(since = "1.7-preview")
    constructor(manga: SManga, chapters: List<SChapter>, related: List<SManga>?) : this(manga, chapters)

    /**
     * Returns manga related to [manga], fetched only when the app asks for them. `null` if the source doesn't
     * provide related manga; an empty list means it found none.
     *
     * On an app without it, reading it gives `null`.
     */
    @get:PreviewApi(since = "1.7-preview")
    val related: (suspend () -> List<SManga>)?
        get() = throw Exception("Stub!")
}
