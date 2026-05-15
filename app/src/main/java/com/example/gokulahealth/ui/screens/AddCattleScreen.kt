package com.example.gokulahealth.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gokulahealth.data.model.Cattle
import com.example.gokulahealth.viewmodel.CattleViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCattleScreen(
    onNavigateBack: () -> Unit,
    viewModel: CattleViewModel = viewModel()
) {
    val context = LocalContext.current

    // Form state
    var name by remember { mutableStateOf("") }
    var earTagId by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var purchasePrice by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var savedPhotoPath by remember { mutableStateOf<String?>(null) }
    var showErrors by remember { mutableStateOf(false) }

    // Date of birth — default to today
    val calendar = remember { Calendar.getInstance() }
    var dateOfBirth by remember { mutableStateOf(calendar.timeInMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            photoUri = it
            // Copy image to app's internal storage so it persists
            val inputStream = context.contentResolver.openInputStream(it)
            val file = File(context.filesDir, "cow_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            savedPhotoPath = file.absolutePath
        }
    }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateOfBirth
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { dateOfBirth = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register Cattle", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Photo picker
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .border(
                        2.dp,
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    )
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Cattle photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🐄", style = MaterialTheme.typography.displaySmall)
                        Text(
                            "Add Photo",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Name field
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Cattle Name *") },
                placeholder = { Text("e.g. Ganga") },
                modifier = Modifier.fillMaxWidth(),
                isError = showErrors && name.isBlank(),
                supportingText = {
                    if (showErrors && name.isBlank())
                        Text("Name is required", color = MaterialTheme.colorScheme.error)
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ear Tag ID
            OutlinedTextField(
                value = earTagId,
                onValueChange = { earTagId = it },
                label = { Text("Ear Tag ID *") },
                placeholder = { Text("e.g. GH-001") },
                modifier = Modifier.fillMaxWidth(),
                isError = showErrors && earTagId.isBlank(),
                supportingText = {
                    if (showErrors && earTagId.isBlank())
                        Text("Ear Tag ID is required", color = MaterialTheme.colorScheme.error)
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Breed
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Breed *") },
                placeholder = { Text("e.g. HF Cross, Gir, Sahiwal") },
                modifier = Modifier.fillMaxWidth(),
                isError = showErrors && breed.isBlank(),
                supportingText = {
                    if (showErrors && breed.isBlank())
                        Text("Breed is required", color = MaterialTheme.colorScheme.error)
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Gender selector
            Text(
                text = "Gender",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Female", "Male").forEach { option ->
                    FilterChip(
                        selected = gender == option,
                        onClick = { gender = option },
                        label = {
                            Text(if (option == "Female") "♀ Female" else "♂ Male")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date of Birth
            OutlinedTextField(
                value = dateFormatter.format(Date(dateOfBirth)),
                onValueChange = {},
                label = { Text("Date of Birth") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                trailingIcon = { Text("📅") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Purchase Price
            OutlinedTextField(
                value = purchasePrice,
                onValueChange = { purchasePrice = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Purchase Price (₹)") },
                placeholder = { Text("e.g. 45000") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Save button
            Button(
                onClick = {
                    if (name.isBlank() || earTagId.isBlank() || breed.isBlank()) {
                        showErrors = true
                    } else {
                        viewModel.insertCattle(
                            Cattle(
                                name = name.trim(),
                                earTagId = earTagId.trim(),
                                breed = breed.trim(),
                                gender = gender,
                                dateOfBirth = dateOfBirth,
                                purchasePrice = purchasePrice.toFloatOrNull() ?: 0f,
                                photoPath = savedPhotoPath
                            )
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "💾 Save Cattle",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}