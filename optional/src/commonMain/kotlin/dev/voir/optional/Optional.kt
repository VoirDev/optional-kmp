package dev.voir.optional

import kotlinx.serialization.Serializable

/**
 * Represents a value that can be present, explicitly null, or absent from input.
 *
 * This is useful for partial updates and patch-like DTOs where `null` means
 * "clear this value" while [Absent] means "leave the current value unchanged".
 *
 * @param T the non-null value type carried by [Present].
 */
@Serializable(with = OptionalSerializer::class)
sealed class Optional<out T : Any> {

    /**
     * Marks a value as not provided.
     *
     * During serialization this state is intended to be skipped by using it as a
     * default property value with `Json { encodeDefaults = false }`.
     */
    @Serializable
    data object Absent : Optional<Nothing>()

    /**
     * Wraps a non-null value that was provided.
     *
     * @param T the non-null wrapped value type.
     * @property value the provided value.
     */
    @Serializable
    data class Present<T : Any>(val value: T) : Optional<T>()

    /**
     * Marks a value as explicitly provided as `null`.
     */
    @Serializable
    data object PresentNull : Optional<Nothing>()

    /**
     * Factory functions for creating [Optional] values without referencing the
     * concrete sealed subclasses at call sites.
     */
    companion object {
        /**
         * Wraps a non-null [value] as [Present].
         *
         * @param T the non-null value type.
         * @param value the value to wrap.
         * @return an [Optional] containing [value].
         */
        fun <T : Any> of(value: T): Optional<T> = Present(value)

        /**
         * Wraps [value] as [Present] when it is non-null, or [PresentNull] when
         * it is null.
         *
         * @param T the nullable source type.
         * @param value the value to wrap.
         * @return [Present] for non-null values, otherwise [PresentNull].
         */
        fun <T : Any> ofNullable(value: T?): Optional<T> =
            if (value == null) PresentNull else Present(value)
    }

    /**
     * Runs [block] only when this value is [Present].
     *
     * @param block receives the wrapped non-null value.
     */
    inline fun ifPresent(block: (T) -> Unit) {
        if (this is Present) block(value)
    }

    /**
     * Runs [block] only when this value is [PresentNull].
     *
     * @param block callback invoked for an explicit null.
     */
    inline fun ifNull(block: () -> Unit) {
        if (this is PresentNull) block()
    }

    /**
     * Runs [block] when this value was provided, passing either the non-null
     * value from [Present] or `null` from [PresentNull].
     *
     * [Absent] intentionally does nothing.
     *
     * @param block receives the provided value, or `null` for [PresentNull].
     */
    inline fun ifProvided(block: (T?) -> Unit) {
        when (this) {
            is Present -> block(value)
            PresentNull -> block(null)
            Absent -> {}
        }
    }
}
