package com.antharjala.watch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antharjala.watch.ui.theme.CyanGlitch
import com.antharjala.watch.ui.theme.MagentaGlitch
import com.antharjala.watch.ui.theme.BlackBg
import com.antharjala.watch.ui.theme.MatrixGreen
import com.antharjala.watch.ui.theme.AlertRed
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import android.util.Log
import java.util.Locale
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.TileProvider
import com.google.maps.android.heatmaps.WeightedLatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.TileOverlay
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.antharjala.watch.data.BorewellData
import androidx.compose.foundation.clickable
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "ANTHAR_JALA_WATCH v1.0", 
                        color = CyanGlitch,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackBg)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = BlackBg) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Log") },
                    label = { Text("LOG", color = if(selectedTab == 0) MagentaGlitch else Color.Gray) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Place, contentDescription = "Map") },
                    label = { Text("MAP", color = if(selectedTab == 1) MagentaGlitch else Color.Gray) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Alerts") },
                    label = { Text("ALERTS", color = if(selectedTab == 2) MagentaGlitch else Color.Gray) }
                )
            }
        },
        containerColor = BlackBg
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedTab) {
                0 -> BorewellLogScreen()
                1 -> WaterMapScreen()
                2 -> AlertsScreen()
            }
        }
    }
}

@Composable
fun BorewellLogScreen() {
    val context = LocalContext.current
    val db = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    
    var depth by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var yield by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlitchHeader("INPUT_DATA_STREAM")
        
        OutlinedTextField(
            value = depth,
            onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) depth = it },
            label = { Text("DEPTH_FT", color = CyanGlitch) },
            modifier = Modifier.fillMaxWidth().border(1.dp, CyanGlitch),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )
        
        OutlinedTextField(
            value = year,
            onValueChange = { if (it.all { char -> char.isDigit() }) year = it },
            label = { Text("YEAR_OF_DIGGING", color = CyanGlitch) },
            modifier = Modifier.fillMaxWidth().border(1.dp, CyanGlitch),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )

        OutlinedTextField(
            value = yield,
            onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) yield = it },
            label = { Text("YIELD_INCHES", color = CyanGlitch) },
            modifier = Modifier.fillMaxWidth().border(1.dp, CyanGlitch),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )
        
        Button(
            onClick = {
                if (depth.isNotEmpty() && year.isNotEmpty()) {
                    isSubmitting = true
                    // Mocking coordinates for the demo (normally would use GPS)
                    val mockLat = 12.9716 + (Math.random() - 0.5) * 0.1
                    val mockLng = 77.5946 + (Math.random() - 0.5) * 0.1
                    
                    val entry = BorewellData(
                        latitude = mockLat,
                        longitude = mockLng,
                        depth = depth.toDoubleOrNull() ?: 0.0,
                        yield = yield.toDoubleOrNull() ?: 0.0,
                        timestamp = System.currentTimeMillis()
                    )
                    
                    db?.collection("borewells")
                        ?.add(entry)
                        ?.addOnSuccessListener {
                            Toast.makeText(context, "DATA_TRANSMITTED_SUCCESSFULLY", Toast.LENGTH_SHORT).show()
                            depth = ""; year = ""; yield = ""
                            isSubmitting = false
                        }
                        ?.addOnFailureListener { e ->
                            Toast.makeText(context, "FAILED: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            isSubmitting = false
                        } ?: run {
                            Toast.makeText(context, "FIREBASE_NOT_CONFIGURED", Toast.LENGTH_SHORT).show()
                            isSubmitting = false
                        }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting,
            colors = ButtonDefaults.buttonColors(containerColor = MagentaGlitch)
        ) {
            if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
            else Text("TRANSMIT_DATA", color = Color.White)
        }
    }
}

enum class HeatmapLayer {
    DEPTH, YIELD
}

@Composable
fun WaterMapScreen() {
    val db = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    var borewellList by remember { mutableStateOf<List<BorewellData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var activeLayer by remember { mutableStateOf(HeatmapLayer.DEPTH) }
    
    val bangalore = LatLng(12.9716, 77.5946)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bangalore, 11f)
    }

    LaunchedEffect(Unit) {
        db?.collection("borewells")
            ?.get()
            ?.addOnSuccessListener { result ->
                val data = result.toObjects(BorewellData::class.java)
                borewellList = data
                isLoading = false
            }
            ?.addOnFailureListener { e ->
                Log.e("WaterMapScreen", "Error fetching data", e)
                isLoading = false
            } ?: run {
                isLoading = false
            }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        GlitchHeader("COMMUNITY_HEATMAP_v2")
        
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(2.dp, MagentaGlitch)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = CyanGlitch)
            } else {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = false),
                    uiSettings = MapUiSettings(zoomControlsEnabled = true)
                ) {
                    if (borewellList.isNotEmpty()) {
                        val weightedPoints = borewellList.map { data ->
                            val weight = if (activeLayer == HeatmapLayer.DEPTH) {
                                // Deeper wells = higher stress (0.0 to 1.0)
                                (data.depth / 1000.0).coerceIn(0.1, 1.0)
                            } else {
                                // Lower yield = higher stress
                                (1.0 - (data.yield / 5.0)).coerceIn(0.1, 1.0)
                            }
                            WeightedLatLng(data.toLatLng(), weight)
                        }

                        val heatmapProvider: TileProvider = HeatmapTileProvider.Builder()
                            .weightedData(weightedPoints)
                            .radius(50)
                            .build()
                        
                        TileOverlay(tileProvider = heatmapProvider)
                    }
                }
            }
            
            // Interactive Legend Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(BlackBg.copy(alpha = 0.8f))
                    .border(1.dp, CyanGlitch)
                    .padding(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text("TOGGLE_LAYER", color = CyanGlitch, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                LayerToggle(
                    label = "DEPTH_STRESS",
                    isSelected = activeLayer == HeatmapLayer.DEPTH,
                    onClick = { activeLayer = HeatmapLayer.DEPTH }
                )
                LayerToggle(
                    label = "YIELD_STRESS",
                    isSelected = activeLayer == HeatmapLayer.YIELD,
                    onClick = { activeLayer = HeatmapLayer.YIELD }
                )
            }
        }
    }
}

@Composable
fun LayerToggle(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .border(1.dp, if (isSelected) MagentaGlitch else Color.DarkGray)
            .background(if (isSelected) MagentaGlitch.copy(alpha = 0.2f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(if (isSelected) MagentaGlitch else Color.Gray)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.Gray,
            fontSize = 12.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

@Composable
fun AlertsScreen() {
    val context = LocalContext.current
    val db = try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var liveAlerts by remember { mutableStateOf<List<String>>(emptyList()) }
    var lastAlertTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val staticAlerts = listOf(
        "WARNING: Anomalous consumption detected in Block_7",
        "INFO: Community Recharge started in Village_Center",
        "SYNC: 42 new community data points received"
    )

    // Real-time listener
    LaunchedEffect(Unit) {
        db?.collection("borewells")
            ?.orderBy("timestamp", Query.Direction.DESCENDING)
            ?.limit(10)
            ?.addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("AlertsScreen", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val newAlerts = mutableListOf<String>()
                    snapshots.documents.forEach { doc ->
                        val data = doc.toObject(BorewellData::class.java)
                        if (data != null && data.depth > 400) { // Threshold for "Critical"
                            val alertMsg = "CRITICAL_DEPTH: ${data.depth}ft detected @ [${"%.4f".format(Locale.US, data.latitude)}, ${"%.4f".format(Locale.US, data.longitude)}]"
                            newAlerts.add(alertMsg)
                            
                            // Trigger snackbar for the most recent critical event only
                            if (data.timestamp > lastAlertTimestamp) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "LIVE_ALERT: critical_depth_detected",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                lastAlertTimestamp = data.timestamp
                            }
                        }
                    }
                    liveAlerts = newAlerts
                }
            }
    }

    val guides = listOf(
        GuideItem(
            "1. DIG_RECHARGE_PIT",
            "Dig a pit of 6ft x 6ft x 6ft near the borewell. Ensure the walls are stable."
        ),
        GuideItem(
            "2. FILTER_LAYERING",
            "Fill the bottom 2ft with large boulders, middle 2ft with pebbles, and top 2ft with coarse sand."
        ),
        GuideItem(
            "3. ROOFTOP_CONNECT",
            "Divert rooftop rainwater pipes into the pit through a mesh filter to prevent debris."
        ),
        GuideItem(
            "4. CASSING_PERFORATION",
            "Use a perforated casing pipe wrapped in nylon mesh to allow water to seep into the aquifer."
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            item { GlitchHeader("LIVE_CRITICAL_NOTIFICATIONS") }
            
            if (liveAlerts.isEmpty()) {
                item {
                    Text(
                        "SCANNING_FOR_ANOMALIES...",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(liveAlerts.size) { index ->
                    AlertItem(liveAlerts[index], isCritical = true)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { GlitchHeader("ARCHIVED_NOTIFICATIONS") }
            items(staticAlerts.size) { index ->
                AlertItem(staticAlerts[index], isCritical = false)
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
                GlitchHeader("DIY_RECHARGE_PROTOCOL")
                Text(
                    "TAP_FOR_INSTRUCTIONS",
                    color = MatrixGreen.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(guides.size) { index ->
                val guide = guides[index]
                GuideCard(
                    title = guide.title,
                    onClick = {
                        Toast.makeText(context, "PROCEDURE: ${guide.description}", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }

        // Glitchy Snackbar Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        ) { snackbarData ->
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    snackbarData.visuals.message,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp),
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
    }
}

data class GuideItem(val title: String, val description: String)

@Composable
fun GuideCard(title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        border = BorderStroke(1.dp, MatrixGreen),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(MatrixGreen)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = MatrixGreen,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GlitchHeader(text: String) {
    Text(
        text = text,
        color = MagentaGlitch,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun AlertItem(msg: String, isCritical: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        border = BorderStroke(1.dp, if (isCritical) AlertRed else CyanGlitch),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Text(
            msg, 
            color = if (isCritical) AlertRed else Color.White, 
            modifier = Modifier.padding(16.dp),
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 12.sp
        )
    }
}
