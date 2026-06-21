package dev.voir.optional

/**
 * Returns `true` when this optional value is either [Optional.Absent] or
 * [Optional.PresentNull].
 */
val Optional<*>.isNullOrAbsent: Boolean
    get() = when (this) {
        Optional.Absent -> true
        Optional.PresentNull -> true
        is Optional.Present -> false
    }

/**
 * Returns `true` when this optional value contains a non-null value.
 */
val Optional<*>.isPresent: Boolean
    get() = this is Optional.Present

/**
 * Returns `true` when this optional value was provided, including explicit null.
 */
val Optional<*>.isProvided: Boolean
    get() = this !is Optional.Absent

/**
 * Runs [block] when this optional value is absent or explicitly null.
 *
 * @param block callback invoked for [Optional.Absent] and [Optional.PresentNull].
 */
inline fun Optional<*>.ifNullOrAbsent(block: () -> Unit) {
    if (this is Optional.Absent || this is Optional.PresentNull) {
        block()
    }
}

/**
 * Returns the provided value, explicit null, or a lazy fallback when absent.
 *
 * @param T the wrapped value type.
 * @param fallback value producer used only for [Optional.Absent].
 * @return the wrapped value for [Optional.Present], `null` for
 * [Optional.PresentNull], or [fallback] for [Optional.Absent].
 */
inline fun <T : Any> Optional<T>.orElse(fallback: () -> T): T? =
    when (this) {
        is Optional.Present -> value
        Optional.PresentNull -> null
        Optional.Absent -> fallback()
    }

/**
 * Returns the provided value, explicit null, or [current] when absent.
 *
 * @param T the wrapped value type.
 * @param current fallback value returned for [Optional.Absent].
 * @return the wrapped value for [Optional.Present], `null` for
 * [Optional.PresentNull], or [current] for [Optional.Absent].
 */
inline fun <T : Any> Optional<T>.orElse(current: T?): T? =
    when (this) {
        is Optional.Present -> value
        Optional.PresentNull -> null
        Optional.Absent -> current
    }

/**
 * Returns the wrapped non-null value or throws an error for null-like states.
 *
 * @param T the wrapped value type.
 * @param message lazily creates the error message used when this value is
 * [Optional.Absent] or [Optional.PresentNull].
 * @return the wrapped value from [Optional.Present].
 */
inline fun <T : Any> Optional<T>.getOrError(message: () -> String): T =
    when (this) {
        is Optional.Present -> value
        Optional.Absent -> error(message())
        Optional.PresentNull -> error(message())
    }

/**
 * Converts a nullable receiver to [Optional.Present] or [Optional.PresentNull].
 *
 * @param T the nullable receiver type.
 * @return [Optional.Present] when the receiver is non-null, otherwise
 * [Optional.PresentNull].
 */
fun <T : Any> T?.toOptional(): Optional<T> =
    if (this == null) Optional.PresentNull else Optional.Present(this)

/**
 * Converts a nullable receiver to [Optional.Present] or [Optional.Absent].
 *
 * @param T the non-null receiver type.
 * @return [Optional.Present] when the receiver is non-null, otherwise
 * [Optional.Absent].
 */
fun <T : Any> T?.toOptionalOrAbsent(): Optional<T> =
    if (this == null) Optional.Absent else Optional.Present(this)
