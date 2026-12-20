package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DefaultPlatforms
import com.example.data.model.UserProfile
import com.example.data.model.VehicleType
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidGradientBackground
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SupportedLanguages
import com.example.util.formatInrExact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserProfile,
    onLanguagePreview: (String) -> Unit,
    onComplete: (
        languageCode: String,
        displayName: String,
        mobileNumber: String,
        city: String,
        photoUri: String?,
        platforms: List<String>,
        vehicleType: VehicleType,
        vehicleName: String,
        odometerKm: Double,
        petrolPricePerLitre: Double?,
        petrolLitres: Double?,
        totalPetrolCost: Double?,
        evChargingCost: Double?,
        referredByCode: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var step by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf(initialProfile.languageCode.ifBlank { "en" }) }
    var name by remember { mutableStateOf(initialProfile.displayName) }
    var mobile by remember { mutableStateOf(initialProfile.mobileNumber) }
    var city by remember { mutableStateOf(initialProfile.city) }
    var photoUri by remember { mutableStateOf(initialProfile.photoUri) }
    var referredBy by remember { mutableStateOf(initialProfile.referredByCode ?: "") }

    var selectedPlatforms by remember {
        mutableStateOf(
            initialProfile.activePlatforms.ifEmpty { DefaultPlatforms.ALL }.toSet()
        )
    }
    var customPlatformInput by remember { mutableStateOf("") }
    var showCustomPlatformField by remember { mutableStateOf(false) }

    var vehicleType by remember {
        mutableStateOf(
            if (initialProfile.vehicleEnum() == VehicleType.NONE) VehicleType.PETROL else initialProfile.vehicleEnum()
        )
    }
    var vehicleName by remember { mutableStateOf(initialProfile.vehicleName) }
    var odometerText by remember {
        mutableStateOf(if (initialProfile.odometerKm > 0.0) initialProfile.odometerKm.toString() else "")
    }
    var petrolPriceText by remember { mutableStateOf("") }
    var petrolLitresText by remember { mutableStateOf("") }
    var totalPetrolCostText by remember { mutableStateOf("") }
    var evChargingText by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    runCatching {
                        val dest = File(context.filesDir, "profile_avatar.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { out -> input.copyTo(out) }
                        }
                        Uri.fromFile(dest).toString()
                    }.getOrNull()
                }
                if (savedPath != null) photoUri = savedPath
            }
        }
    }

    val stepTitle = when (step) {
        0 -> strings.stepLanguage
        1 -> strings.stepPersonal
        2 -> strings.stepPlatforms
        else -> strings.stepVehicle
    }

    LiquidGradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.onboardingTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stepTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${step + 1} / 4",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                        when (currentStep) {
                            0 -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(SupportedLanguages.ALL, key = { it.code }) { lang ->
                                        val isSel = lang.code == selectedLang
                                        Surface(
                                            onClick = {
                                                selectedLang = lang.code
                                                onLanguagePreview(lang.code)
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                            border = BorderStroke(
                                                if (isSel) 2.dp else 1.dp,
                                                if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .testTag("lang_${lang.code}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = lang.nativeName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = lang.englishName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (isSel) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                                    .clickable {
                                                        photoPicker.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    }
                                            ) {
                                                if (!photoUri.isNullOrBlank()) {
                                                    AsyncImage(
                                                        model = photoUri,
                                                        contentDescription = strings.profilePhotoOptional,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        Icons.Rounded.Person,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(34.dp)
                                                    )
                                                }
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(strings.profilePhotoOptional, style = MaterialTheme.typography.titleMedium)
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            photoPicker.launch(
                                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                            )
                                                        },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(strings.choosePhoto)
                                                    }
                                                    if (!photoUri.isNullOrBlank()) {
                                                        TextButton(onClick = { photoUri = null }) {
                                                            Text(strings.removePhoto)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it.take(80) },
                                        label = { Text(strings.nameLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_name_input")
                                    )
                                    OutlinedTextField(
                                        value = mobile,
                                        onValueChange = { mobile = it.take(20) },
                                        label = { Text(strings.mobileLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_mobile_input")
                                    )
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it.take(60) },
                                        label = { Text(strings.cityLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("onboard_city_input")
                                    )
                                    OutlinedTextField(
                                        value = referredBy,
                                        onValueChange = { referredBy = it.take(32) },
                                        label = { Text(strings.applyReferralCode) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            2 -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = strings.selectPlatformsPrompt,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        val allChoices = remember(selectedPlatforms) {
                                            (DefaultPlatforms.ALL + selectedPlatforms).distinct()
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            allChoices.forEach { p ->
                                                val sel = p in selectedPlatforms
                                                FilterChip(
                                                    selected = sel,
                                                    onClick = {
                                                        if (p == "Other") showCustomPlatformField = true
                                                        selectedPlatforms = if (sel && selectedPlatforms.size > 1) {
                                                            selectedPlatforms - p
                                                        } else {
                                                            selectedPlatforms + p
                                                        }
                                                    },
                                                    label = { Text(p) }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        TextButton(onClick = { showCustomPlatformField = !showCustomPlatformField }) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.addOtherPlatform)
                                        }
                                        AnimatedVisibility(visible = showCustomPlatformField) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = customPlatformInput,
                                                    onValueChange = { customPlatformInput = it.take(40) },
                                                    label = { Text(strings.addOtherPlatform) },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Button(
                                                    onClick = {
                                                        val trimmed = customPlatformInput.trim()
                                                        if (trimmed.isNotEmpty()) {
                                                            selectedPlatforms = selectedPlatforms + trimmed
                                                            customPlatformInput = ""
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Add, contentDescription = strings.addOtherPlatform)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                val priceVal = petrolPriceText.toDoubleOrNull()
                                val litresVal = petrolLitresText.toDoubleOrNull()
                                val autoPetrolTotal = if (priceVal != null && litresVal != null) priceVal * litresVal else null
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = strings.whichVehiclePrompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            Triple(VehicleType.EV, strings.vehicleEv, Icons.Rounded.ElectricBolt),
                                            Triple(VehicleType.PETROL, strings.vehiclePetrol, Icons.Rounded.LocalGasStation),
                                            Triple(VehicleType.OTHER, strings.vehicleOther, Icons.Rounded.DirectionsBike)
                                        ).forEach { (vt, label, icon) ->
                                            val isSel = vehicleType == vt
                                            Surface(
                                                onClick = { vehicleType = vt },
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                                border = BorderStroke(
                                                    if (isSel) 2.dp else 1.dp,
                                                    if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("onboard_vehicle_${vt.name}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = null,
                                                        tint = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (isSel) {
                                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (vehicleType == VehicleType.OTHER || vehicleType == VehicleType.EV || vehicleType == VehicleType.PETROL) {
                                        OutlinedTextField(
                                            value = vehicleName,
                                            onValueChange = { vehicleName = it.take(60) },
                                            label = { Text(strings.vehicleModelLabel) },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    // Conditional Petrol vs EV vs Other fields
                                    AnimatedVisibility(visible = vehicleType == VehicleType.PETROL) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                OutlinedTextField(
                                                    value = petrolPriceText,
                                                    onValueChange = { petrolPriceText = it },
                                                    label = { Text(strings.petrolPriceLabel) },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedTextField(
                                                    value = petrolLitresText,
                                                    onValueChange = { petrolLitresText = it },
                                                    label = { Text(strings.petrolLitresLabel) },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            OutlinedTextField(
                                                value = totalPetrolCostText.ifBlank {
                                                    autoPetrolTotal?.let { String.format(java.util.Locale.US, "%.2f", it) } ?: ""
                                                },
                                                onValueChange = { totalPetrolCostText = it },
                                                label = { Text(strings.totalPetrolCostLabel) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            if (autoPetrolTotal != null && autoPetrolTotal > 0.0) {
                                                Text(
                                                    text = "${strings.totalPetrolCostLabel}: ${formatInrExact(autoPetrolTotal)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(visible = vehicleType == VehicleType.EV) {
                                        OutlinedTextField(
                                            value = evChargingText,
                                            onValueChange = { evChargingText = it },
                                            label = { Text(strings.evChargingOptionalLabel) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    OutlinedTextField(
                                        value = odometerText,
                                        onValueChange = { odometerText = it },
                                        label = { Text(strings.odometerLabel) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.backLabel)
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 3) {
                                step++
                            } else {
                                onComplete(
                                    selectedLang,
                                    name.trim().ifBlank { "Delivery Partner" },
                                    mobile.trim(),
                                    city.trim(),
                                    photoUri,
                                    selectedPlatforms.toList(),
                                    vehicleType,
                                    vehicleName.trim(),
                                    odometerText.toDoubleOrNull() ?: 0.0,
                                    if (vehicleType == VehicleType.PETROL) petrolPriceText.toDoubleOrNull() else null,
                                    if (vehicleType == VehicleType.PETROL) petrolLitresText.toDoubleOrNull() else null,
                                    if (vehicleType == VehicleType.PETROL) {
                                        totalPetrolCostText.toDoubleOrNull()
                                            ?: ((petrolPriceText.toDoubleOrNull() ?: 0.0) * (petrolLitresText.toDoubleOrNull() ?: 0.0))
                                                .takeIf { it > 0.0 }
                                    } else null,
                                    if (vehicleType == VehicleType.EV) evChargingText.toDoubleOrNull() else null,
                                    referredBy.trim().takeIf { it.isNotBlank() }
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag(if (step < 3) "onboard_next_btn" else "onboard_finish_btn")
                    ) {
                        Text(if (step < 3) strings.nextLabel else strings.finishSetup)
                        if (step < 3) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
