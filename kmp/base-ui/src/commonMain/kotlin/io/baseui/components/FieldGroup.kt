package io.baseui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Two or three fields side by side under one label and one hint, such as a title and a name.
 *
 * ```
 * FieldGroup(label = "Name", hint = "As on your ID") {
 *     Select(titles, title, { title = it }, Modifier.weight(1f), placeholder = "Title")
 *     TextField(name, { name = it }, Modifier.weight(3f), placeholder = "Full name", contentDescription = "Full name")
 * }
 * ```
 *
 * The group draws the label, the hint and the space between the fields; the fields draw themselves. Give each one a weight,
 * the same [size] and [enabled], no label, and a `contentDescription` or placeholder that names it.
 *
 * @param label one name for all the fields.
 * @param hint help below the fields, or the validation message when [status] is an error or success. Text fields inside also
 *   say it as their own hint.
 * @param status colors the [hint]. Give the field that is wrong the same status, so that its outline shows it.
 */
@Composable
public fun FieldGroup(
    label: String?,
    modifier: Modifier = Modifier,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    FieldFrame(label, modifier, hint, status, size, enabled, speaks = true) {
        CompositionLocalProvider(LocalFieldHint provides hint) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.Top, content)
        }
    }
}
