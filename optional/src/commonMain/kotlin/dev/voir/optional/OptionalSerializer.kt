package dev.voir.optional

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.nullable
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Serializes [Optional] using the same wire representation as the wrapped value.
 *
 * [Optional.Present] is encoded with [valueSerializer], [Optional.PresentNull]
 * is encoded as `null`, and [Optional.Absent] is rejected because absence must
 * be represented by omitting the surrounding property.
 *
 * @param T the non-null value type handled by [valueSerializer].
 * @property valueSerializer serializer for the wrapped non-null value.
 */
class OptionalSerializer<T : Any>(
    private val valueSerializer: KSerializer<T>
) : KSerializer<Optional<T>> {

    /**
     * Reuses the wrapped value descriptor so schema tools see the field as the
     * underlying nullable value type rather than as a sealed wrapper.
     */
    @OptIn(ExperimentalSerializationApi::class)
    override val descriptor: SerialDescriptor = valueSerializer.descriptor.nullable

    /**
     * Encodes [value] as its underlying value or as `null`.
     *
     * @param encoder serialization sink provided by kotlinx.serialization.
     * @param value optional value to encode.
     * @throws SerializationException when [value] is [Optional.Absent].
     */
    @OptIn(ExperimentalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: Optional<T>) {
        when (value) {
            is Optional.Present -> encoder.encodeSerializableValue(valueSerializer, value.value)
            Optional.PresentNull -> encoder.encodeNull()
            Optional.Absent -> {
                // A serializer only sees a value once the property is being
                // written, so Absent cannot omit itself from here.
                throw SerializationException(
                    "Optional.Absent must not be serialized directly. " +
                            "Use it only as a default property value with Json { encodeDefaults = false }."
                )
            }
        }
    }

    /**
     * Decodes a present field as [Optional.Present] or [Optional.PresentNull].
     *
     * Missing fields are handled by Kotlin default property values before this
     * serializer is called, so this function never returns [Optional.Absent].
     *
     * @param decoder serialization source provided by kotlinx.serialization.
     * @return [Optional.Present] for non-null payloads, otherwise [Optional.PresentNull].
     */
    @OptIn(ExperimentalSerializationApi::class)
    override fun deserialize(decoder: Decoder): Optional<T> {
        return if (decoder.decodeNotNullMark()) {
            Optional.Present(decoder.decodeSerializableValue(valueSerializer))
        } else {
            decoder.decodeNull()
            Optional.PresentNull
        }
    }
}
