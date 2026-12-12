package io.baseui

import androidx.compose.ui.text.AnnotatedString
import io.baseui.components.CardNumberTransformation
import io.baseui.components.Countries
import io.baseui.components.landingIndex
import io.baseui.components.visiblePages
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LogicTest {
    @Test
    fun paginationShowsAllPagesWhenTheyFit() = assertEquals((1..7).toList<Int?>(), visiblePages(4, 7, 1))

    @Test
    fun paginationCollapsesFarPages() {
        assertEquals(listOf(1, 2, 3, 4, 5, null, 20), visiblePages(1, 20, 1))
        assertEquals(listOf(1, null, 9, 10, 11, null, 20), visiblePages(10, 20, 1))
        assertEquals(listOf(1, null, 16, 17, 18, 19, 20), visiblePages(20, 20, 1))
    }

    @Test
    fun paginationAlwaysShowsTheCurrentPageAtAConstantWidth() {
        for (siblings in 0..2) for (page in 1..30) {
            val pages = visiblePages(page, 30, siblings)
            assertEquals(true, page in pages, "page $page, siblings $siblings: $pages")
            assertEquals(2 * siblings + 5, pages.size, "page $page, siblings $siblings: $pages")
        }
    }

    @Test
    fun draggedRowLandsAfterPassingHalfOfItsNeighbor() {
        val heights = listOf(100, 100, 100)
        assertEquals(0, landingIndex(heights, 0, 49f))
        assertEquals(1, landingIndex(heights, 0, 51f))
        assertEquals(2, landingIndex(heights, 0, 500f))
        assertEquals(1, landingIndex(heights, 2, -60f))
        assertEquals(0, landingIndex(heights, 2, -500f))
    }

    @Test
    fun cardNumbersAreGroupedLikeOnTheCard() {
        fun format(digits: String) = CardNumberTransformation.filter(AnnotatedString(digits)).text.text
        assertEquals("4242 4242 4242 4242", format("4242424242424242"))
        assertEquals("3782 822463 10005", format("378282246310005"))
        assertEquals("4242", format("4242"))
        assertEquals("", format(""))
    }

    @Test
    fun cardNumberCursorMapsBothWays() {
        val digits = "378282246310005"
        val mapping = CardNumberTransformation.filter(AnnotatedString(digits)).offsetMapping
        for (offset in 0..digits.length) assertEquals(offset, mapping.transformedToOriginal(mapping.originalToTransformed(offset)))
        assertEquals(17, mapping.originalToTransformed(15))
    }

    @Test
    fun countriesAreUnique() {
        assertEquals(Countries.all.size, Countries.all.distinctBy { it.id }.size)
        assertEquals("+7", Countries.find("kz")?.dialCode)
        assertNull(Countries.find("XX"))
    }
}
