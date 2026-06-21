package dev.voir.optional

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

class OptionalSerializerTest {

    private val json = Json {
        encodeDefaults = false
    }

    @Serializable
    private data class Patch(
        val name: Optional<String> = Optional.Absent,
        val age: Optional<Int> = Optional.Absent,
    )

    @Test
    fun `absent default properties are omitted when defaults are not encoded`() {
        assertEquals("{}", json.encodeToString(Patch()))
        assertEquals("""{"age":30}""", json.encodeToString(Patch(age = Optional.Present(30))))
    }

    @Test
    fun `present properties encode as wrapped value`() {
        val encoded = json.encodeToString(Patch(name = Optional.Present("Ada"), age = Optional.Present(30)))

        assertEquals("""{"name":"Ada","age":30}""", encoded)
    }

    @Test
    fun `present null properties encode as json null`() {
        val encoded = json.encodeToString(Patch(name = Optional.PresentNull, age = Optional.PresentNull))

        assertEquals("""{"name":null,"age":null}""", encoded)
    }

    @Test
    fun `missing properties decode as absent defaults`() {
        val patch = json.decodeFromString<Patch>("{}")

        assertSame(Optional.Absent, patch.name)
        assertSame(Optional.Absent, patch.age)
    }

    @Test
    fun `non-null properties decode as present values`() {
        val patch = json.decodeFromString<Patch>("""{"name":"Ada","age":30}""")

        assertEquals("Ada", assertIs<Optional.Present<String>>(patch.name).value)
        assertEquals(30, assertIs<Optional.Present<Int>>(patch.age).value)
    }

    @Test
    fun `null properties decode as present null`() {
        val patch = json.decodeFromString<Patch>("""{"name":null,"age":null}""")

        assertSame(Optional.PresentNull, patch.name)
        assertSame(Optional.PresentNull, patch.age)
    }

    @Test
    fun `direct absent serialization fails because absent must be a property default`() {
        val error = assertFailsWith<SerializationException> {
            json.encodeToString(OptionalSerializer(String.serializer()), Optional.Absent)
        }

        assertTrue(error.message.orEmpty().contains("Optional.Absent must not be serialized directly"))
    }

    @Test
    fun `direct present serialization uses wrapped value shape`() {
        val encoded = json.encodeToString(OptionalSerializer(String.serializer()), Optional.Present("Ada"))

        assertEquals(""""Ada"""", encoded)
    }

    @Test
    fun `direct present null serialization uses json null`() {
        val encoded = json.encodeToString(OptionalSerializer(String.serializer()), Optional.PresentNull)

        assertEquals("null", encoded)
    }

    @Test
    fun `direct deserialization never produces absent`() {
        val present = json.decodeFromString(OptionalSerializer(String.serializer()), """"Ada"""")
        val presentNull = json.decodeFromString(OptionalSerializer(String.serializer()), "null")

        assertEquals("Ada", assertIs<Optional.Present<String>>(present).value)
        assertSame(Optional.PresentNull, presentNull)
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `descriptor is nullable wrapped value descriptor`() {
        val descriptor = OptionalSerializer(String.serializer()).descriptor

        assertTrue(descriptor.isNullable)
    }
}
