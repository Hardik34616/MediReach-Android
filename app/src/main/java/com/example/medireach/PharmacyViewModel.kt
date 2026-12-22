package com.example.medireach

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

val portraits = listOf(R.drawable.avatar, R.drawable.portrait0, R.drawable.portrait1,
    R.drawable.portrait2, R.drawable.portrait3)
val payments = listOf("UPI", "Credit or debit card", "Cash on delivery")
val stages = listOf("Order confirmed", "Packing your order", "Out for delivery", "Delivered")
const val REVIEW_MS = 3500L
const val STAGE_MS = 60000L

data class Address(val label: String, val street: String, val city: String, val pin: String) {
    val full get() = "$street, $city · $pin"
}

val sampleAddress = Address("Home", "12, 5th Main Road", "Indiranagar, Bengaluru", "560038")
val Map<Medicine, Int>.cost get() = entries.sumOf { (item, count) -> item.price * count }

data class Order(val number: Int, val items: Map<Medicine, Int>, val location: String,
                 val payment: String, val created: Long, val approved: Boolean) {
    fun stage(now: Long) = ((now - created) / STAGE_MS).coerceIn(0, stages.lastIndex.toLong()).toInt()
}

data class PharmacyState(
    val account: String = "",
    val name: String = "Anaya",
    val portrait: Int = 0,
    val addresses: List<Address> = emptyList(),
    val search: Search = Search(),
    val cart: Map<Medicine, Int> = emptyMap(),
    val orders: List<Order> = emptyList(),
    val attachment: String? = null,
    val review: Long = 0,
    val alerts: Boolean = true,
    val haptics: Boolean = true
) {
    val location get() = addresses.firstOrNull()?.city ?: "Add delivery address"
    val hasRx get() = cart.keys.any { it.prescription }
    val approved get() = attachment != null && review == -1L
    val needsPrescription get() = hasRx && !approved
}

class PharmacyViewModel(private val store: LocalAccounts? = null) : ViewModel() {
    private val data = MutableStateFlow(store?.restore() ?: PharmacyState())
    val state = data.asStateFlow()
    private val current get() = data.value
    private fun save(next: PharmacyState) {
        store?.save(next)
        data.value = next
    }

    fun exists(key: String) = store?.exists(key) == true
    fun signIn(key: String, name: String = "Anaya", portrait: Int = 0) {
        save(store?.load(key) ?: PharmacyState(account = key, name = name.trim(), portrait = portrait,
            addresses = if (key == "google") listOf(sampleAddress) else emptyList()))
    }
    fun signOut() = save(PharmacyState())
    fun profile(name: String, avatar: Int) = save(current.copy(name = name.trim(), portrait = avatar))
    fun preferences(alerts: Boolean, haptics: Boolean) = save(current.copy(alerts = alerts, haptics = haptics))
    fun address(value: Address?, original: Address? = null) {
        val others = current.addresses.filterNot { it == original || it == value }
        save(current.copy(addresses = listOfNotNull(value) + others))
    }
    fun search(search: Search) { data.value = current.copy(search = search) }
    fun attach(file: String?) {
        val old = current.attachment
        save(current.copy(attachment = file, review = 0))
        if (old != file) store?.discard(old)
    }
    fun submitReview(now: Long) {
        if (current.hasRx && current.attachment != null && current.review == 0L)
            save(current.copy(review = now))
    }
    fun finishReview(now: Long) {
        if (current.review > 0 && now >= current.review + REVIEW_MS && current.attachment != null && current.hasRx)
            save(current.copy(review = -1))
    }
    fun setCount(item: Medicine, count: Int) {
        if (!item.available) return
        val cart = if (count <= 0) current.cart - item else current.cart + (item to count.coerceAtMost(99))
        if (cart != current.cart) save(current.copy(cart = cart, review = if (item.prescription) 0 else current.review))
    }
    fun checkout(payment: String): Order? {
        val s = current
        if (s.account.isBlank() || payment !in payments || s.cart.isEmpty() || s.needsPrescription ||
            s.addresses.isEmpty() || s.cart.any { !it.key.available || it.value !in 1..99 }) return null
        val order = Order(s.orders.size + 1, s.cart, s.addresses.first().full, payment,
            System.currentTimeMillis(), s.hasRx && s.approved)
        save(s.copy(orders = listOf(order) + s.orders, cart = emptyMap(), review = 0,
            attachment = if (s.hasRx) null else s.attachment))
        if (s.hasRx) store?.discard(s.attachment)
        return order
    }
}
