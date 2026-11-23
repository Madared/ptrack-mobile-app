package net.ptrack.app.core

/**
 * Every external link the app opens (design §3.12), in one place — the same discipline as
 * `ApiConfig.DEV_BASE_URL`, so publication is a one-line change and nothing else moves.
 *
 * Links whose target comes from the record are NOT here: `source_url` on a deputado or
 * iniciativa and the AR open-data page come from the live payload and
 * `meta.attribution.sourceUrl` (NFR-1, NFR-2 — never a build-time constant).
 */
object PtrackLinks {

    /**
     * Published GDPR privacy notice (FR-26) — **empty in v0**.
     *
     * `store/privacy-notice.md` is still a DRAFT that is explicitly "not published", and this
     * repo publishes no website URL, so there is nothing honest to link to yet. Filling this
     * ONE constant with the published address is the whole change: [privacyNoticeUrl] stops
     * returning `null`, the Sobre `Privacidade` row appears, and no other code, string or
     * test moves (design §8.19 — an absent value is an omitted row, never a placeholder).
     */
    const val PRIVACY_NOTICE_URL: String = ""

    /**
     * The privacy-notice target for the Sobre screen.
     *
     * @return the published URL, or `null` while [PRIVACY_NOTICE_URL] is empty — callers omit
     *   the row rather than opening an invented address (§8.19, §11 C11 omission note).
     */
    fun privacyNoticeUrl(): String? = PRIVACY_NOTICE_URL.takeIf { it.isNotBlank() }

    /**
     * Attribution-and-licence and legal-notice targets (design §2.3(5)).
     *
     * @param attributionSourceUrl `meta.attribution.source_url` of the live response; empty or
     *   blank input yields `null`, so the row is omitted rather than broken (§8.19)
     * @return the AR open-data page the record was published on, read from data, never
     *   hard-coded (NFR-1, §11 F3)
     */
    fun sourcePageUrl(attributionSourceUrl: String?): String? =
        attributionSourceUrl?.takeIf { it.isNotBlank() }
}
