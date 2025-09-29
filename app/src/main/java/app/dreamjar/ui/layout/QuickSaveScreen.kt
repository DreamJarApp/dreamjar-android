package app.dreamjar.ui.layout

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.dreamjar.viewmodel.QuickSaveViewModel
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QuickSaveScreen(
    onSave: (Int, String, Boolean) -> Unit,
    onCancel: () -> Unit,
    viewModel: QuickSaveViewModel = viewModel()
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    var amount by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }
    var rainyDay by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    // Observe categories from VM
    val categories by viewModel.categories.collectAsState(initial = emptyList())

    // Filtered list: all if blank, else filter
    val filtered = remember(categories, categoryInput) {
        if (categoryInput.isBlank()) categories
        else categories.filter { it.name.contains(categoryInput, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Quick Save", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Category field + dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = categoryInput,
                onValueChange = {
                    categoryInput = it
                    expanded = true // keep dropdown open while typing
                },
                label = { Text("Category") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true
            )

            // Always show dropdown if expanded = true
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                    keyboardController?.hide()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
            ) {
                val displayList = if (categoryInput.isBlank()) categories else filtered

                displayList.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            categoryInput = cat.name
                            expanded = false
                            keyboardController?.hide()
                        }
                    )
                }
            }
        }

        // Force focus & keyboard + dropdown open on first launch
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
            expanded = true
            keyboardController?.show()
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = rainyDay, onCheckedChange = { rainyDay = it })
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add to Rainy Day Fund")
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = {
                keyboardController?.hide()
                onCancel()
            }) {
                Text("Cancel")
            }

            Button(onClick = {
                val amt = amount.toIntOrNull() ?: 0
                if (amt <= 0) return@Button

                val saveOk = viewModel.handleCategorySave(categoryInput) {
                    Toast.makeText(
                        context,
                        "No more new categories, please select an existing one",
                        Toast.LENGTH_LONG
                    ).show()
                }

                if (saveOk) {
                    keyboardController?.hide()
                    onSave(amt, categoryInput, rainyDay)
                }
            }) {
                Text("Save")
            }
        }
    }
}
