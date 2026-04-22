package com.digitalstore.service

import com.digitalstore.model.DeliveryInfo
import com.digitalstore.model.Order

class DeliveryService {

    fun prepareDelivery(order: Order): DeliveryInfo {
        var info = DeliveryInfo()
        var hasPhysical = false
        var hasDigital = false

        for (item in order.items) {
            if (item.type == "book") {
                hasPhysical = true
            }
            if (item.type == "ebook" || item.type == "audiobook" || item.type == "subscription") {
                hasDigital = true
            }
        }

        if (hasPhysical && hasDigital) {
            info.method = "mixed"
            info.estimatedDays = 5
            info.downloadUrl = "https://downloads.digitalstore.com/order/" + order.orderId
            info.trackingCode = "TRK-" + order.orderId
            info.deliveryEmail = order.user?.email
        } else if (hasPhysical) {
            info.method = "physical"
            info.estimatedDays = 7
            info.trackingCode = "TRK-" + order.orderId
            info.deliveryEmail = order.user?.email
        } else if (hasDigital) {
            info.method = "digital"
            info.estimatedDays = 0
            info.downloadUrl = "https://downloads.digitalstore.com/order/" + order.orderId
            info.deliveryEmail = order.user?.email
        } else {
            info.method = "unknown"
            info.estimatedDays = -1
        }

        return info
    }

    fun sendConfirmationEmail(order: Order, info: DeliveryInfo) {
        val email = order.user?.email
        if (email != null) {
            println("[EMAIL] Sending confirmation to $email")
            println("[EMAIL] Order: ${order.orderId}")
            println("[EMAIL] Method: ${info.method}")
            if (info.downloadUrl != null) {
                println("[EMAIL] Download: ${info.downloadUrl}")
            }
            if (info.trackingCode != null) {
                println("[EMAIL] Tracking: ${info.trackingCode}")
            }
        } else {
            println("[EMAIL] No email address found for order ${order.orderId}")
        }
    }
}
