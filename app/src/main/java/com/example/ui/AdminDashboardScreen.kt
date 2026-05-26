package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import com.example.model.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    val materials by viewModel.allMaterials.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("PDF") }
    var subject by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Material")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(title = "Total Users", value = users.size.toString(), modifier = Modifier.weight(1f))
                StatCard(title = "Materials", value = materials.size.toString(), modifier = Modifier.weight(1f))
            }
            
            HorizontalDivider()

            Text(
                "Registered Users (${users.size})",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(users) { user ->
                    ListItem(
                        headlineContent = { Text(user.userId) },
                        supportingContent = { Text("Device: ${user.deviceId ?: "None"}") },
                        trailingContent = {
                            Switch(
                                checked = user.isActive,
                                onCheckedChange = { viewModel.toggleUserStatus(user) }
                            )
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Upload Secure Material") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    TextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = type == "PDF", onClick = { type = "PDF" })
                        Text("PDF")
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = type == "PPT", onClick = { type = "PPT" })
                        Text("PPT")
                    }
                    
                    TextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Mockup Content") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && subject.isNotBlank() && content.isNotBlank()) {
                        viewModel.addMaterial(title, type, subject, content)
                        showDialog = false
                        title = ""; subject = ""; content = ""
                    }
                }) {
                    Text("Secure Upload")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.Start) {
            Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
