package io.baseui.foundation

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.PlatformImeOptions
import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSAttributedString
import platform.Foundation.create
import platform.UIKit.UIAccessibilityAnnouncementNotification
import platform.UIKit.UIAccessibilityIsVoiceOverRunning
import platform.UIKit.UIAccessibilityPostNotification
import platform.UIKit.UIAccessibilitySpeechAttributeQueueAnnouncement
import platform.UIKit.UITextContentTypeAddressCity
import platform.UIKit.UITextContentTypeAddressState
import platform.UIKit.UITextContentTypeCountryName
import platform.UIKit.UITextContentTypeCreditCardNumber
import platform.UIKit.UITextContentTypeEmailAddress
import platform.UIKit.UITextContentTypeFamilyName
import platform.UIKit.UITextContentTypeFullStreetAddress
import platform.UIKit.UITextContentTypeGivenName
import platform.UIKit.UITextContentTypeName
import platform.UIKit.UITextContentTypeNewPassword
import platform.UIKit.UITextContentTypeOneTimeCode
import platform.UIKit.UITextContentTypePassword
import platform.UIKit.UITextContentTypePostalCode
import platform.UIKit.UITextContentTypeTelephoneNumber
import platform.UIKit.UITextContentTypeUsername

internal actual val isApplePlatform: Boolean = true

@Composable
internal actual fun screenReaderRuns(): Boolean = UIAccessibilityIsVoiceOverRunning()

@OptIn(BetaInteropApi::class)
internal actual fun announce(words: String) {
    if (!UIAccessibilityIsVoiceOverRunning()) return
    val attributes = mapOf<Any?, Any?>(UIAccessibilitySpeechAttributeQueueAnnouncement to true)
    UIAccessibilityPostNotification(UIAccessibilityAnnouncementNotification, NSAttributedString.create(words, attributes))
}

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun KeyboardOptions.autofill(type: ContentType?): KeyboardOptions {
    if (type == null || platformImeOptions != null) return this
    val native = when (type) {
        ContentType.SmsOtpCode -> UITextContentTypeOneTimeCode
        ContentType.CreditCardNumber -> UITextContentTypeCreditCardNumber
        ContentType.Username -> UITextContentTypeUsername
        ContentType.Password -> UITextContentTypePassword
        ContentType.NewPassword -> UITextContentTypeNewPassword
        ContentType.EmailAddress -> UITextContentTypeEmailAddress
        ContentType.PhoneNumber, ContentType.PhoneNumberNational -> UITextContentTypeTelephoneNumber
        ContentType.PersonFullName -> UITextContentTypeName
        ContentType.PersonFirstName -> UITextContentTypeGivenName
        ContentType.PersonLastName -> UITextContentTypeFamilyName
        ContentType.AddressStreet -> UITextContentTypeFullStreetAddress
        ContentType.AddressLocality -> UITextContentTypeAddressCity
        ContentType.AddressRegion -> UITextContentTypeAddressState
        ContentType.AddressCountry -> UITextContentTypeCountryName
        ContentType.PostalCode -> UITextContentTypePostalCode
        else -> return this
    }
    return copy(
        platformImeOptions = PlatformImeOptions {
            textContentType(native)
            // A code from a message is no secret, and iOS does not suggest one for a secure field.
            if (type == ContentType.SmsOtpCode) isSecureTextEntry(false)
        },
    )
}

@androidx.compose.runtime.Composable
internal actual fun rememberClickSound(): () -> Unit = {}
