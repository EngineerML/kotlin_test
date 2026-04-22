package com.digitalstore.service

import com.digitalstore.model.Order
import com.digitalstore.model.OrderResult
import com.digitalstore.util.DataHelper

class OrderProcessor {

    private val helper = DataHelper()
    private val inventory = InventoryManager()
    private val delivery = DeliveryService()

    fun processOrder(order: Order): OrderResult {
        var result = OrderResult()

        if (!helper.isValidOrder(order)) {
            result.success = false
            result.message = "Invalid order"
            return result
        }

        if (!helper.checkUser(order.user)) {
            result.success = false
            result.message = "User validation failed"
            return result
        }

        for (item in order.items) {
            if (!inventory.checkStock(item.itemId)) {
                result.success = false
                result.message = "Item out of stock: ${item.title}"
                return result
            }
        }

        var subtotal = helper.doStuff(order)
        var discount = 0.0
        var user = order.user!!

        if (user.membershipType == "premium") {
            if (subtotal > 50) {
                discount = subtotal * 0.15
            } else if (subtotal > 20) {
                discount = subtotal * 0.10
            } else {
                discount = subtotal * 0.05
            }
        } else if (user.membershipType == "standard") {
            if (subtotal > 50) {
                discount = subtotal * 0.08
            } else if (subtotal > 20) {
                discount = subtotal * 0.05
            } else {
                discount = 0.0
            }
        } else if (user.membershipType == "student") {
            discount = subtotal * 0.20
            if (discount > 15.0) {
                discount = subtotal * 0.20
            }
        } else {
            discount = 0.0
        }

        if (order.promoCode != null) {
            if (order.promoCode == "SAVE10") {
                discount = discount + (subtotal * 0.10)
            } else if (order.promoCode == "SAVE20") {
                discount = discount + (subtotal * 0.20)
            } else if (order.promoCode == "FREESHIP") {
                println("Free shipping applied")
            } else if (order.promoCode == "STUDENT15") {
                if (user.membershipType == "student") {
                    discount = discount + (subtotal * 0.15)
                }
            } else if (order.promoCode == "NEWUSER") {
                if (user.totalSpent == 0.0) {
                    discount = discount + 5.0
                } else {
                    println("NEWUSER promo only valid for first order")
                }
            }
        }

        var itemTypeBonus = 0.0
        for (item in order.items) {
            if (item.type == "subscription") {
                if (user.membershipType == "premium") {
                    itemTypeBonus += item.price * 0.10
                }
            }
        }
        discount += itemTypeBonus

        if (discount > subtotal) {
            discount = subtotal
        }

        var priceAfterDiscount = subtotal - discount
        var tax = helper.calcTax(priceAfterDiscount, user.country)
        var finalPrice = priceAfterDiscount + tax

        var loyaltyBonus = 0.0
        if (user.totalSpent > 500) {
            loyaltyBonus = finalPrice * 0.05
            finalPrice = finalPrice - loyaltyBonus
        } else if (user.totalSpent > 200) {
            loyaltyBonus = finalPrice * 0.02
            finalPrice = finalPrice - loyaltyBonus
        }

        for (item in order.items) {
            inventory.reserveItem(item.itemId)
        }

        user.totalSpent = user.totalSpent + finalPrice

        var deliveryInfo = delivery.prepareDelivery(order)
        delivery.sendConfirmationEmail(order, deliveryInfo)

        order.status = "confirmed"
        order.totalPrice = finalPrice

        result.success = true
        result.message = "Order processed successfully"
        result.finalPrice = finalPrice
        result.appliedDiscount = discount
        result.delivery = deliveryInfo

        println("Order ${order.orderId} processed.")
        println("Subtotal: ${helper.formatPrice(subtotal)}")
        println("Discount: ${helper.formatPrice(discount)}")
        println("Tax: ${helper.formatPrice(tax)}")
        println("Loyalty Bonus: ${helper.formatPrice(loyaltyBonus)}")
        println("Final Price: ${helper.formatPrice(finalPrice)}")
        println("Delivery: ${deliveryInfo.method} | ETA: ${deliveryInfo.estimatedDays} days")

        return result
    }

    fun processMultipleOrders(orders: List<Order>): List<OrderResult> {
        var results = mutableListOf<OrderResult>()
        var totalRevenue = 0.0
        var successCount = 0
        var failCount = 0

        for (order in orders) {
            var res = processOrder(order)
            results.add(res)
            if (res.success) {
                totalRevenue = totalRevenue + res.finalPrice
                successCount++
            } else {
                failCount++
            }
        }

        println("=== BATCH SUMMARY ===")
        println("Total Orders: ${orders.size}")
        println("Successful: $successCount")
        println("Failed: $failCount")
        println("Total Revenue: ${helper.formatPrice(totalRevenue)}")

        return results
    }

    fun generateReport(orders: List<Order>) {
        println("=== ORDER REPORT ===")
        var totalItems = 0
        var ebookCount = 0
        var audiobookCount = 0
        var bookCount = 0
        var subscriptionCount = 0

        for (order in orders) {
            for (item in order.items) {
                totalItems++
                if (item.type == "ebook") {
                    ebookCount++
                } else if (item.type == "audiobook") {
                    audiobookCount++
                } else if (item.type == "book") {
                    bookCount++
                } else if (item.type == "subscription") {
                    subscriptionCount++
                }
            }
        }

        println("Total Items Sold: $totalItems")
        println("Ebooks: $ebookCount")
        println("Audiobooks: $audiobookCount")
        println("Physical Books: $bookCount")
        println("Subscriptions: $subscriptionCount")

        var premiumUsers = 0
        var standardUsers = 0
        var studentUsers = 0
        for (order in orders) {
            if (order.user?.membershipType == "premium") premiumUsers++
            else if (order.user?.membershipType == "standard") standardUsers++
            else if (order.user?.membershipType == "student") studentUsers++
        }

        println("Premium Orders: $premiumUsers")
        println("Standard Orders: $standardUsers")
        println("Student Orders: $studentUsers")
    }
}
