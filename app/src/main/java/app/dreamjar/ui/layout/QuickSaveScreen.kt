// L3v4 — QuickSaveScreen.kt
package app.dreamjar.ui.layout

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.dreamjar.model.Dream
import kotlin.math.roundToInt

@Composable
fun QuickSaveScreen(
    dreams: List<Dream>,
    categories: List<String>,
    onSave: (amount: Double, category: String, rainyDay: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Other") }
    var customCategory by remember { mutableStateOf("") }
    var rainyDay by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // --- Amount field ---
            UnderlineTextField(
                value = amount,
                onValueChange = { if (it.all { c -> c.isDigit() }) amount = it },
                label = "Amount",
                prefix = "₹",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- Category dropdown ---
            var expanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(category)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                expanded = false
                            }
                        )
                    }
                }
            }

            // --- Custom category if "Other" ---
            if (category == "Other") {
                Spacer(modifier = Modifier.height(12.dp))
                UnderlineTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = "Custom category",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Rainy Day Toggle ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rainyDay = !rainyDay }
            ) {
                Checkbox(
                    checked = rainyDay,
                    onCheckedChange = { rainyDay = it }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send all to Rainy Day Fund")
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- Progress Section ---
            val amt = amount.toDoubleOrNull() ?: 0.0
            if (rainyDay) {
                Text(
                    text = if (amt > 0) "₹$amt will be saved to Rainy Day Fund" else "Enter amount to save",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(dreams.size) { index ->
                        val dream = dreams[index]
                        val baseProgress = if (dream.targetAmount > 0)
                            dream.savedAmount.toFloat() / dream.targetAmount.toFloat()
                        else 0f
                        val projected = if (dream.targetAmount > 0)
                            (dream.savedAmount + amt / dreams.size).toFloat() / dream.targetAmount.toFloat()
                        else baseProgress

                        val animatedExtra by animateFloatAsState(
                            targetValue = if (amt > 0) projected - baseProgress else 0f
                        )

                        Column {
                            Text(dream.name, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .background(Color.LightGray.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(baseProgress)
                                        .background(Color(0xFFA5D6A7)) // Green
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(baseProgress + animatedExtra)
                                        .background(Color(0xFF90A4AE)) // Muted gray-blue
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Save + Cancel buttons ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    val amtDouble = amount.toDoubleOrNull() ?: 0.0
                    if (amtDouble > 0) {
                        val finalCategory = if (category == "Other" && customCategory.isNotBlank()) {
                            customCategory
                        } else {
                            category
                        }
                        onSave(amtDouble, finalCategory, rainyDay)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
            OutlinedButton(
                onClick = { onCancel() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Cancel")
            }
        }
    }
}

@Composable
fun UnderlineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    prefix: String? = null,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth()
    ) { innerTextField ->
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (prefix != null) {
                    Text(prefix, fontSize = 16.sp, color = Color.Black)
                    Spacer(Modifier.width(4.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(label, color = Color.Gray, fontSize = 16.sp)
                    }
                    innerTextField()
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.LightGray.copy(alpha = 0.6f)) // Engraved style
            )
        }
    }
}
