package com.digitalstore

import com.digitalstore.model.Item
import com.digitalstore.model.Order
import com.digitalstore.model.User
import com.digitalstore.service.InventoryManager
import com.digitalstore.service.OrderProcessor

fun main() {
    val processor = OrderProcessor()
    val inventory = InventoryManager()

    val user1 = User().apply {
        id = 1
        name = "Alice Johnson"
        email = "alice@example.com"
        membershipType = "premium"
        totalSpent = 520.0
        isActive = true
        country = "US"
        age = 34
    }

    val user2 = User().apply {
        id = 2
        name = "Bob Smith"
        email = "bob@example.com"
        membershipType = "student"
        totalSpent = 0.0
        isActive = true
        country = "UK"
        age = 21
    }

    val user3 = User().apply {
        id = 3
        name = "Carol White"
        email = "carol@example.com"
        membershipType = "standard"
        totalSpent = 210.0
        isActive = true
        country = "CA"
        age = 45
    }

    val ebook1 = Item().apply {
        itemId = "ITM001"
        title = "Clean Code"
        type = "ebook"
        price = 12.99
        author = "Robert Martin"
        fileSizeMb = 5
        isAvailable = true
        region = "US"
    }

    val audiobook1 = Item().apply {
        itemId = "ITM002"
        title = "The Pragmatic Programmer"
        type = "audiobook"
        price = 24.99
        author = "David Thomas"
        durationHours = 10
        isAvailable = true
        region = "US"
    }

    val book1 = Item().apply {
        itemId = "ITM004"
        title = "Design Patterns"
        type = "book"
        price = 14.99
        author = "Gang of Four"
        isAvailable = true
        region = "US"
    }

    val subscription1 = Item().apply {
        itemId = "ITM005"
        title = "Annual Premium Plan"
        type = "subscription"
        price = 99.99
        isAvailable = true
        region = "GLOBAL"
    }

    val order1 = Order().apply {
        orderId = "ORD-1001"
        user = user1
        items = mutableListOf(ebook1, audiobook1)
        promoCode = "SAVE10"
        status = "pending"
        createdAt = "2024-01-15"
    }

    val order2 = Order().apply {
        orderId = "ORD-1002"
        user = user2
        items = mutableListOf(book1, ebook1)
        promoCode = "NEWUSER"
        status = "pending"
        createdAt = "2024-01-15"
    }

    val order3 = Order().apply {
        orderId = "ORD-1003"
        user = user3
        items = mutableListOf(subscription1)
        promoCode = null
        status = "pending"
        createdAt = "2024-01-15"
    }

    println("========================================")
    println("Processing Order 1 - Premium user with promo")
    println("========================================")
    val result1 = processor.processOrder(order1)
    println("Result: ${result1.message}\n")

    println("========================================")
    println("Processing Order 2 - Student user, first order")
    println("========================================")
    val result2 = processor.processOrder(order2)
    println("Result: ${result2.message}\n")

    println("========================================")
    println("Processing Order 3 - Standard user, subscription")
    println("========================================")
    val result3 = processor.processOrder(order3)
    println("Result: ${result3.message}\n")

    println("========================================")
    processor.generateReport(listOf(order1, order2, order3))
    println("========================================")
    inventory.printStockReport(listOf(user1, user2, user3))
}
