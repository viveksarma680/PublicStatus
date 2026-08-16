package com.example.publicstatus.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.publicstatus.data.location.LocationData
import com.example.publicstatus.ui.component.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onAddStatus: (String, String) -> Unit,
    onViewMyStatuses: () -> Unit,
    onLogout: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var wasRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.isLoading) {
        if (wasRefreshing && !viewModel.isLoading) {
            Toast.makeText(context, "Refreshed", Toast.LENGTH_SHORT).show()
        }
        wasRefreshing = viewModel.isLoading
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Public Status",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    ) 
                },
                actions = {
                    IconButton(onClick = onViewMyStatuses) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "My Statuses")
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = { 
                                showMenu = false
                                onLogout() 
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF075E54),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (viewModel.selectedState.isNotEmpty() && viewModel.selectedCity.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { onAddStatus(viewModel.selectedState, viewModel.selectedCity) },
                    containerColor = Color(0xFF00A884), // WhatsApp green
                    contentColor = Color.White,
                    shape = androidx.compose.foundation.shape.CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Status", modifier = Modifier.size(28.dp))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE9EDEF)),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LocationDropdown(
                        label = "State",
                        selectedOption = viewModel.selectedState,
                        options = LocationData.states,
                        onOptionSelected = { viewModel.onStateSelected(it) },
                        modifier = Modifier.weight(1f)
                    )

                    LocationDropdown(
                        label = "City",
                        selectedOption = viewModel.selectedCity,
                        options = viewModel.cities,
                        onOptionSelected = { viewModel.onCitySelected(it) },
                        modifier = Modifier.weight(1f),
                        enabled = viewModel.selectedState.isNotEmpty()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PullToRefreshBox(
                isRefreshing = viewModel.isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                if (viewModel.isInitialLoading || (viewModel.isLoading && viewModel.statuses.isEmpty())) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF075E54), strokeWidth = 3.dp)
                    }
                } else if (viewModel.selectedCity.isNotEmpty()) {
                    if (viewModel.statuses.isEmpty()) {
                        EmptyStatusesState(city = viewModel.selectedCity)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(viewModel.groupedStatuses, key = { it.userId }) { userGroup ->
                                StatusGroupItem(
                                    userStatuses = userGroup
                                )
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Select a location to see what's happening",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF667781)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { 
                Text(
                    label, 
                    color = if (enabled) Color(0xFF075E54) else Color.Gray,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                ) 
            },
            trailingIcon = { if (enabled) ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE9EDEF),
                focusedBorderColor = Color(0xFF075E54),
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                disabledBorderColor = Color(0xFFE9EDEF).copy(alpha = 0.5f),
                disabledLabelColor = Color.Gray.copy(alpha = 0.5f)
            ),
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyMedium
        )

        if (enabled) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
