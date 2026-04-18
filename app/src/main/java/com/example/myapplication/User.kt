package com.example.myapplication

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val accountNumber: String = "",
    val pin: String = "",
    val status: String = "active", // active/suspended
    val role: String = "user", // user/admin
    val balance: Double = 0.0,
    val savingsBalance: Double = 0.0,
    val novaCoins: Int = 0,
    val portfolio: List<Investment> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val cards: List<Card> = emptyList(),
    val paymentRequests: List<SplitRequest> = emptyList(),
    val transactions: List<Transaction> = emptyList()
)

data class Transaction(
    val id: String = "",
    val type: String = "Debit", // Debit/Credit
    val title: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val category: String = ""
)

data class Investment(
    val id: String = "",
    val name: String = "",
    val amount: Double = 0.0,
    val shares: Double = 0.0,
    val type: String = ""
)

data class Goal(
    val id: String = "",
    val name: String = "",
    val target: Double = 0.0,
    val current: Double = 0.0,
    val category: String = ""
)

data class Bill(
    val id: String = "",
    val name: String = "",
    val amount: Double = 0.0,
    val dueDate: String = "",
    val category: String = "",
    val status: String = "pending"
)

data class Card(
    val id: String = "",
    val type: String = "Virtual",
    val number: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val limit: Double = 0.0,
    val frozen: Boolean = false,
    val scheme: String = "" // VISA/Mastercard/Rupay
)

data class SplitRequest(
    val id: String = "",
    val fromId: String = "",
    val fromName: String = "",
    val fromAcc: String = "",
    val toId: String = "",
    val toName: String = "",
    val amount: Double = 0.0,
    val note: String = "",
    val status: String = "pending", // pending/paid
    val timestamp: Long = System.currentTimeMillis()
)
