package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ForecastData
import com.example.data.HourlyForecast
import com.example.data.SurfSpot
import com.example.ui.ForecastState
import com.example.ui.SectionTab
import com.example.ui.SurfViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SurfViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: SurfViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedSpot by viewModel.selectedSpot.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = activeTab == SectionTab.FORECAST,
                    onClick = { viewModel.selectTab(SectionTab.FORECAST) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home Logo") },
                    label = { Text("Forecast", modifier = Modifier.testTag("nav_forecast_label")) },
                    modifier = Modifier.testTag("tab_forecast"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    selected = activeTab == SectionTab.SEARCH,
                    onClick = { viewModel.selectTab(SectionTab.SEARCH) },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                    label = { Text("Search", modifier = Modifier.testTag("nav_search_label")) },
                    modifier = Modifier.testTag("tab_search")
                )
                NavigationBarItem(
                    selected = activeTab == SectionTab.SOURCES,
                    onClick = { viewModel.selectTab(SectionTab.SOURCES) },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Sources Info") },
                    label = { Text("Sources", modifier = Modifier.testTag("nav_sources_label")) },
                    modifier = Modifier.testTag("tab_sources")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                SectionTab.FORECAST -> {
                    if (selectedSpot != null) {
                        DetailScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.deselectSpot() }
                        )
                    } else {
                        ForecastDashboardScreen(viewModel = viewModel)
                    }
                }
                SectionTab.SEARCH -> {
                    if (selectedSpot != null) {
                        DetailScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.deselectSpot() }
                        )
                    } else {
                        SearchScreen(viewModel = viewModel)
                    }
                }
                SectionTab.SOURCES -> {
                    SourcesScreen()
                }
            }
        }
    }
}

@Composable
fun ForecastDashboardScreen(viewModel: SurfViewModel) {
    val allSpots by viewModel.allSpots.collectAsStateWithLifecycle()
    val recentSpots by viewModel.recentSpots.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    var searchInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // App Header Group
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { Toast.makeText(context, "Settings", Toast.LENGTH_SHORT).show() }) {
                Icon(Icons.Default.Menu, contentDescription = "Side Menu", tint = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = "Coastal Pulse",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "User profile", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        // Search Block
        Text(
            text = "Find Your Wave",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedTextField(
            value = searchInput,
            onValueChange = { searchInput = it },
            placeholder = { Text("Search beach, break or city...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search bar icon") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchInput.isNotBlank()) {
                    viewModel.searchLocation(searchInput)
                }
            }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_beach_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Button(
            onClick = {
                // Simulate using active GPS location
                Toast.makeText(context, "Current location detected: Malibu, CA", Toast.LENGTH_LONG).show()
                viewModel.searchLocation("Malibu Point")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("current_location_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = "GPS Location Indicator", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Use Current Location")
        }

        // Forecast Calendar Tab Selector
        Text(
            text = "Forecast Window",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        val days = listOf("MON 12", "TUE 13", "WED 14", "THU 15", "FRI 16")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days) { day ->
                val isSelected = selectedDate == day
                Card(
                    modifier = Modifier
                        .width(76.dp)
                        .clickable { viewModel.changeDate(day) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = day.split(" ")[0],
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = day.split(" ")[1],
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Nearest spots from database
        Text(
            text = "Nearest Breaks",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            allSpots.filter { !it.isRecent }.forEach { spot ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectSpot(spot) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = spot.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = "loc", modifier = Modifier.size(14.dp), Color.Gray)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(text = "${spot.distanceKm} km", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "≈ ${spot.waveHeight}", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ConditionBadge(condition = spot.condition)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = "arrow", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Recent spots
        Text(
            text = "Recent Breaks",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(recentSpots) { spot ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .height(140.dp)
                        .clickable { viewModel.selectSpot(spot) },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Placeholders for spot images
                        val fallbackImage = if (spot.id.contains("malibu")) "https://images.unsplash.com/photo-1502680390469-be75c86b636f?auto=format&fit=crop&w=400"
                                            else "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=400"
                        
                        // Render visually stunning placeholder backdrop for high-contrast cover
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF2C5E8A), Color(0xFF0F2537))
                                    )
                                )
                        ) {
                            Text(
                                text = "Coastal Pulse Surf Spot",
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.White.copy(alpha = 0.15f),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Ocean Overlay gradient
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = spot.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "≈ ${spot.waveHeight}",
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (spot.condition.lowercase() == "epic") MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.secondary,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = spot.condition, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Explore regions matching mockup
        Text(
            text = "Explore Regions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Orange County", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                             Text("Orange County", fontWeight = FontWeight.Bold)
                             Text("12 Active Breaks", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    IconButton(onClick = { viewModel.searchLocation("Huntington Beach") }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Go to OC")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Santa Cruz", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                             Text("Santa Cruz", fontWeight = FontWeight.Bold)
                             Text("8 Active Breaks", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    IconButton(onClick = { viewModel.searchLocation("Santa Cruz") }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Go to SC")
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(viewModel: SurfViewModel) {
    var query by remember { mutableStateOf("") }
    val allSpots by viewModel.allSpots.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Search Location", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search any beach in the world...") },
            modifier = Modifier.fillMaxWidth().testTag("search_beach_direct_field"),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "search") },
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (query.isNotBlank()) {
                    viewModel.searchLocation(query)
                }
            })
        )

        Button(
            onClick = {
                if (query.isNotBlank()) {
                    viewModel.searchLocation(query)
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("search_action_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Search")
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Popular Suggestions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(allSpots.size) { index ->
                val spot = allSpots[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectSpot(spot) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(spot.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(spot.locationName, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
                        Spacer(modifier = Modifier.height(8.dp))
                        ConditionBadge(condition = spot.condition)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(viewModel: SurfViewModel, onBack: () -> Unit) {
    val forecastState by viewModel.forecastState.collectAsStateWithLifecycle()
    val selectedSpot by viewModel.selectedSpot.collectAsStateWithLifecycle()
    val context = LocalContext.current

    when (forecastState) {
        ForecastState.Idle -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        ForecastState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Connecting to marine buoys and NOAA satellites via AI...", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        is ForecastState.Success -> {
            val data = (forecastState as ForecastState.Success).data
            DetailContentScreen(data = data, spot = selectedSpot, onBack = onBack, onShare = {
                val sendIntent: Intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, "Hey surfers! Here's the forecast for ${data.locationName}: Swell is ${data.waveHeight} (${data.period}), wind is ${data.wind} ${data.windDirectionText}. Sea temperature: ${data.waterTemp}. Suggested suit: ${data.wetsuitThickness}!")
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Coastal Pulse Surf Sharing").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(shareIntent)
            }, onToggleFav = {
                selectedSpot?.let { viewModel.toggleFavorite(it) }
            })
        }
        is ForecastState.Error -> {
            val errorMsg = (forecastState as ForecastState.Error).message
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = "error", modifier = Modifier.size(48.dp), tint = Color.Red)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Error: $errorMsg", color = Color.Red, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(onClick = onBack, shape = RoundedCornerShape(8.dp)) {
                        Text("Back to Dashboard")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailContentScreen(
    data: ForecastData,
    spot: SurfSpot?,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onToggleFav: () -> Unit
) {
    val isFavorite = spot?.isFavorite == true

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("close_detail_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Coastal Pulse",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge
                )
                Row {
                    IconButton(onClick = onToggleFav) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favourite break",
                            tint = if (isFavorite) Color.Red else Color.Gray
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Share conditions")
                    }
                }
            }

            // Hero Spot Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Marine cover simulation
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF003061), Color(0xFF005B96))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF20B2AA),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = data.conditions,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = data.date, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        }

                        Column {
                            Text(
                                text = data.locationName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("SWELL", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(data.waveHeight, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Column {
                                    Text("PERIOD", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(data.period, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Column {
                                    Text("WIND SPEED", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(data.wind, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Key Quick Metrics (Wind & Water)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, contentDescription = "Wind info", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wind", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = data.wind, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "${data.windDirectionText} • ${data.windDirectionDeg}", fontSize = 12.sp, color = Color.Gray)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Water info", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Water", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = data.waterTemp, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                        
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .background(Color(0xFFFFE0B2), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = data.wetsuitThickness, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        }
                    }
                }
            }

            // Custom Drawn Tide Interactive Graph
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tide Schedule / Chart", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text("Incoming", fontSize = 12.sp, color = Color(0xFF20B2AA), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated interactive Canvas Tide curve drawing
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        val width = size.width
                        val height = size.height

                        val curvePath = Path().apply {
                            moveTo(0f, height * 0.5f)
                            cubicTo(
                                width * 0.25f, height * 0.1f,
                                width * 0.5f, height * 0.9f,
                                width * 0.75f, height * 0.5f
                            )
                            lineTo(width, height * 0.8f)
                        }

                        drawPath(
                            path = curvePath,
                            color = Color(0xFF005B96),
                            style = Stroke(width = 6f)
                        )

                        // Marker dots
                        drawCircle(
                            color = Color(0xFF20B2AA),
                            radius = 12f,
                            center = Offset(width * 0.38f, height * 0.38f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = data.lowTideHeight, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text = "LOW TIDE: ${data.lowTideTime}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = data.highTideHeight, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text = "HIGH TIDE: ${data.highTideTime}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Daylight hours and Solars info
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daylight & Solar Data", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFFFF9E6), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Daylight Icon", tint = Color(0xFFFFB300), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Daylight Hours", fontSize = 12.sp, color = Color.Gray)
                            Text(text = data.daylightHours, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("SUNRISE", fontSize = 10.sp, color = Color.Gray)
                            Text(data.sunrise, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("SUNSET", fontSize = 10.sp, color = Color.Gray)
                            Text(data.sunset, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }

            // Lunar calculations and Moon Phase (Fase da lua, moonset e percentual de iluminação)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lunar Astronomy", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MOON PHASE", fontSize = 10.sp, color = Color.Gray)
                            Text(data.moonPhase, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column {
                            Text("MOONSET", fontSize = 10.sp, color = Color.Gray)
                            Text(data.moonset, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ILLUMINATION", fontSize = 10.sp, color = Color.Gray)
                            Text(data.moonIllumination, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Atmospheric Data Panel (UV, Humidity, Visibility, Pressure)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Atmospheric Data", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("UV Index", color = Color.Gray)
                        Text("${data.uvIndex} (${data.uvIndexCategory})", fontWeight = FontWeight.Bold)
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Humidity", color = Color.Gray)
                        Text(data.humidity, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Visibility", color = Color.Gray)
                        Text(data.visibility, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pressure", color = Color.Gray)
                        Text(data.pressure, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Hourly climate forecast (Hour, weather, rain %, temperature)
            Text(
                text = "Hourly Weather Forecast",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(data.hourlyForecast) { hourly ->
                    Card(
                        modifier = Modifier
                            .width(90.dp)
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = hourly.hour, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Icon(
                                imageVector = if (hourly.condition.lowercase().contains("ensolarado") || hourly.condition.lowercase().contains("sunny")) Icons.Default.Star
                                              else if (hourly.condition.lowercase().contains("chuva") || hourly.condition.lowercase().contains("rain")) Icons.Default.Warning
                                              else Icons.Default.Menu,
                                contentDescription = hourly.condition,
                                tint = if (hourly.condition.lowercase().contains("ensolarado") || hourly.condition.lowercase().contains("sunny")) Color(0xFFFFB300) else Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(text = hourly.condition, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🌧 ${hourly.rainProb}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(text = hourly.temp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // Local Surf Knowledge Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF2DFD0).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Local Knowledge", tint = Color(0xFF706256))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Local Knowledge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF706256))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = data.localKnowledge, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF51453A))
                }
            }

            Spacer(modifier = Modifier.height(48.dp)) // Padding to scroll comfortably
        }

        // Floating Action Share Trigger
        FloatingActionButton(
            onClick = onShare,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Share, contentDescription = "Share fab button")
        }
    }
}

@Composable
fun SourcesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = "Data Sources", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Data Sources", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "Real-time oceanographic and atmospheric data provided by the world's leading meteorological agencies.",
            color = Color.Gray,
            style = MaterialTheme.typography.bodyLarge
        )

        // NOAA Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("NOAA", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFE0B2), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Global", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD84315))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "National Oceanic and Atmospheric Administration. Provides essential satellite and ocean buoy data used for global wave modelling and sea heights.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // WaveWatch III
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WaveWatch III", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Primary Model", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Third-generation wave model developed by NOAA/NCEP, focusing on wave growth, propagation and dissipation in shallow and deep waters.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // ECMWF
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ECMWF", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE1F5FE), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Atmospheric", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0277BD))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "European Centre for Medium-Range Weather Forecasts. Globally recognised as the gold standard for surface pressure and surface wind modelling.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(14.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoLabel(title = "Precision", value = "9km")
                    InfoLabel(title = "Update", value = "6hr")
                    InfoLabel(title = "Scale", value = "Global")
                    InfoLabel(title = "Confidence", value = "99.8%")
                }
            }
        }

        // CDIP
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CDIP", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEDE7F6), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Buoys", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF651FFF))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Coastal Data Information Program. Specialises in processing and online transmission of coastal swell data and localised beach sensing.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Copernicus
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Copernicus Marine", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE0F7FA), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Temperature", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF006064))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "European Union Marine Environment Monitoring Service. Responsible for ultra-precise sea surface temperature readings globally.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Data Integrity visual banner card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF1B3D5D), Color(0xFF031424))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Data Integrity", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "We perform dynamic cross-referencing and real-time consolidation to deliver the most reliable forecast for your surf break.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun InfoLabel(title: String, value: String) {
    Card(
        modifier = Modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Light)
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ConditionBadge(condition: String) {
    val color = when (condition.lowercase()) {
        "epic" -> Color(0xFF20B2AA)
        "good" -> Color(0xFF20B2AA)
        "fair" -> Color(0xFFFF8C00)
        else -> Color.Gray
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = condition, color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}
