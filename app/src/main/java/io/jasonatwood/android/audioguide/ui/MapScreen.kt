package io.jasonatwood.android.audioguide.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Museum
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import io.jasonatwood.android.audioguide.data.AppDatabase
import io.jasonatwood.android.audioguide.data.Museum
import io.jasonatwood.android.audioguide.data.Site
import kotlinx.coroutines.launch

// Geographic center of the Teotihuacan complex.
private val TEOTIHUACAN_CENTER = LatLng(19.6900, -98.8450)
private const val INITIAL_ZOOM = 14f

/**
 * Full-screen satellite map of Teotihuacan with clickable pins for each featured site
 * and museum.
 *
 * Site pins (red) show a card with name, description, and audio playback.
 * Museum pins (blue) show a name-only card — no description or audio.
 * Tapping the map dismisses the active card.
 *
 * @param database The SQLDelight database from which sites and museums are loaded.
 */
@Composable
fun MapScreen(database: AppDatabase) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Load sites and museums from the database once.
    val sites = remember { database.siteQueries.getAllSites().executeAsList() }
    val museums = remember { database.museumQueries.getAllMuseums().executeAsList() }

    // The currently selected site; null means no card is shown.
    var selectedSite by remember { mutableStateOf<Site?>(null) }
    // The currently selected museum; null means no card is shown.
    var selectedMuseum by remember { mutableStateOf<Museum?>(null) }

    // Location permission — controls the "My Location" layer and the crosshairs button.
    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> locationPermissionGranted = granted }

    LaunchedEffect(Unit) {
        if (!locationPermissionGranted) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Active MediaPlayer — kept in state so we can stop it when the site changes or on disposal.
    var currentPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Release the player when the composable leaves the composition.
    DisposableEffect(Unit) {
        onDispose {
            currentPlayer?.release()
            currentPlayer = null
        }
    }

    // Stop playback whenever the selected site changes.
    LaunchedEffect(selectedSite) {
        currentPlayer?.stop()
        currentPlayer?.release()
        currentPlayer = null
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(TEOTIHUACAN_CENTER, INITIAL_ZOOM)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            // Push SDK-managed UI controls (compass, zoom buttons) down by the status bar height
            // so they are not obscured when the app runs edge-to-edge.
            contentPadding = WindowInsets.statusBars.asPaddingValues(),
            properties = MapProperties(
                mapType = MapType.SATELLITE,
                isMyLocationEnabled = locationPermissionGranted,
            ),
            uiSettings = MapUiSettings(
                // Disable the SDK's built-in button — we render our own below the zoom controls.
                myLocationButtonEnabled = false,
                zoomControlsEnabled = true,
                compassEnabled = true,
            ),
            onMapClick = {
                selectedSite = null
                selectedMuseum = null
            },
        ) {
            // Site markers — default red pins.
            sites.forEach { site ->
                Marker(
                    state = rememberMarkerState(position = LatLng(site.latitude, site.longitude)),
                    title = site.name,
                    onClick = {
                        selectedSite = site
                        selectedMuseum = null
                        true // consume click so the camera doesn't re-centre
                    },
                )
            }

            // Museum markers — blue circle with a museum icon.
            museums.forEach { museum ->
                MarkerComposable(
                    state = rememberMarkerState(position = LatLng(museum.latitude, museum.longitude)),
                    title = museum.name,
                    onClick = {
                        selectedMuseum = museum
                        selectedSite = null
                        true
                    },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF1565C0), CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Museum,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Crosshairs / My Location button — sits just above the +/- zoom controls (bottom-right).
        if (locationPermissionGranted) {
            SmallFloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        val location = context.lastKnownLocation()
                        if (location != null) {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(location, 17f)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 150.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Go to my location",
                )
            }
        }

        // Site info card — full card with description and audio playback.
        selectedSite?.let { site ->
            SiteInfoCard(
                site = site,
                onPlay = {
                    currentPlayer?.stop()
                    currentPlayer?.release()
                    currentPlayer = null

                    val player = context.createPlayerForSite(site)
                    if (player != null) {
                        player.setOnCompletionListener { it.release(); currentPlayer = null }
                        player.start()
                        currentPlayer = player
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            )
        }

        // Museum name card — name only, no description or audio.
        selectedMuseum?.let { museum ->
            MuseumNameCard(
                museum = museum,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            )
        }
    }
}

/**
 * Creates a [MediaPlayer] for a site's audio file, or returns null if the file hasn't been
 * added to res/raw/ yet. The caller is responsible for releasing the player when done.
 */
private fun Context.createPlayerForSite(site: Site): MediaPlayer? {
    val filename = site.audio_filename ?: return null
    val resId = resources.getIdentifier(filename, "raw", packageName)
    if (resId == 0) return null // file not yet added to the project
    return MediaPlayer.create(this, resId)
}

/**
 * Returns the device's last known location as a [LatLng], or null if unavailable.
 * Tries GPS first, then falls back to the network provider.
 */
@Suppress("MissingPermission") // permission is checked by the caller before this is invoked
private fun Context.lastKnownLocation(): LatLng? {
    val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val location = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    return location?.let { LatLng(it.latitude, it.longitude) }
}

/**
 * Bottom card showing a site's name, play button, and scrollable description.
 *
 * Capped at 30% of screen height — the description scrolls if it overflows.
 * The play button sits under the title so the description spans the full width.
 * The play button is enabled only when the site's audio file exists in res/raw/.
 */
@Composable
private fun SiteInfoCard(
    site: Site,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    // Check once whether the audio resource actually exists.
    val hasAudio = remember(site.id) {
        context.createPlayerForSite(site)?.also { it.release() } != null
    }

    Card(
        modifier = modifier.heightIn(max = screenHeight * 0.3f),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

            // Site name
            Text(
                text = site.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Play button directly under the title, left-aligned.
            IconButton(
                onClick = onPlay,
                enabled = hasAudio,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = if (hasAudio) "Play audio" else "Audio not yet available",
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Description scrolls vertically if it exceeds the remaining card height.
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = site.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Minimal bottom card for a museum — shows only the museum name.
 */
@Composable
private fun MuseumNameCard(
    museum: Museum,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Text(
            text = museum.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}
