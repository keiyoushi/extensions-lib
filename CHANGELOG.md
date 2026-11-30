# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
- `Added` - for new features.
- `Changed ` - for changes in existing functionality.
- `Deprecated` - for soon-to-be removed features.
- `Removed` - for now removed features.
- `Fixed` - for any bug fixes.
- `Other` - for technical stuff.

## [Unreleased]

### Added
- `Source.getPopularManga`; Suspend alternative to `CatalogueSource.fetchPopularManga`.
- `Source.getLatestUpdates`; Suspend alternative to `CatalogueSource.fetchLatestUpdates`.
- `Source.getSearchManga`; Suspend alternative to `CatalogueSource.fetchSearchManga`.
- `Source.getMangaUpdate`; Combined suspend alternative to `Source.fetchMangaDetails` and `Source.fetchChapterList`.
- `Source.getPageList`; Suspend alternative to `Source.fetchPageList`.
- `Source.getFilterList`; Moving up the hierarchy from  `CatalogueSource.getFilterList`.
- `HttpSource.getHomeUrl`; New method to determine the URL opened when tapping “Open in WebView” in the browse screen.
- `HttpSource.getImageUrl`; Suspend alternative to `CatalogueSource.fetchImageUrl`.
- `SManga.memo` and `SChapter.memo`; Internal JSON object associated with the manga or chapter.
- `HttpException`; Use it to have a standardized error message in the app across the extensions.
- `Call.awaitSuccess`; `Call.await` variant with a check to `Response.isSuccessful`.
- `PreviewApi`; Marks preview API, which extensions can use on every app and apps implement on their own schedule. See the README.
- Preview `Source.language`; Primary language of the source, represented as an IETF BCP 47 language tag.
- Preview `SManga.genres`, `banner`, `altTitles`, `sexualContent`, `score`, `readingMode` and `language`; as in tachiyomix 1.7.0-pr1.
- Preview `SChapter.number`, `volume`, `scanlators`, `note`, `language` and `contentAccess`; as in tachiyomix 1.7.0-pr1.
- Preview `SChapter.thumbnail` and `ThumbnailInfo`; Thumbnail image of a chapter.
- Preview `SManga.DROPPED` and `SManga.UPCOMING`; New values for `SManga.status`.
- Preview `SMangaUpdate.related`; Manga related to the one being updated, with a constructor taking them.
- Preview `Source.getMigrations` and `tachiyomix.source.Migration`; Self-migrations of a source's library entries.
- Preview `ResolvableSource`; A source that resolves a URL into a manga or chapter.
- Preview `HttpSource.getFullChapter`; Downloads a chapter as one archive file.
- Preview `ImageDecoder`; Decodes images with the app's own image decoder, for formats Android can't decode on every version (AVIF, JPEG XL, HEIF).
- Preview `SManga.originalLanguage`; Language the series was originally published in, represented as an IETF BCP 47 language tag.
- Preview `SManga.rating`, `trackers` and `links`; The site's rating on its own scale, the series' tracker ids and the site's links.
- Preview `Page.backgroundMusicUrl`; Audio to play while the page is shown.

### Deprecated
- `CatalogueSource.fetchPopularManga`; Deprecated in favor of `Source.getPopularManga`.
- `CatalogueSource.fetchLatestUpdates`; Deprecated in favor of `Source.getLatestUpdates`.
- `CatalogueSource.fetchSearchManga`; Deprecated in favor of `Source.getSearchManga`.
- `Source.fetchMangaDetails`; Deprecated in favor of `Source.getMangaUpdate`.
- `Source.fetchChapterList`; Deprecated in favor of `Source.getMangaUpdate`.
- `Source.fetchPageList`; Deprecated in favor of `Source.getPageList`.
- `HttpSource.fetchImageUrl`; Deprecated in favor of `Source.getImageUrl`.
- `HttpSource.xxxRequest` and `HttpSource.xxxParse` except `HttpSource.imageRequest`; Deprecated with no replacement.
- `HttpSource.prepareNewChapter`; Deprecated with no replacement.
- `rateLimit` and `rateLimitHost`; Deprecated with no replacement.
- `ParsedHttpSource`; Deprecated with no replacement.
- `NetworkHelper.cloudflareClient`; Deprecated in favor of `NetworkHelper.client`, which should support cloudflare bypass by default.
- `Call.asObservable` and `Call.asObservableSuccess`; Deprecated with no replacement.

### Removed
- `HttpSource.fetchImage`; Removed with no replacement.

### Other
- Begin tracking ABI changes.
- Check that every preview member carries `PreviewApi` in the published classes.
- Bump Android `compileSdk` to `37`.
- Replace dependency `com.github.inorichi.injekt:injekt-core` → `com.github.mihonapp:injekt`.

[Unreleased]: https://github.com/mihonapp/tachiyomix/compare/607fb6e...main
