package dev.voir.optional

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class HelpersTest {

    @Test
    fun `predicates describe each state`() {
        val present = Optional.Present("value")
        val presentNull = Optional.PresentNull
        val absent = Optional.Absent

        assertFalse(present.isNullOrAbsent)
        assertTrue(present.isPresent)
        assertTrue(present.isProvided)

        assertTrue(presentNull.isNullOrAbsent)
        assertFalse(presentNull.isPresent)
        assertTrue(presentNull.isProvided)

        assertTrue(absent.isNullOrAbsent)
        assertFalse(absent.isPresent)
        assertFalse(absent.isProvided)
    }

    @Test
    fun `if null or absent runs for absent and present null only`() {
        var calls = 0

        Optional.Present("value").ifNullOrAbsent { calls += 1 }
        Optional.PresentNull.ifNullOrAbsent { calls += 1 }
        Optional.Absent.ifNullOrAbsent { calls += 1 }

        assertEquals(2, calls)
    }

    @Test
    fun `lazy or else returns value null or fallback`() {
        val present: Optional<String> = Optional.Present("value")
        val presentNull: Optional<String> = Optional.PresentNull
        val absent: Optional<String> = Optional.Absent
        var fallbackCalls = 0
        val fallback = {
            fallbackCalls += 1
            "fallback"
        }

        assertEquals("value", present.orElse(fallback))
        assertNull(presentNull.orElse(fallback))
        assertEquals("fallback", absent.orElse(fallback))
        assertEquals(1, fallbackCalls)
    }

    @Test
    fun `value or else returns value null or current`() {
        val present: Optional<String> = Optional.Present("value")
        val presentNull: Optional<String> = Optional.PresentNull
        val absent: Optional<String> = Optional.Absent

        assertEquals("value", present.orElse("current"))
        assertNull(presentNull.orElse("current"))
        assertEquals("current", absent.orElse("current"))
        assertNull(absent.orElse(null))
    }

    @Test
    fun `get or error returns present value without creating message`() {
        var messageCalls = 0

        val value = Optional.Present("value").getOrError {
            messageCalls += 1
            "missing"
        }

        assertEquals("value", value)
        assertEquals(0, messageCalls)
    }

    @Test
    fun `get or error throws for null-like states with lazy message`() {
        val presentNull: Optional<String> = Optional.PresentNull
        val absent: Optional<String> = Optional.Absent
        var messageCalls = 0
        val message = {
            messageCalls += 1
            "missing value"
        }

        assertEquals(
            "missing value",
            assertFailsWith<IllegalStateException> { absent.getOrError(message) }.message
        )
        assertEquals(
            "missing value",
            assertFailsWith<IllegalStateException> { presentNull.getOrError(message) }.message
        )
        assertEquals(2, messageCalls)
    }

    @Test
    fun `nullable value converts to optional`() {
        val nullValue: String? = null
        val present = "value".toOptional()
        val presentNull = nullValue.toOptional()

        assertEquals("value", assertIs<Optional.Present<String>>(present).value)
        assertSame(Optional.PresentNull, presentNull)
    }

    @Test
    fun `nullable value converts to optional or absent`() {
        val nullValue: String? = null
        val present = "value".toOptionalOrAbsent()
        val absent = nullValue.toOptionalOrAbsent()

        assertEquals("value", assertIs<Optional.Present<String>>(present).value)
        assertSame(Optional.Absent, absent)
    }
}
