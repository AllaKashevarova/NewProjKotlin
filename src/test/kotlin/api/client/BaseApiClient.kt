package api.client

import api.config.ApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.request
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json

open class BaseApiClient {
    protected val client: HttpClient =
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(ApiJson.default)
            }
        }
}
