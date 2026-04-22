package com.digitalstore.model

class OrderResult {
    var success: Boolean = false
    var message: String? = null
    var finalPrice: Double = 0.0
    var delivery: DeliveryInfo? = null
    var appliedDiscount: Double = 0.0
}
