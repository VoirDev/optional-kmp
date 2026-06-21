package dev.voir.optional

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame

class OptionalTest {

    @Test
    fun `of wraps non-null value as present`() {
        val optional = Optional.of("value")

        val present = assertIs<Optional.Present<String>>(optional)
        assertEquals("value", present.value)
    }

    @Test
    fun `of nullable wraps non-null value as present`() {
        val optional = Optional.ofNullable("value")

        val present = assertIs<Optional.Present<String>>(optional)
        assertEquals("value", present.value)
    }

    @Test
    fun `of nullable wraps null as present null`() {
        val optional = Optional.ofNullable<String>(null)

        assertSame(Optional.PresentNull, optional)
    }

    @Test
    fun `if present runs only for present value`() {
        val seen = mutableListOf<String>()

        Optional.Present("value").ifPresent { seen += "present:$it" }
        Optional.PresentNull.ifPresent { seen += "null:$it" }
        Optional.Absent.ifPresent { seen += "absent:$it" }

        assertEquals(listOf("present:value"), seen)
    }

    @Test
    fun `if null runs only for present null`() {
        var calls = 0

        Optional.Present("value").ifNull { calls += 1 }
        Optional.PresentNull.ifNull { calls += 1 }
        Optional.Absent.ifNull { calls += 1 }

        assertEquals(1, calls)
    }

    @Test
    fun `if provided runs for present and present null only`() {
        val seen = mutableListOf<String?>()

        Optional.Present("value").ifProvided { seen += it }
        Optional.PresentNull.ifProvided { seen += it }
        Optional.Absent.ifProvided { seen += it }

        assertEquals(listOf("value", null), seen)
    }

    @Test
    fun `state objects are singletons`() {
        assertSame(Optional.Absent, Optional.Absent)
        assertSame(Optional.PresentNull, Optional.PresentNull)
    }

    @Test
    fun `present uses value equality`() {
        assertEquals(Optional.Present("value"), Optional.Present("value"))
        assertFalse(Optional.Present("value") == Optional.Present("other"))
    }
}
