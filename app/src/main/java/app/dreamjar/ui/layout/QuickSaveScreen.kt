package app.dreamjar.ui.quicksave

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dreamjar.model.DreamEntity
import app.dreamjar.model.MissionEntity
import app.dreamjar.ui.components.TriColorProgressBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSaveScreen(
    dreams: List<DreamEntity>,
    missions: List<MissionEntity>,
    onSave: (amount: Int, category: String, rainyDay: Boolean, targetId: Int?) -> Unit,
    onCancel: () -> Unit,
    currencySymbol: String = "₹"
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Other") }
    val categories = listOf("Food", "Clothes", "Entertainment", "Gadgets", "Gifts", "Guilty Pleasure", "Other")
    val categoryIcons = mapOf(
        "Food" to Icons.Default.Restaurant,
        "Clothes" to Icons.Default.Checkroom,
        "Entertainment" to Icons.Default.Movie,
        "Gadgets" to Icons.Default.PhoneAndroid,
        "Gifts" to Icons.Default.CardGiftcard,
        "Guilty Pleasure" to Icons.Default.EmojiEmotions,
        "Other" to Icons.Default.MoreHoriz
    )

    var rainyChecked by remember { mutableStateOf(false) }
    var selectedMissionId by remember { mutableStateOf<Int?>(null) }
    var selectedDreamId by remember { mutableStateOf<Int?>(null) }

    var showSplash by remember { mutableStateOf(false) }
    var lastSavedAmount by remember { mutableStateOf(0) }

    var catExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Center fields
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ---------- Amount field ----------
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(currencySymbol, fontSize = 20.sp, modifier = Modifier.padding(end = 8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Amount", color = Color.Gray, fontSize = 12.sp)
                    BasicTextField(
                        value = amountText,
                        onValueChange = { new -> amountText = new.filter { it.isDigit() } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(fontSize = 20.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Divider(modifier = Modifier.height(2.dp), color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ---------- Category dropdown ----------
            ExposedDropdownMenuBox(
                expanded = catExpanded,
                onExpandedChange = { catExpanded = !catExpanded },
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                TextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = TextFieldDefaults.textFieldColors(
                        containerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Gray,
                        unfocusedIndicatorColor = Color.Gray
                    )
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    categories.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            leadingIcon = { categoryIcons[option]?.let { ic -> Icon(ic, contentDescription = option) } },
                            onClick = {
                                selectedCategory = option
                                catExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ---------- Rainy checkbox ----------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rainyChecked,
                    onCheckedChange = {
                        rainyChecked = it
                        if (it) {
                            selectedMissionId = null
                            selectedDreamId = null
                        }
                    }
                )
                Text("Save to Rainy Day Fund")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ---------- Dreams & Missions ----------
            if (!rainyChecked) {
                LazyColumn(modifier = Modifier.height(240.dp).fillMaxWidth()) {
                    // Missions
                    items(missions) { mission ->
                        val members = dreams.filter { it.missionId == mission.id }
                        val saved = members.sumOf { it.savedAmount }
                        val target = members.sumOf { it.targetAmount }
                        val entered = amountText.toIntOrNull() ?: 0
                        val savedProgress = if (target > 0) saved.toFloat() / target else 0f
                        val newProgress = if (target > 0) (saved + entered).toFloat() / target else savedProgress

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    selectedMissionId = mission.id
                                    selectedDreamId = null
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(mission.name, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                TriColorProgressBar(
                                    savedProgress = savedProgress,
                                    newProgress = newProgress,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Standalone dreams
                    items(dreams.filter { it.missionId == null && !it.isRainyFund }) { dream ->
                        val saved = dream.savedAmount
                        val target = dream.targetAmount
                        val entered = amountText.toIntOrNull() ?: 0
                        val savedProgress = if (target > 0) saved.toFloat() / target else 0f
                        val newProgress = if (target > 0) (saved + entered).toFloat() / target else savedProgress

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    selectedDreamId = dream.id
                                    selectedMissionId = null
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(dream.name, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                TriColorProgressBar(
                                    savedProgress = savedProgress,
                                    newProgress = newProgress,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                val rainy = dreams.find { it.isRainyFund }
                Text("So far saved: ₹${rainy?.savedAmount ?: 0}")
                if (lastSavedAmount > 0) Text("Added ₹$lastSavedAmount this time")
            }
        }

        // ---------- Save/Cancel ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    if (amt <= 0) {
                        Toast.makeText(context, "Please enter a valid amount (integer > 0)", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    lastSavedAmount = amt
                    showSplash = true
                    val targetId = when {
                        rainyChecked -> null
                        selectedMissionId != null -> selectedMissionId
                        selectedDreamId != null -> selectedDreamId
                        else -> null
                    }
                    onSave(amt, selectedCategory, rainyChecked, targetId)
                    scope.launch {
                        delay(2500)
                        showSplash = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Now") }

            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }

        // ---------- Splash overlay ----------
        if (showSplash) {
            Surface(color = Color.White.copy(alpha = 0.95f), modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("✔", style = MaterialTheme.typography.displayLarge, color = Color(0xFF1565C0))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Congratulations — saved ₹$lastSavedAmount!", fontSize = 18.sp)
                }
            }
        }
    }
}
