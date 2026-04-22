package com.digitalstore.service

import com.digitalstore.model.Item
import com.digitalstore.model.Order
import com.digitalstore.model.User

class InventoryManager {

    private var stock: MutableMap<String, Int> = mutableMapOf(
        "ITM001" to 10,
        "ITM002" to 5,
        "ITM003" to 0,
        "ITM004" to 99,
        "ITM005" to 3
    )

    private var prices: MutableMap<String, Double> = mutableMapOf(
        "ITM001" to 12.99,
        "ITM002" to 24.99,
        "ITM003" to 9.99,
        "ITM004" to 14.99,
        "ITM005" to 99.99
    )

    fun checkStock(itemId: String?): Boolean {
        if (itemId == null) return false
        val qty = stock[itemId]
        if (qty != null) {
            if (qty > 0) {
                return true
            }
        }
        return false
    }

    fun reserveItem(itemId: String?): Boolean {
        if (itemId == null) return false
        val qty = stock[itemId]
        if (qty != null && qty > 0) {
            stock[itemId] = qty - 1
            return true
        }
        return false
    }

    fun getPrice(itemId: String?): Double {
        if (itemId == null) return 0.0
        return prices[itemId] ?: 0.0
    }

    fun addStock(itemId: String, qty: Int) {
        val current = stock[itemId]
        if (current != null) {
            stock[itemId] = current + qty
        } else {
            stock[itemId] = qty
        }
    }

    fun printStockReport(users: List<User>) {
        println("=== STOCK REPORT ===")
        for (entry in stock.entries) {
            println("Item: ${entry.key} | Qty: ${entry.value} | Price: ${prices[entry.key]}")
        }
        println("=== ACTIVE USERS: ${users.filter { it.isActive }.size} ===")
        for (u in users) {
            if (u.isActive) {
                println("  User: ${u.name} | Spent: ${u.totalSpent} | Country: ${u.country}")
            }
        }
    }
}
