package com.example.publicstatus.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.publicstatus.data.model.Status
import java.text.SimpleDateFormat
import java.util.*

private val AvatarColors = listOf(
    Color(0xFF128C7E), Color(0xFF075E54), Color(0xFF25D366),
    Color(0xFF34B7F1), Color(0xFFF15C5C), Color(0xFFE15BBA),
    Color(0xFF815BE1), Color(0xFF5BE1BB), Color(0xFFE1D15B)
)

private fun getAvatarColor(name: String): Color {
    val index = name.hashCode().let { if (it < 0) -it else it } % AvatarColors.size
    return AvatarColors[index]
}

@Composable
fun EmptyStatusesState(city: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Simple illustration using icons
        Box(
            modifier = Modifier
                .size(200.dp)
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background city-like shapes or icon
            Icon(
                imageVector = Icons.Default.LocationCity,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = Color(0xFFD1F4CC).copy(alpha = 0.8f)
            )
            // Some "clouds" using simple circles
            Surface(
                modifier = Modifier.size(40.dp).offset(x = (-60).dp, y = (-20).dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color(0xFFE9EDEF).copy(alpha = 0.5f)
            ) {}
            Surface(
                modifier = Modifier.size(30.dp).offset(x = 50.dp, y = 20.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color(0xFFE9EDEF).copy(alpha = 0.5f)
            ) {}
            
            // Floating chat bubble
            Surface(
                modifier = Modifier
                    .size(60.dp)
                    .offset(x = 20.dp, y = (-40).dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = Color(0xFF67CBB0)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }
            }
        }

        Text(
            text = "No public statuses yet in $city",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = Color(0xFF1C1B1F),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Be the first person to share what's happening in your city.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF667781),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 48.dp)
        )
    }
}

@Composable
fun StatusGroupItem(
    userStatuses: com.example.publicstatus.data.model.UserStatuses
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = getAvatarColor(userStatuses.userName)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (userStatuses.userName.firstOrNull() ?: '?').toString().uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userStatuses.userName.split("@").firstOrNull() ?: userStatuses.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            userStatuses.statuses.forEachIndexed { index, status ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = Color(0xFFD9DEE1)
                    )
                }
                
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = status.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 22.sp,
                            fontSize = 15.sp
                        ),
                        color = Color(0xFF1C1B1F)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatTimestamp(status.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF667781),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusItem(
    status: Status,
    isOwnStatus: Boolean,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Status") },
            text = { Text("Are you sure you want to delete this status?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteDialog = false }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = getAvatarColor(status.userName)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (status.userName.firstOrNull() ?: '?').toString().uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.userName.split("@").firstOrNull() ?: status.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatTimestamp(status.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF667781) // Subtle grey for timestamps
                    )
                }

                if (isOwnStatus) {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFF667781).copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = status.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 22.sp,
                    fontSize = 15.sp
                ),
                color = Color(0xFF1C1B1F)
            )
        }
    }
}

fun formatTimestamp(timestamp: com.google.firebase.Timestamp?): String {
    if (timestamp == null) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(timestamp.toDate())
}
