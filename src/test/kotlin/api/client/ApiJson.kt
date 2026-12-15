package api.client

import kotlinx.serialization.json.Json

/**
 * Single source of truth for how API payloads are (de)serialized.
 * Shared by the HTTP client and by contract tests, so both always use the same rules.
 */
object ApiJson {
    val default: Json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
}
