package api.tests

import api.client.ApiJson
import api.model.Category
import api.model.Order
import api.model.Pet
import api.model.Tag
import api.model.User
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.jsonObject
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Contract tests for API models: they check that payloads shaped like real
 * Petstore responses map onto our models with the same JSON rules the client uses.
 */
class ModelJsonContractTest {

    private val json = ApiJson.default

    @Test
    fun `pet response with extra fields should deserialize`() {
        val payload =
            """
            {
              "id": 101,
              "category": { "id": 1, "name": "Dogs" },
              "name": "Rex",
              "photoUrls": ["https://example.com/rex.png"],
              "tags": [{ "id": 7, "name": "friendly" }],
              "status": "available"
            }
            """.trimIndent()

        val pet = json.decodeFromString<Pet>(payload)

        assertEquals(101L, pet.id)
        assertEquals("Rex", pet.name)
        assertEquals(listOf("https://example.com/rex.png"), pet.photoUrls)
        assertEquals(listOf(Tag(id = 7, name = "friendly")), pet.tags)
        assertEquals("available", pet.status)
    }

    @Test
    fun `pet with only id should fall back to model defaults`() {
        val pet = json.decodeFromString<Pet>("""{ "id": 5 }""")

        assertEquals(Pet(id = 5L), pet)
        assertNull(pet.name)
        assertTrue(pet.photoUrls.isEmpty())
        assertTrue(pet.tags.isEmpty())
    }

    @Test
    fun `pet without id should be rejected`() {
        assertFailsWith<SerializationException> {
            json.decodeFromString<Pet>("""{ "name": "Ghost" }""")
        }
    }

    @Test
    fun `pet should survive a serialization round trip`() {
        val original =
            Pet(
                id = 42L,
                name = "Milo",
                photoUrls = listOf("a.png", "b.png"),
                tags = listOf(Tag(1, "cute"), Tag(2, "small")),
                status = "pending",
            )

        val restored = json.decodeFromString<Pet>(json.encodeToString(original))

        assertEquals(original, restored)
    }

    @Test
    fun `order response with shipDate should deserialize`() {
        val payload =
            """
            {
              "id": 9,
              "petId": 101,
              "quantity": 2,
              "shipDate": "2026-12-15T10:00:00.000+0000",
              "status": "placed",
              "complete": false
            }
            """.trimIndent()

        val order = json.decodeFromString<Order>(payload)

        assertEquals(Order(id = 9, petId = 101, quantity = 2, status = "placed", complete = false), order)
    }

    @Test
    fun `user request body should include every field because defaults are encoded`() {
        val body = json.encodeToString(User(username = "alla"))
        val keys = json.parseToJsonElement(body).jsonObject.keys

        assertEquals(
            setOf("id", "username", "firstName", "lastName", "email", "password", "phone", "userStatus"),
            keys,
        )
    }

    @Test
    fun `user should survive a serialization round trip`() {
        val original =
            User(
                id = 3L,
                username = "qa_user",
                firstName = "Alla",
                lastName = "Tester",
                email = "qa@example.com",
                password = "secret",
                phone = "+10000000000",
                userStatus = 1,
            )

        assertEquals(original, json.decodeFromString<User>(json.encodeToString(original)))
    }

    @Test
    fun `tag and category should keep null names`() {
        assertEquals(Tag(id = 1), json.decodeFromString<Tag>("""{ "id": 1, "name": null }"""))
        assertEquals(Category(id = 2), json.decodeFromString<Category>("""{ "id": 2 }"""))
    }
}
