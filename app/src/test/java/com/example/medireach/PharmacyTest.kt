package com.example.medireach

import org.junit.Assert.*
import org.junit.Test

class PharmacyTest {
    private val model = PharmacyViewModel()
    private val rx = catalogue.first { it.prescription }
    private val state get() = model.state.value

    @Test fun searchCombinesTermsCategoryAvailabilityAndSort() {
        assertTrue(catalogue.size >= 50)
        assertEquals(catalogue.size, catalogue.distinctBy { it.id }.size)
        assertEquals(listOf(rx), Search("  Cardova TABleTs ", "Tablets", Filters(inStock = true)).results())
        assertTrue(Search("cardova", "Drops").results().isEmpty())
        assertTrue(Search(filters = Filters(noRx = true)).results().none { it.prescription })
        assertTrue(categories.all { Search(category = it).results().isNotEmpty() })
        val prices = Search(filters = Filters(sort = Sort.PriceDown)).results().map { it.price }
        assertEquals(prices.sortedDescending(), prices)
    }

    @Test fun homeCardsHaveRatingsAndSearchableSummaries() {
        assertTrue(FEATURED_LIMIT in 3..5)
        assertTrue(catalogue.all { it.summary.isNotBlank() && (it.sampleRating?.toDouble() ?: 0.0) in 1.0..5.0 })
        assertTrue(Search("swelling").results().any { it.name == "Ibuprofen" })
    }

    @Test fun approvalIsScopedToFileAndQuantities() {
        model.signIn("google")
        model.setCount(rx, 2)
        assertNull(model.checkout("UPI"))
        model.attach("sample")
        assertNull(model.checkout("UPI"))
        model.submitReview(1000)
        model.finishReview(2000)
        assertNull(model.checkout("UPI"))
        model.finishReview(5000)
        assertTrue(state.approved)
        model.setCount(rx, 1)
        assertNull(model.checkout("UPI"))
        model.submitReview(6000)
        model.finishReview(10000)
        model.attach("different")
        assertNull(model.checkout("UPI"))
        model.submitReview(12000)
        model.finishReview(16000)
        assertNull(model.checkout(""))
        val order = model.checkout("UPI")!!
        assertTrue(order.approved)
        assertEquals(249, order.items.cost)
        assertNull(state.attachment)
        assertNull(model.checkout("UPI"))
        assertEquals(3, order.stage(order.created + 180000))
    }

    @Test fun stockAddressesAndQuantityBounds() {
        model.signIn("phone")
        model.setCount(catalogue.first { !it.available }, 1)
        assertTrue(state.cart.isEmpty())
        model.setCount(rx, 110)
        assertEquals(99, state.cart[rx])
        model.setCount(rx, 0)
        model.setCount(catalogue[1], 2)
        assertNull(model.checkout("UPI"))
        model.address(sampleAddress)
        assertEquals(698, model.checkout("UPI")!!.items.cost)
        model.signOut()
        assertTrue(state.orders.isEmpty())
    }
}
