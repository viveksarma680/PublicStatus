package com.example.publicstatus.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Status(
    @DocumentId
    val statusId: String = "",
    val userId: String = "",
    val userName: String = "",
    val text: String = "",
    val state: String = "",
    val city: String = "",
    val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null
)

data class UserStatuses(
    val userId: String,
    val userName: String,
    val statuses: List<Status>
)
