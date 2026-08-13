package com.example.publicstatus.ui.addstatus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.publicstatus.data.model.Status
import com.google.firebase.Timestamp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class AddStatusViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    var text by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun updateText(value: String) {
        text = value
    }

    fun publishStatus(state: String, city: String, onSuccess: () -> Unit) {
        if (text.isBlank()) {
            error = "Status cannot be empty"
            return
        }

        val user = auth.currentUser
        if (user == null) {
            error = "User not logged in"
            return
        }

        val now = Timestamp.now()
//        val expiresAt = Timestamp(java.util.Date(now.toDate().time + 15* 60 * 1000))

        val expiresAt = Timestamp(
            java.util.Date(now.toDate().time + 24 * 60 * 60 * 1000)
        )

        isLoading = true
        val status = Status(
            userId = user.uid,
            userName = user.email ?: "Anonymous",
            text = text,
            state = state,
            city = city,
            createdAt = now,
            expiresAt = expiresAt
        )

        db.collection("statuses")
            .add(status)
            .addOnSuccessListener {
                isLoading = false
                onSuccess()
            }
            .addOnFailureListener { e ->
                isLoading = false
                error = e.message ?: "Failed to publish status"
            }
    }
}
