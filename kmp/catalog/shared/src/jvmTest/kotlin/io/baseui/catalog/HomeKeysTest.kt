package io.baseui.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The page "Design test" sat in a group of the same name, and the home list keyed both rows by that name: Compose
 * refused the key used twice, and the app closed at launch (2026-12-14).
 */
@OptIn(ExperimentalTestApi::class)
class HomeKeysTest {
    @Test
    fun theHomeListOpensWhenAPageSharesItsGroupsName() = runComposeUiTest {
        setContent { Catalog() }
        onNodeWithText("Dark theme").assertExists()
    }

    @Test
    fun pageNamesAreUnique() {
        // A page opens by its name, so two pages with one name would open the same page.
        val names = demos.map { it.name }
        assertEquals(names.distinct(), names)
    }
}
