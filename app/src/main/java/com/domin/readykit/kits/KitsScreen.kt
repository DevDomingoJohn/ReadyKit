package com.domin.readykit.kits

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.domin.readykit.core.KIT_ICONS
import com.domin.readykit.core.ViewModelFactory

// Function to generate a unique color for each kit based on its index
fun getKitColor(index: Int): Color {
    val hue = (index * 137.5f) % 360f // Use golden angle to distribute colors evenly
    return Color.hsv(hue, 0.6f, 0.9f)
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KitsScreen(
    showAddDialog: Boolean,
    onDismissDialog: () -> Unit,
    onKitClick: (Int, String) -> Unit,
    viewModel: KitViewModel = viewModel(factory = ViewModelFactory())
) {
    val kits by viewModel.kitsUiState.observeAsState(initial = emptyList())
    var selectedKitForOptions by remember { mutableStateOf<KitUiState?>(null) }
    var showOptionsDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (kits.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No Kits Yet",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Click + to add your first kit",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OverallReadinessChart(kits)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                items(kits) { kit ->
                    KitCard(
                        name = kit.name,
                        iconName = kit.icon,
                        progress = kit.progress,
                        packedCount = kit.packedCount,
                        totalCount = kit.totalCount,
                        onClick = { onKitClick(kit.kitId, kit.name) },
                        onLongClick = { 
                            selectedKitForOptions = kit 
                            showOptionsDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddKitDialog(
            onDismiss = onDismissDialog,
            onConfirm = { name, icon ->
                viewModel.addKit(name, icon)
                onDismissDialog()
            }
        )
    }

    if (showOptionsDialog && selectedKitForOptions != null) {
        ModalBottomSheet(
            onDismissRequest = { showOptionsDialog = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = selectedKitForOptions!!.name,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp, start = 16.dp)
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Rename") },
                    leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showOptionsDialog = false
                        showRenameDialog = true
                    }
                )
                ListItem(
                    headlineContent = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                    leadingContent = { 
                        Icon(
                            Icons.Default.Delete, 
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        ) 
                    },
                    modifier = Modifier.clickable {
                        showOptionsDialog = false
                        showDeleteConfirm = true
                    }
                )
            }
        }
    }

    if (showRenameDialog && selectedKitForOptions != null) {
        RenameKitDialog(
            currentName = selectedKitForOptions!!.name,
            onDismiss = { 
                showRenameDialog = false 
                selectedKitForOptions = null
            },
            onConfirm = { newName ->
                viewModel.renameKit(selectedKitForOptions!!.kitId, newName)
                showRenameDialog = false
                selectedKitForOptions = null
            }
        )
    }

    if (showDeleteConfirm && selectedKitForOptions != null) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteConfirm = false 
                selectedKitForOptions = null
            },
            title = { Text("Delete Kit") },
            text = { Text("Are you sure you want to delete '${selectedKitForOptions!!.name}'? This will also delete all items inside it.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteKit(selectedKitForOptions!!.kitId)
                    showDeleteConfirm = false
                    selectedKitForOptions = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDeleteConfirm = false 
                    selectedKitForOptions = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverallReadinessChart(kits: List<KitUiState>) {
    val totalItems = kits.sumOf { it.totalCount }
    val totalPacked = kits.sumOf { it.packedCount }
    val unpackedCount = totalItems - totalPacked
    
    val readinessPercentage = if (totalItems > 0) (totalPacked.toFloat() / totalItems * 100).toInt() else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Overall Readiness",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    var startAngle = -90f
                    
                    if (totalItems == 0) {
                        drawArc(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else {
                        // 1. Draw Packed Segments by Kit
                        kits.forEachIndexed { index, kit ->
                            if (kit.packedCount > 0) {
                                val sweepAngle = (kit.packedCount.toFloat() / totalItems) * 360f
                                drawArc(
                                    color = getKitColor(index),
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt)
                                )
                                startAngle += sweepAngle
                            }
                        }

                        // 2. Draw Unpacked Segment (Gray)
                        if (unpackedCount > 0) {
                            val sweepAngle = (unpackedCount.toFloat() / totalItems) * 360f
                            drawArc(
                                color = Color.LightGray.copy(alpha = 0.3f),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt)
                            )
                        }
                    }
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$readinessPercentage%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Packed",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                maxItemsInEachRow = 3
            ) {
                kits.forEachIndexed { index, kit ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(getKitColor(index))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(kit.name, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun RenameKitDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newName by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Kit") },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Kit Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newName.isNotBlank()) {
                        onConfirm(newName)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddKitDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var kitName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("Backpack") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Kit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = kitName,
                    onValueChange = { kitName = it },
                    label = { Text("Kit Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Select Icon", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(KIT_ICONS.keys.toList()) { iconKey ->
                            val icon = KIT_ICONS[iconKey]!!
                            val isSelected = selectedIcon == iconKey
                            
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary 
                                                else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedIcon = iconKey },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = iconKey,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (kitName.isNotBlank()) {
                        onConfirm(kitName, selectedIcon)
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KitCard(
    name: String,
    iconName: String,
    progress: Float,
    packedCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val icon = KIT_ICONS[iconName] ?: Icons.Default.Backpack

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                )
                Text(
                    text = "$packedCount/$totalCount packed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
