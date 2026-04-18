package com.example.myapplication

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class UserRepository {

    companion object {
        private val db = FirebaseFirestore.getInstance()
        private const val USERS_COLLECTION = "users"
        private const val TAG = "FirebaseConnection"

        var loggedInUserId: String? = null
            private set

        suspend fun seedIfNeeded() {
            try {
                Log.d(TAG, "Checking connection to Firestore...")
                // Test read to check connectivity
                val snapshot = db.collection(USERS_COLLECTION).limit(1).get().await()
                
                if (!snapshot.isEmpty) {
                    Log.d(TAG, "Database already has data. Skipping seed.")
                    return
                }

                Log.d(TAG, "Database is EMPTY. Starting 'Perfect' Seeding...")

                val adminData = hashMapOf(
                    "id" to "admin_1",
                    "name" to "System Admin",
                    "email" to "admin@bank.com",
                    "role" to "admin",
                    "pin" to "9999",
                    "status" to "active",
                    "balance" to 0.0,
                    "accountNumber" to "0000000000"
                )

                val user1Data = hashMapOf(
                    "id" to "user_1",
                    "name" to "John Doe",
                    "email" to "john@example.com",
                    "role" to "user",
                    "pin" to "1234",
                    "status" to "active",
                    "accountNumber" to "1234567890",
                    "balance" to 5000.0,
                    "novaCoins" to 100
                )

                // Attempt to write
                db.collection(USERS_COLLECTION).document("admin_1").set(adminData).await()
                Log.d(TAG, "Successfully wrote admin_1")
                
                db.collection(USERS_COLLECTION).document("user_1").set(user1Data).await()
                Log.d(TAG, "Successfully wrote user_1")

                // Seed Transactions for User 1
                val txRef = db.collection(USERS_COLLECTION).document("user_1").collection("transactions")
                txRef.document("t1").set(hashMapOf("title" to "Rent Payment", "amount" to 850.0, "type" to "Debit", "date" to "24 Oct 2024")).await()
                
                Log.d(TAG, "PERFECT CONNECTION: All data seeded successfully!")

            } catch (e: Exception) {
                Log.e(TAG, "CONNECTION ERROR: ${e.message}")
                Log.e(TAG, "Check if your Firebase Rules are set to 'allow read, write: if true;'")
            }
        }
    }

    // ... (rest of the functions remain the same as previous update)
    suspend fun login(email: String): Result<User> {
        return try {
            val snapshot = db.collection(USERS_COLLECTION).whereEqualTo("email", email).get().await()
            if (snapshot.isEmpty) return Result.failure(Exception("User not found"))
            val doc = snapshot.documents.first()
            val user = buildUserFromDoc(doc)
            loggedInUserId = user.id
            Result.success(user)
        } catch (e: Exception) { Result.failure(e) }
    }

    fun logout() { loggedInUserId = null }

    suspend fun getCurrentUser(): User? {
        val uid = loggedInUserId ?: return null
        return try {
            val doc = db.collection(USERS_COLLECTION).document(uid).get().await()
            if (doc.exists()) buildUserFromDoc(doc) else null
        } catch (e: Exception) { null }
    }

    private suspend fun buildUserFromDoc(doc: com.google.firebase.firestore.DocumentSnapshot): User {
        val userId = doc.id
        val txSnap = db.collection(USERS_COLLECTION).document(userId).collection("transactions").get().await()
        val transactions = txSnap.documents.map { d ->
            Transaction(title = d.getString("title") ?: "", amount = d.getDouble("amount") ?: 0.0, type = d.getString("type") ?: "Debit")
        }
        return User(
            id = userId,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            accountNumber = doc.getString("accountNumber") ?: "",
            balance = doc.getDouble("balance") ?: 0.0,
            transactions = transactions
        )
    }
}
