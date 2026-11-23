package net.ptrack.shared.api

/**
 * The single API configuration value (`API_CONTRACT.md` §1): every real call is built from
 * [DEV_BASE_URL]. The mock serves the identical paths under the same base URL
 * ([ptrackMockApi]), so switching mock ↔ real changes no call-site code — only this wiring.
 */
object ApiConfig {
    /** Contract §1 dev base URL; the prod URL (when it exists) replaces this one value. */
    const val DEV_BASE_URL: String = "http://localhost:8080/api/v1"
}
