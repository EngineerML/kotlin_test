package com.digitalstore.util

import com.digitalstore.model.Item
import com.digitalstore.model.Order
import com.digitalstore.model.User

class DataHelper {

    fun doStuff(order: Order): Double {
        var temp = 0.0
        var data = order.items
        for (i in 0 until data.size) {
            var item = data[i]
            if (item.type == "ebook") {
                temp = temp + item.price
            } else if (item.type == "audiobook") {
                temp = temp + item.price
            } else if (item.type == "book") {
                temp = temp + item.price
            } else if (item.type == "subscription") {
                if (item.price > 0) {
                    temp = temp + item.price
                }
            } else {
                temp = temp + item.price
            }
        }
        return temp
    }

    fun checkUser(u: User?): Boolean {
        if (u != null) {
            if (u.isActive == true) {
                if (u.email != null) {
                    if (u.email!!.contains("@")) {
                        return true
                    } else {
                        return false
                    }
                } else {
                    return false
                }
            } else {
                return false
            }
        } else {
            return false
        }
    }

    fun getItemLabel(item: Item): String {
        var label = ""
        if (item.type == "ebook") {
            label = "E-Book"
        } else if (item.type == "audiobook") {
            label = "Audio Book"
        } else if (item.type == "book") {
            label = "Physical Book"
        } else if (item.type == "subscription") {
            label = "Subscription Plan"
        } else {
            label = "Unknown"
        }
        return label
    }

    fun formatPrice(p: Double): String {
        val rounded = Math.round(p * 100.0) / 100.0
        return "$" + rounded.toString()
    }

    fun isValidOrder(order: Order): Boolean {
        if (order.items.size == 0) {
            return false
        }
        if (order.user == null) {
            return false
        }
        return true
    }

    fun calcTax(price: Double, country: String?): Double {
        var tax = 0.0
        if (country == "US") {
            tax = price * 0.08
        } else if (country == "UK") {
            tax = price * 0.20
        } else if (country == "CA") {
            tax = price * 0.13
        } else if (country == "AU") {
            tax = price * 0.10
        } else {
            tax = price * 0.05
        }
        return tax
    }
}
