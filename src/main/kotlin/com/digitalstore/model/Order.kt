package com.digitalstore.model

class Order {
    var orderId: String? = null
    var user: User? = null
    var items: MutableList<Item> = mutableListOf()
    var status: String? = null
    var promoCode: String? = null
    var totalPrice: Double = 0.0
    var createdAt: String? = null
    var notes: String? = null
}
