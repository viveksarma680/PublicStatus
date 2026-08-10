package com.example.publicstatus.ui.mystatuses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.publicstatus.data.model.Status
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MyStatusesViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private var statusListener: ListenerRegistration? = null

    var statuses by mutableStateOf<List<Status>>(emptyList())
        private set

    var userEmail by mutableStateOf("")
        private set

    var userName by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    init {
        val user = auth.currentUser
        userEmail = user?.email ?: ""
        userName = user?.displayName ?: ""
        fetchMyStatuses()
    }

    fun fetchMyStatuses() {
        val user = auth.currentUser ?: return

        statusListener?.remove()
        isLoading = true
        statusListener = db.collection("statuses")
            .whereEqualTo("userId", user.uid)
            .whereGreaterThan("expiresAt", com.google.firebase.Timestamp.now())
            .orderBy("expiresAt", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                isLoading = false
                if (error != null) {
                    android.util.Log.e("MyStatusesViewModel", "Listen failed: ${error.message}")
                    return@addSnapshotListener
                }

                if (value != null) {
                    statuses = value.toObjects(Status::class.java)
                }
            }
    }

    fun deleteStatus(statusId: String) {
        db.collection("statuses").document(statusId).delete()
    }

    override fun onCleared() {
        super.onCleared()
        statusListener?.remove()
    }
}
