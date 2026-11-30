package eu.kanade.tachiyomi.source.model

import eu.kanade.tachiyomi.annotations.PreviewApi
import eu.kanade.tachiyomi.source.Source
import kotlinx.serialization.json.JsonObject

@Suppress("UNUSED", "PropertyName")
interface SManga {

    var url: String

    var title: String

    var thumbnail_url: String?

    var artist: String?

    var author: String?

    var status: Int

    var description: String?

    var genre: String?

    var update_strategy: UpdateStrategy

    /**
     * Extra metadata associated with the manga.
     *
     * The JSON object is not visible to users and intended for internal or source-specific
     * purposes. Apps may define their own namespaced keys (e.g., `"mihon.*"`) for sources to populate.
     *
     * This allows apps to attach and ask for custom information without affecting the visible
     * manga data.
     *
     * @since tachiyomix 1.6
     */
    var memo: JsonObject

    var initialized: Boolean

    /**
     * Alternative titles for the manga.
     *
     * This list can include official translations, romanizations,
     * or other titles the series is known by in different regions or languages.
     *
     * On an app without it, setting it does nothing and reading it gives an empty list.
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var altTitles: List<String>

    /**
     * URL of the manga's banner image.
     *
     * Typically, a wide image shown in headers or detailed views.
     * May be `null` if the source does not provide one.
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var banner: String?

    /**
     * Primary language of the manga.
     *
     * Expected to be a valid IETF BCP 47 language tag, for example:
     * * `"en"` → English
     * * `"en-US"` → English (United States)
     * * `"zh-Hant"` → Traditional Chinese
     * * `"es-419"` → Spanish (Latin America)
     * * `"mul"` → Multiple languages
     * * `"und"` → Undetermined
     *
     * If [Source.language] is not `"mul"`, any non-null value must match it.
     * A `null` value should be treated as [Source.language].
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     *
     * @see Source.language
     * @see SChapter.language
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var language: String?

    /**
     * Language the series was originally published in, as an IETF BCP 47 tag, for example `"ja"`, `"ko"` or
     * `"zh"`. Independent of [language], the language the source serves it in. `null` if unknown.
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     */
    @get:PreviewApi(since = "1.7-preview")
    @set:PreviewApi(since = "1.7-preview")
    var originalLanguage: String?

    /**
     * Sexual content rating of the manga.
     *
     * Indicates how suitable the manga's content is for different audiences, from [SexualContent.Safe] for no
     * sexual content to [SexualContent.Pornographic] for explicit content. Mostly relevant for sources with an
     * `isNsfw` marker.
     *
     * Defaults to [SexualContent.Safe].
     *
     * On an app without it, setting it does nothing and reading it gives [SexualContent.Safe].
     */
    @get:PreviewApi(since = "1.7.0-pr1", absent = "Safe")
    @set:PreviewApi(since = "1.7.0-pr1")
    var sexualContent: SexualContent

    /**
     * Source-provided rating score for the manga.
     *
     * Must be a percentile value (e.g., between 0 and 100).
     * `null` if no rating is available.
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     *
     * @see rating
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var score: Int?

    /**
     * Manga genres, one per item.
     *
     * On an app without it, setting it does nothing and reading it gives an empty list.
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var genres: List<String>

    /**
     * Preferred reading mode provided by the source, or the majority from the source.
     *
     * Leave it `null` if the source provides entries of various modes and doesn't provide explicit data.
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     */
    @get:PreviewApi(since = "1.7.0-pr1")
    @set:PreviewApi(since = "1.7.0-pr1")
    var readingMode: ReadingMode?

    /**
     * The site's rating of the manga, on the site's own scale. `null` if the site gives none.
     *
     * [score] holds the same rating as a percentile; a source sets both.
     *
     * On an app without it, setting it does nothing and reading it gives `null`.
     */
    @get:PreviewApi(since = "1.7-preview")
    @set:PreviewApi(since = "1.7-preview")
    var rating: Rating?

    /**
     * The manga's ids on trackers, keyed by tracker, e.g. `{"anilist": "30002", "myanimelist": "2"}`.
     *
     * Keys are lowercase tracker names. Known keys: `anilist`, `myanimelist`, `kitsu` (numeric id or slug),
     * `mangaupdates` (base-36 id, or the old numeric one), `animeplanet` (slug), `mangabaka`, `shikimori`,
     * `novelupdates` (slug). Values are not empty.
     *
     * On an app without it, setting it does nothing and reading it gives an empty map.
     */
    @get:PreviewApi(since = "1.7-preview")
    @set:PreviewApi(since = "1.7-preview")
    var trackers: Map<String, String>

    /**
     * The site's links for the manga, in the site's order, e.g. the original publication, official
     * translations, stores.
     *
     * On an app without it, setting it does nothing and reading it gives an empty list.
     */
    @get:PreviewApi(since = "1.7-preview")
    @set:PreviewApi(since = "1.7-preview")
    var links: List<Link>

    /**
     * Sexual content level of a manga.
     */
    @PreviewApi(since = "1.7.0-pr1")
    enum class SexualContent {
        /** No sexual themes, nudity or innuendo. */
        Safe,

        /** Innuendo, fanservice or swimwear, with intimacy only implied. */
        Suggestive,

        /** Partial nudity and obscured sex scenes. */
        Sensual,

        /** Full nudity and graphic sex scenes, short of showing penetration. */
        Erotic,

        /** Explicit sex acts made mainly for arousal. */
        Pornographic,
    }

    /**
     * Reading mode a source prefers for a manga.
     */
    @PreviewApi(since = "1.7.0-pr1")
    enum class ReadingMode {
        /** Pages read from right to left, as in most manga. */
        RightToLeft,

        /** Pages read from left to right, as in most comics. */
        LeftToRight,

        /** One continuous vertical strip, as in most webtoons. */
        LongStrip,
    }

    /**
     * A rating as the site gives it.
     *
     * @property value the rating, from 0 to [max].
     * @property max top of the scale, e.g. 5, 10 or 100. Greater than 0.
     * @property votes number of ratings behind [value], not negative, or `null` if the site doesn't say.
     */
    @PreviewApi(since = "1.7-preview")
    data class Rating(
        val value: Double,
        val max: Int,
        val votes: Int? = null,
    )

    /**
     * A link the site gives for the manga.
     *
     * @property label the link's text, not empty.
     * @property url absolute http(s) URL.
     * @property language language of the linked edition, e.g. of an official translation, as an IETF BCP 47 tag,
     * or `null` if not known.
     */
    @PreviewApi(since = "1.7-preview")
    data class Link(
        val label: String,
        val url: String,
        val language: String? = null,
    )

    companion object {
        const val UNKNOWN = 0
        const val ONGOING = 1
        const val COMPLETED = 2
        const val LICENSED = 3
        const val PUBLISHING_FINISHED = 4
        const val CANCELLED = 5
        const val ON_HIATUS = 6

        /**
         * Status of a series that was dropped.
         */
        @PreviewApi(since = "1.7-preview")
        const val DROPPED = 7

        /**
         * Status of a series that is announced but not yet published.
         */
        @PreviewApi(since = "1.7-preview")
        const val UPCOMING = 8

        fun create(): SManga = throw Exception("Stub!")
    }
}
