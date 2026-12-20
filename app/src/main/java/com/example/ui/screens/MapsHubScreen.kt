package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ai.MapsPlaceResult
import com.example.data.ai.MapsUiState
import com.example.data.model.VehicleType
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalAiStrings
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.GigDashboardData
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale

private val PresetCities = listOf(
    "Bengaluru" to (12.9716 to 77.5946),
    "Mumbai" to (19.0760 to 72.8777),
    "Delhi NCR" to (28.6139 to 77.2090),
    "Hyderabad" to (17.3850 to 78.4867),
    "Pune" to (18.5204 to 73.8567),
    "Chennai" to (13.0827 to 80.2707)
)

@Composable
fun MapsHubScreen(
    mapsState: MapsUiState,
    coordinates: Pair<Double, Double>?,
    dashboardData: GigDashboardData,
    languageCode: String,
    onCoordinatesUpdated: (Double, Double) -> Unit,
    onSearchPlaces: (query: String, cityHint: String, languageCode: String) -> Unit
) {
    val context = LocalContext.current
    val aiStrings = LocalAiStrings.current
    val extra = LocalGigExtraColors.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeCity by rememberSaveable(dashboardData.profile.city) {
        mutableStateOf(dashboardData.profile.city.ifBlank { "Bengaluru" })
    }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }

    val fusedClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceLocation(
                context = context,
                fusedClient = fusedClient,
                onSuccess = { lat, lng ->
                    onCoordinatesUpdated(lat, lng)
                    gpsStatusMessage = String.format(Locale.US, "%.4f, %.4f", lat, lng)
                },
                onFailure = { msg ->
                    gpsStatusMessage = msg
                }
            )
        } else {
            gpsStatusMessage = activeCity
        }
    }

    val fuelCategoryQuery = if (dashboardData.vehicleType == VehicleType.EV) {
        "EV charging stations and battery swap hubs"
    } else {
        "Petrol pumps and CNG fuel stations"
    }

    val quickCategories = listOf(
        Triple(aiStrings.mapsChipHotspots, "High demand food delivery and quick commerce Blinkit Zomato Swiggy Zepto order hotspots", Icons.Rounded.Storefront),
        Triple(aiStrings.mapsChipFuelOrEv, fuelCategoryQuery, if (dashboardData.vehicleType == VehicleType.EV) Icons.Rounded.ElectricBolt else Icons.Rounded.LocalGasStation),
        Triple(aiStrings.mapsChipRepair, if (dashboardData.vehicleType == VehicleType.EV) "Electric scooter service and tyre puncture repair shop" else "Two-wheeler bike mechanic and tyre puncture repair shop", Icons.Rounded.Build),
        Triple(aiStrings.mapsChipRestStop, "Affordable tea stalls, drinking water, and rider rest stops", Icons.Rounded.Coffee)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Location & GPS Bar
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = extra.accentCyan.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(extra.accentCyan.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = extra.accentCyan)
                        }
                        Column {
                            Text(
                                text = "${aiStrings.mapsCityLabel}: $activeCity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = coordinates?.let {
                                    "GPS: ${String.format(Locale.US, "%.4f, %.4f", it.first, it.second)}"
                                } ?: gpsStatusMessage ?: aiStrings.mapsHubSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                fetchDeviceLocation(
                                    context = context,
                                    fusedClient = fusedClient,
                                    onSuccess = { lat, lng ->
                                        onCoordinatesUpdated(lat, lng)
                                        gpsStatusMessage = String.format(Locale.US, "%.4f, %.4f", lat, lng)
                                    },
                                    onFailure = { msg -> gpsStatusMessage = msg }
                                )
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("maps_gps_btn")
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(aiStrings.mapsUseGpsLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PresetCities) { (cityName, coords) ->
                        FilterChip(
                            selected = activeCity.equals(cityName, ignoreCase = true),
                            onClick = {
                                activeCity = cityName
                                onCoordinatesUpdated(coords.first, coords.second)
                            },
                            label = { Text(cityName) }
                        )
                    }
                }
            }
        }

        // Search Input + Quick Rider Category Chips
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(aiStrings.mapsSearchPlaceholder) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("maps_search_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val effectiveQuery = searchQuery.ifBlank { fuelCategoryQuery }
                        onSearchPlaces(effectiveQuery, activeCity, languageCode)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("maps_search_btn")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(aiStrings.mapsSearchBtn)
                }

                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickCategories) { (chipLabel, queryPrompt, icon) ->
                        AssistChip(
                            onClick = {
                                searchQuery = chipLabel
                                onSearchPlaces(queryPrompt, activeCity, languageCode)
                            },
                            label = { Text(chipLabel) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }

        // Results Section
        when (mapsState) {
            is MapsUiState.Idle -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = aiStrings.mapsEmptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = aiStrings.mapsEmptySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is MapsUiState.Loading -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = "Google Maps",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            is MapsUiState.Error -> {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentBorder = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = mapsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onSearchPlaces(searchQuery.ifBlank { fuelCategoryQuery }, activeCity, languageCode)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(aiStrings.retryLabel)
                        }
                    }
                }
            }

            is MapsUiState.Success -> {
                if (mapsState.summaryText.isNotBlank()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            // Required Google Maps attribution per Grounding with Google Maps guidelines
                            Text(
                                text = "Google Maps",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = mapsState.summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (mapsState.places.isNotEmpty()) {
                    item {
                        Text(
                            text = "${aiStrings.mapsPlacesFoundLabel} (${mapsState.places.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(mapsState.places, key = { "${it.placeId}_${it.uri}" }) { place ->
                        MapsPlaceCard(
                            place = place,
                            openLabel = aiStrings.mapsOpenInMapsLabel,
                            navigateLabel = aiStrings.mapsNavigateLabel,
                            onOpenPlace = { openUriInMaps(context, place.uri, place.title) },
                            onNavigatePlace = { launchNavigationToPlace(context, place.title) }
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun MapsPlaceCard(
    place: MapsPlaceResult,
    openLabel: String,
    navigateLabel: String,
    onOpenPlace: () -> Unit,
    onNavigatePlace: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = place.title,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                // Unmodified "Google Maps" attribution required for each Maps Grounded source
                Text(
                    text = "Google Maps",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPlace,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(openLabel)
            }
            Button(
                onClick = onNavigatePlace,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(navigateLabel)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchDeviceLocation(
    context: Context,
    fusedClient: com.google.android.gms.location.FusedLocationProviderClient,
    onSuccess: (Double, Double) -> Unit,
    onFailure: (String) -> Unit
) {
    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return

    fusedClient.lastLocation
        .addOnSuccessListener { loc ->
            if (loc != null) {
                onSuccess(loc.latitude, loc.longitude)
            } else {
                val cts = CancellationTokenSource()
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { fresh ->
                        if (fresh != null) {
                            onSuccess(fresh.latitude, fresh.longitude)
                        } else {
                            onFailure("GPS signal unavailable")
                        }
                    }
                    .addOnFailureListener { e ->
                        onFailure(e.localizedMessage ?: "Location error")
                    }
            }
        }
        .addOnFailureListener { e ->
            onFailure(e.localizedMessage ?: "Location error")
        }
}

private fun openUriInMaps(context: Context, uriString: String, fallbackQuery: String) {
    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
        return
    }
    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
    if (browserIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(browserIntent)
        return
    }
    val geoFallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(fallbackQuery)}"))
    if (geoFallback.resolveActivity(context.packageManager) != null) {
        context.startActivity(geoFallback)
    }
}

private fun launchNavigationToPlace(context: Context, title: String) {
    val encoded = Uri.encode(title)
    val navIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded&mode=d")).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (navIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(navIntent)
        return
    }
    val webUrl = "https://www.google.com/maps/dir/?api=1&destination=$encoded"
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl))
    if (webIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(webIntent)
    }
}
