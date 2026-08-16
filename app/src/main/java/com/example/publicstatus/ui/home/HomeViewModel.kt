package com.example.publicstatus.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.publicstatus.data.location.LocationData
import com.example.publicstatus.data.model.Status
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    private var statusListener: ListenerRegistration? = null

    var selectedState by mutableStateOf("")
        private set

    var selectedCity by mutableStateOf("")
        private set

    var cities by mutableStateOf<List<String>>(emptyList())
        private set

    var statuses by mutableStateOf<List<Status>>(emptyList())
        private set

    var groupedStatuses by mutableStateOf<List<com.example.publicstatus.data.model.UserStatuses>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isInitialLoading by mutableStateOf(true)
        private set

    init {
        loadUserLocation()
    }

    private fun loadUserLocation() {
        val user = auth.currentUser
        if (user == null) {
            isInitialLoading = false
            return
        }

        isInitialLoading = true
        db.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val savedState = document.getString("selectedState") ?: ""
                    val savedCity = document.getString("selectedCity") ?: ""

                    if (savedState.isNotEmpty()) {
                        selectedState = savedState
                        cities = LocationData.locations[savedState] ?: emptyList()
                        if (savedCity.isNotEmpty() && cities.contains(savedCity)) {
                            selectedCity = savedCity
                            // Directly fetch statuses before hiding initial loading
                            fetchStatusesInternal(onComplete = {
                                isInitialLoading = false
                            })
                            return@addOnSuccessListener
                        }
                    }
                }
                isInitialLoading = false
            }
            .addOnFailureListener {
                isInitialLoading = false
            }
    }

    fun onStateSelected(state: String) {
        selectedState = state
        selectedCity = ""
        cities = LocationData.locations[state] ?: emptyList()
        statuses = emptyList()

        saveUserLocation(state, "")
    }

    fun onCitySelected(city: String) {
        selectedCity = city
        saveUserLocation(selectedState, city)
        fetchStatuses()
    }

    fun deleteStatus(statusId: String) {
        db.collection("statuses").document(statusId).delete()
    }

    fun refresh() {
        fetchStatuses()
    }

    private fun saveUserLocation(state: String, city: String) {
        val user = auth.currentUser ?: return
        val data = mapOf(
            "selectedState" to state,
            "selectedCity" to city
        )
        db.collection("users").document(user.uid)
            .set(data)
    }

    fun fetchStatuses() {
        fetchStatusesInternal()
    }

    private fun fetchStatusesInternal(onComplete: (() -> Unit)? = null) {
        if (selectedState.isEmpty() || selectedCity.isEmpty()) {
            onComplete?.invoke()
            return
        }

        statusListener?.remove()

        isLoading = true
        statusListener = db.collection("statuses")
            .whereEqualTo("state", selectedState)
            .whereEqualTo("city", selectedCity)
            .whereGreaterThan("expiresAt", com.google.firebase.Timestamp.now())
            .orderBy("expiresAt", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                viewModelScope.launch {
                    // Small delay to ensure the refresh animation is visible
                    delay(800)
                    isLoading = false
                    onComplete?.invoke()
                }
                
                if (error != null) {
                    android.util.Log.e("HomeViewModel", "Firestore Error: ${error.message}")
                    // If you see a link in Logcat, please click it to create the index!
                    return@addSnapshotListener
                }

                if (value != null) {
                    val rawStatuses = value.toObjects(Status::class.java)
                    statuses = rawStatuses
                    
                    groupedStatuses = rawStatuses.groupBy { it.userId }
                        .map { (userId, userStatuses) ->
                            com.example.publicstatus.data.model.UserStatuses(
                                userId = userId,
                                userName = userStatuses.firstOrNull()?.userName ?: "Unknown",
                                statuses = userStatuses.sortedByDescending { it.createdAt }
                            )
                        }
                        .sortedByDescending { it.statuses.firstOrNull()?.createdAt }
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        statusListener?.remove()
    }
}
