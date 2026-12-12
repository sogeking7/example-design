package io.baseui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import io.baseui.foundation.digits

/**
 * A [TextField] for a payment card number. It groups the digits as Base Web does, after the brand that the first digits show.
 *
 * Validate the number with your payment provider. This field only formats it.
 *
 * @param value digits only, without spaces.
 * @param leading logo of the card network. Base Web ships these logos, but they belong to the networks, so bring your own.
 */
@Composable
public fun PaymentCardField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    TextField(
        value = value,
        onValueChange = { text -> text.digits().let { onValueChange(it.take(cardBrand(it)?.longest ?: 19)) } },
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        contentType = ContentType.CreditCardNumber,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Number),
        visualTransformation = CardNumberTransformation,
        leading = leading,
    )
}

/** Adds the spaces of the card brand, as Base Web's payment-card does: none while the brand is not clear yet. */
internal object CardNumberTransformation : VisualTransformation {
    fun gaps(digits: String): List<Int> = cardBrand(digits)?.gaps.orEmpty()

    override fun filter(text: AnnotatedString): TransformedText {
        val gaps = gaps(text.text)
        // A gap appears once there is a digit after it, so a cursor at the end never sits behind a trailing space.
        val shown = gaps.filter { it < text.length }
        val grouped = buildString {
            text.text.forEachIndexed { index, char ->
                if (index in shown) append(' ')
                append(char)
            }
        }
        return TransformedText(
            AnnotatedString(grouped),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = offset + shown.count { it < offset }

                override fun transformedToOriginal(offset: Int): Int {
                    var original = 0
                    while (original < text.length && originalToTransformed(original + 1) <= offset) original++
                    return original
                }
            },
        )
    }
}

/**
 * A card brand: where its numbers start, where the spaces go and how many digits it has at most. The values are those of the npm
 * package credit-card-type 8.3.0 that Base Web 18.2.0 uses, with the UATP brand that Base Web adds.
 *
 * @param patterns first digits, one prefix or a range such as "51-55".
 */
internal class CardBrand(val gaps: List<Int>, val longest: Int, patterns: String) {
    private val ranges = patterns.split(' ').map { it.substringBefore('-') to it.substringAfter('-') }

    /** How well [digits] fit: the length of the first fitting pattern once they are that long, else 0. Null when none fits. */
    fun strength(digits: String): Int? {
        for ((min, max) in ranges) {
            val head = digits.take(min.length)
            if (head.toInt() in min.take(head.length).toInt()..max.take(head.length).toInt()) {
                return if (digits.length >= min.length) min.length else 0
            }
        }
        return null
    }
}

/** The brand of a card number, or null while the first digits fit no brand or more than one. */
internal fun cardBrand(digits: String): CardBrand? {
    if (digits.isEmpty() || digits.any { it !in '0'..'9' }) return null
    val fits = CardBrands.mapNotNull { brand -> brand.strength(digits)?.let { brand to it } }
    // Once the number is as long as every pattern that fits, the longest pattern wins.
    if (fits.isNotEmpty() && fits.all { it.second > 0 }) return fits.maxBy { it.second }.first
    return fits.singleOrNull()?.first
}

private val Fours = listOf(4, 8, 12)

/** In the order in which credit-card-type tests them. */
private val CardBrands = listOf(
    // Visa
    CardBrand(Fours, 19, "4"),
    // Mastercard
    CardBrand(Fours, 16, "51-55 2221-2229 223-229 23-26 270-271 2720"),
    // American Express
    CardBrand(listOf(4, 10), 15, "34 37"),
    // Diners Club
    CardBrand(listOf(4, 10), 19, "300-305 36 38 39"),
    // Discover
    CardBrand(Fours, 19, "6011 644-649 65"),
    // JCB
    CardBrand(Fours, 19, "2131 1800 3528-3589"),
    // UnionPay
    CardBrand(
        Fours,
        19,
        "620 624-626 62100-62182 62184-62187 62185-62197 62200-62205 622010-622999 622018 622019-622999 62207-62209 " +
            "622126-622925 623-626 6270 6272 6276 627700-627779 627781-627799 6282-6289 6291 6292 810 8110-8131 8132-8151 " +
            "8152-8163 8164-8171",
    ),
    // Maestro
    CardBrand(Fours, 19, "493698 500000-506698 506779-508999 56-59 63 67 6"),
    // Elo
    CardBrand(
        Fours,
        16,
        "401178 401179 438935 457631 457632 431274 451416 457393 504175 506699-506778 509000-509999 627780 636297 636368 " +
            "650031-650033 650035-650051 650405-650439 650485-650538 650541-650598 650700-650718 650720-650727 650901-650978 " +
            "651652-651679 655000-655019 655021-655058",
    ),
    // Mir
    CardBrand(Fours, 19, "2200-2204"),
    // Hiper
    CardBrand(Fours, 16, "637095 637568 637599 637609 637612"),
    // Hipercard
    CardBrand(Fours, 16, "606282"),
    // UATP, added by Base Web
    CardBrand(listOf(4, 9), 15, "1001-1999"),
)
