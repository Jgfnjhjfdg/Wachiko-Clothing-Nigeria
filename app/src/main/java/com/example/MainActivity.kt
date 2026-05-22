package com.example

import android.app.Application
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BespokeOrder
import com.example.data.MeasurementProfile
import com.example.model.CatalogItem
import com.example.model.FashionCatalog
import com.example.ui.FashionViewModel
import com.example.ui.FashionViewModelFactory
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize the ViewModel using the standard application workshop factory
                val context = LocalContext.current
                val viewModel: FashionViewModel = viewModel(
                    factory = FashionViewModelFactory(context.applicationContext as Application)
                )
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        WachikoBottomNavigationBar(viewModel = viewModel)
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        WachikoAppMainContent(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun WachikoBottomNavigationBar(viewModel: FashionViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    
    // Applying navigation bar padding to strictly support system gesture areas
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_navigation_bar"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val tabs = listOf(
            Triple(0, Icons.Outlined.Storefront, "Studio Catalog"),
            Triple(1, Icons.Outlined.Straighten, "Measurements"),
            Triple(2, Icons.Outlined.ShoppingBag, "Orders & Custom"),
            Triple(3, Icons.Outlined.AutoAwesome, "AI Consultant")
        )
        
        tabs.forEach { (index, icon, label) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { viewModel.setTab(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = label, 
                        fontSize = 11.sp,
                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoyalEmerald,
                    selectedTextColor = RoyalEmerald,
                    indicatorColor = EmeraldLight,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                ),
                modifier = Modifier.testTag("nav_tab_$index")
            )
        }
    }
}

@Composable
fun WachikoAppMainContent(viewModel: FashionViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val activeCatalogItem by viewModel.selectedCatalogItem.collectAsState()

    AnimatedContent(
        targetState = Pair(selectedTab, activeCatalogItem != null),
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "tab_animation"
    ) { (tab, isCustomizing) ->
        if (isCustomizing) {
            // Show Bespoke Interactive Configurator Screen if item clicked
            BespokeCustomizerScreen(viewModel = viewModel)
        } else {
            when (tab) {
                0 -> CatalogScreen(viewModel = viewModel)
                1 -> MeasurementsScreen(viewModel = viewModel)
                2 -> BookingAndOrdersScreen(viewModel = viewModel)
                3 -> AiConsultantScreen(viewModel = viewModel)
            }
        }
    }
}

// ==================== SCREEN 1: CATALOG SCREEN ====================
@Composable
fun CatalogScreen(viewModel: FashionViewModel) {
    val selectedGenderFilter by viewModel.selectedGenderFilter.collectAsState()
    
    // Filter the items according to the requested categories
    val filteredItems = remember(selectedGenderFilter) {
        if (selectedGenderFilter == "All") {
            FashionCatalog.items
        } else {
            FashionCatalog.items.filter { it.gender.equals(selectedGenderFilter, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Atelier Header Welcome
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WACHIKO CLOTHING",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    color = RoyalEmerald,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Premium Northern Traditional Atelier",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SaharanGold,
                    letterSpacing = 0.5.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(RoyalEmerald),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Royal Emblem",
                    tint = SaharanGold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Introduction Banner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = OnyxBlack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        // Drawing subtle Royal Hausa-inspired geometric background accents
                        drawCircle(
                            color = RoyalEmerald.copy(alpha = 0.4f),
                            radius = size.width / 2.5f,
                            center = Offset(size.width * 0.9f, size.height * 0.2f)
                        )
                    }
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                    Text(
                        text = "Royal Customized Tailoring",
                        color = LightIvory,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Customize fine Swiss Atiku, heavy Sallah Brocade & authentic Dutch Wax Ankara block prints tailored to your exact fit.",
                        color = SoftClay,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Gender/Category Selection row
        Text(
            text = "Select Traditional Category",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("gender_filters_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filterOptions = listOf("All" to "All Apparels", "Male" to "Gentlemen", "Female" to "Ladies")
            filterOptions.forEach { (filterValue, label) ->
                val isSelected = selectedGenderFilter == filterValue
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setGenderFilter(filterValue) },
                    label = { 
                        Text(
                            text = label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ) 
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalEmerald,
                        selectedLabelColor = LightIvory,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = Color.DarkGray
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_chip_$filterValue")
                )
            }
        }

        // Heading dynamically displaying counts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (selectedGenderFilter) {
                    "Male" -> "Gents Traditional Styles (${filteredItems.size})"
                    "Female" -> "Ankara & Womens Couture (${filteredItems.size})"
                    else -> "All Traditional Creations (${filteredItems.size})"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = OnyxBlack
            )
        }

        // List of Available Styles in Traditional Grid Cards
        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No outfits match this category.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems) { item ->
                    CatalogItemRow(item = item, onSelect = { viewModel.selectCatalogItem(item) })
                }
            }
        }
    }
}

@Composable
fun CatalogItemRow(item: CatalogItem, onSelect: () -> Unit) {
    val formattedPrice = remember(item.basePriceNGN) {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "NG"))
        format.format(item.basePriceNGN)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("catalog_item_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Traditional Artistic Badge Icon based on Gender & type
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (item.gender == "Male") {
                                listOf(RoyalEmerald, RoyalEmerald.copy(alpha = 0.7f))
                            } else {
                                listOf(SaharanGold, SaharanGold.copy(alpha = 0.7f))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.gender == "Male") Icons.Outlined.Handyman else Icons.Outlined.Style,
                    contentDescription = item.gender,
                    tint = LightIvory,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Traditional Origin indicator Label
                    Text(
                        text = item.traditionalName.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.gender == "Male") RoyalEmerald else RichGoldDark,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (item.gender == "Male") RoyalEmerald.copy(alpha = 0.1f) else SaharanGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = item.gender,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (item.gender == "Male") RoyalEmerald else RichGoldDark,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnyxBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    lineHeight = 15.sp,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "From $formattedPrice",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = RoyalEmerald
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = "Tailoring Time",
                            tint = Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${item.estimatedDays} days",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}


// ==================== BESPOKE INTERACTIVE CONFIGURATOR ====================
@Composable
fun BespokeCustomizerScreen(viewModel: FashionViewModel) {
    val context = LocalContext.current
    val item by viewModel.selectedCatalogItem.collectAsState()
    val customFabric by viewModel.customFabric.collectAsState()
    val customColor by viewModel.customColor.collectAsState()
    val customEmbroidery by viewModel.customEmbroidery.collectAsState()
    val customCapColor by viewModel.customCapColor.collectAsState()
    val selectedProfile by viewModel.selectedProfileForOrder.collectAsState()
    
    val profiles by viewModel.measurementProfiles.collectAsState()

    var scheduledDate by remember { mutableStateOf("June 15, 2026 (Eid Al-Adha)") }
    var notes by remember { mutableStateOf("") }
    var guestClientName by remember { mutableStateOf("") }

    if (item == null) return

    val formattedPrice = remember(item) {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "NG"))
        format.format(item!!.basePriceNGN)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Back Header Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.selectCatalogItem(null) },
                modifier = Modifier.testTag("back_to_catalog_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = RoyalEmerald
                )
            }
            Text(
                text = "Bespoke Royal Studio",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalEmerald,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Title and Info
        Text(
            text = item!!.name,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            color = OnyxBlack
        )
        Text(
            text = "Bespoke tailoring configuration for ${item!!.gender} traditional wear",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Split visual item details banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldLight.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Atelier Specifications:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = RoyalEmerald
                )
                Text(
                    text = item!!.description,
                    fontSize = 12.sp,
                    color = OnyxBlack,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Base Tailoring Cost: $formattedPrice",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = RoyalEmerald
                    )
                    Text(
                        text = "Estimated Time: ${item!!.estimatedDays} Days",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        Divider(modifier = Modifier.padding(bottom = 16.dp))

        // Step 1: Fabric Materials Selection Option
        Text(
            text = "1. Select Elite Fabric Selection",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Horizontal list of fabric material recommendation chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allFabrics = item!!.fabricRecommendations + listOf("Cotton Cashmere Mix", "Polished Royal Linen")
            items(allFabrics) { fabric ->
                val isSelected = customFabric == fabric
                Card(
                    modifier = Modifier
                        .clickable { viewModel.setCustomFabric(fabric) }
                        .testTag("fabric_$fabric"),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RoyalEmerald else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(1.dp, if (isSelected) RoyalEmerald else Color.LightGray)
                ) {
                    Text(
                        text = fabric,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) LightIvory else Color.DarkGray,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Step 2: Traditional Sallah / Ankara Colors Row
        Text(
            text = "2. Select Traditional Palette",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val traditionalColors = listOf(
            Triple("Royal Emerald", Color(0xFF0F5244), "Emerald Green"),
            Triple("Saharan Gold", Color(0xFFD49C16), "Gold Accent"),
            Triple("Imperial White", Color(0xFFFBFBFA), "Royal White"),
            Triple("Sand-Dune Beige", Color(0xFFDFCCB7), "Nordic Beige"),
            Triple("Burgundy Queen", Color(0xFF6B1A2C), "Lush Wine/Onyx"),
            Triple("Midnight Navy", Color(0xFF131D33), "Midnight Blue"),
            Triple("Ankara Peacock", Color(0xFF0F7A8A), "Teal Mix Blue"),
            Triple("Kano Indigo", Color(0xFF1B1464), "Royal Purple Indigo")
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(traditionalColors) { (name, color, label) ->
                val isSelected = customColor == name
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) SaharanGold else Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { viewModel.setCustomColor(name) }
                        .testTag("color_$name"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = if (color == Color(0xFFFBFBFA)) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = "Selected Theme Color: $customColor",
            fontSize = 12.sp,
            color = Color.DarkGray,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Step 3: Embroidery Layouts / Stonework Selection based on Gender
        Text(
            text = if (item!!.gender == "Male") "3. Choose Royal Northern Embroidery Pattern" else "3. Choose Ankara Stonework & Trimmings",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allEmbeds = item!!.embroideryStyles + listOf("Standard Sovereign Stitch", "Modern Minimal Line Accent")
            items(allEmbeds) { embed ->
                val isSelected = customEmbroidery == embed
                Card(
                    modifier = Modifier
                        .clickable { viewModel.setCustomEmbroidery(embed) }
                        .testTag("embroidery_$embed"),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RoyalEmerald else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(1.dp, if (isSelected) RoyalEmerald else Color.LightGray)
                ) {
                    Text(
                        text = embed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) LightIvory else Color.DarkGray,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Step 4: Gender Accessories (Fula Cap for Male, Gele Headtie for Female)
        Text(
            text = if (item!!.gender == "Male") "4. Traditional Cap Alignment (Fula Size)" else "4. Premium Headwrap Accent (Gele Accessory)",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val accessories = if (item!!.gender == "Male") {
            listOf("Emerald-Gold Sovereign Fula", "Kano Red-Striped Handwoven Fula", "Beige-Silver Malamai Cap", "Minimalist Velvet Cap")
        } else {
            listOf("Signature Matching Silk Gele", "Prestitched Multicolored Pleats Gele", "Sovereign Gold-Border Turban", "Luxury Silk Shoulder Veil")
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(accessories) { acc ->
                val isSelected = customCapColor == acc
                Card(
                    modifier = Modifier
                        .clickable { viewModel.setCustomCapColor(acc) }
                        .testTag("accessory_$acc"),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RoyalEmerald else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(1.dp, if (isSelected) RoyalEmerald else Color.LightGray)
                ) {
                    Text(
                        text = acc,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) LightIvory else Color.DarkGray,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Divider(modifier = Modifier.padding(bottom = 16.dp))

        // Step 5: Link Client Sizing Profile to Order
        Text(
            text = "5. Link Measurement Sizing Profile",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Select a saved user profile or write a client name below.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (profiles.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "No Profiles",
                    tint = SaharanGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "No saved profiles yet. We will book as instant order with default fit.",
                    fontSize = 12.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        } else {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(profiles) { profile ->
                    val isSelected = selectedProfile?.id == profile.id
                    Card(
                        modifier = Modifier
                            .clickable { viewModel.setSelectedProfileForOrder(if (isSelected) null else profile) }
                            .testTag("apply_profile_${profile.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) EmeraldLight else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isSelected) RoyalEmerald else Color.LightGray
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = profile.profileName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = OnyxBlack
                            )
                            Text(
                                text = "Cap: ${profile.fulaCapSize}\" | Sleeve: ${profile.sleeve}\"",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Alternative Guest Client Name Text Field
        OutlinedTextField(
            value = guestClientName,
            onValueChange = { guestClientName = it },
            label = { Text("Or Enter Client Name (For Guest Mode)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("custom_client_name"),
            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Name") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalEmerald,
                focusedLabelColor = RoyalEmerald
            )
        )

        // Sallah / Event target booking date
        OutlinedTextField(
            value = scheduledDate,
            onValueChange = { scheduledDate = it },
            label = { Text("Target Handover Date (e.g. Sallah Eid-Al-Adha)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("target_delivery_date"),
            leadingIcon = { Icon(imageVector = Icons.Default.Event, contentDescription = "Schedule") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalEmerald,
                focusedLabelColor = RoyalEmerald
            )
        )

        // Custom Notes Text Field
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Special Needlework Directions / Notes") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag("tailoring_notes_input"),
            maxLines = 3,
            leadingIcon = { Icon(imageVector = Icons.AutoMirrored.Outlined.Assignment, contentDescription = "Directions") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalEmerald,
                focusedLabelColor = RoyalEmerald
            )
        )

        // Submit Button to Place Booking Order
        Button(
            onClick = {
                val chosenName = if (guestClientName.isNotBlank()) guestClientName else (selectedProfile?.profileName ?: "Bespoke Royal Client")
                viewModel.submitBespokeOrder(scheduledDate, notes, chosenName)
                Toast.makeText(context, "Royal Order placed in Tailoring workshop queue!", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("checkout_order_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = RoyalEmerald,
                contentColor = LightIvory
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Submit")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SUBMIT CUSTOM DESIGN ORDER",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        }
    }
}


// ==================== SCREEN 2: MEASUREMENTS PROFILE HUB ====================
@Composable
fun MeasurementsScreen(viewModel: FashionViewModel) {
    val profiles by viewModel.measurementProfiles.collectAsState()
    
    // Form Inputs from ViewModel
    val formName by viewModel.profileFormName.collectAsState()
    val chest by viewModel.chest.collectAsState()
    val shoulder by viewModel.shoulder.collectAsState()
    val neck by viewModel.neck.collectAsState()
    val sleeve by viewModel.sleeve.collectAsState()
    val kaftanLength by viewModel.lengthKaftan.collectAsState()
    val babbanRigaLength by viewModel.lengthBabbanRiga.collectAsState()
    val trouserLength by viewModel.trouserLength.collectAsState()
    val capSize by viewModel.fulaCapSize.collectAsState()
    val instructions by viewModel.specialInstructions.collectAsState()

    var activeGenderTab by remember { mutableStateOf("Male") } // "Male" or "Female" measurement helpers
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "MEASUREMENTS VAULT",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            color = RoyalEmerald,
            letterSpacing = 1.sp
        )
        Text(
            text = "Store sizing profiles for yourself, brothers, wives, and family members. Never make a stitch error.",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // List of Active saved Measurement Cards
        if (profiles.isNotEmpty()) {
            Text(
                text = "Saved Sizing Profiles (${profiles.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnyxBlack,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(profiles) { profile ->
                    MeasurementProfileCard(
                        profile = profile, 
                        onEdit = { viewModel.fillFormFromProfile(profile) },
                        onDelete = { viewModel.deleteProfile(profile) }
                    )
                }
            }
        }

        // Header Form styling
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Aatelier Blueprint Form",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = RoyalEmerald,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Input Profile Label Name
                OutlinedTextField(
                    value = formName,
                    onValueChange = { viewModel.updateProfileForm(it, chest, shoulder, neck, sleeve, kaftanLength, babbanRigaLength, trouserLength, capSize, instructions) },
                    label = { Text("Profile Association (e.g., Brother Ahmad, Amira)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("measurement_profile_name"),
                    leadingIcon = { Icon(imageVector = Icons.Default.ContactPage, contentDescription = "Profile Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalEmerald,
                        focusedLabelColor = RoyalEmerald
                    )
                )

                // Toggle gender helper mode to dynamically highlight metrics
                TabRow(
                    selectedTabIndex = if (activeGenderTab == "Male") 0 else 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Tab(
                        selected = activeGenderTab == "Male",
                        onClick = { activeGenderTab = "Male" },
                        text = { Text("Gentlemen Guidelines (Kaftan/Rigas)") }
                    )
                    Tab(
                        selected = activeGenderTab == "Female",
                        onClick = { activeGenderTab = "Female" },
                        text = { Text("Ladies Guidelines (Ankara/Bubu)") }
                    )
                }

                Text(
                    text = "Please record measurements in inches (\") as standard in Nigerian Tailoring.",
                    fontSize = 11.sp,
                    color = SaharanGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Sizing parameters split layout
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { viewModel.updateProfileForm(formName, it, shoulder, neck, sleeve, kaftanLength, babbanRigaLength, trouserLength, capSize, instructions) },
                        label = { Text("Chest size") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_chest"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                    OutlinedTextField(
                        value = shoulder,
                        onValueChange = { viewModel.updateProfileForm(formName, chest, it, neck, sleeve, kaftanLength, babbanRigaLength, trouserLength, capSize, instructions) },
                        label = { Text("Shoulders") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_shoulder"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = neck,
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, it, sleeve, kaftanLength, babbanRigaLength, trouserLength, capSize, instructions) },
                        label = { Text("Neck girth") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_neck"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                    OutlinedTextField(
                        value = sleeve,
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, it, kaftanLength, babbanRigaLength, trouserLength, capSize, instructions) },
                        label = { Text("Sleeve Length") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_sleeve"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = if (activeGenderTab == "Male") kaftanLength else "38.0", // Reused dynamically for female bust line
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, sleeve, it, babbanRigaLength, trouserLength, capSize, instructions) },
                        label = { Text(if (activeGenderTab == "Male") "Kaftan length" else "Bust to Waist") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_kaftan_len"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                    OutlinedTextField(
                        value = if (activeGenderTab == "Male") babbanRigaLength else "58.0", // Reused for female full dress gown length
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, sleeve, kaftanLength, it, trouserLength, capSize, instructions) },
                        label = { Text(if (activeGenderTab == "Male") "Babban Riga len" else "Gown Full len") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_riga_len"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trouserLength,
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, sleeve, kaftanLength, babbanRigaLength, it, capSize, instructions) },
                        label = { Text(if (activeGenderTab == "Male") "Trouser Length" else "Skirt Length") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_trouser_len"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                    OutlinedTextField(
                        value = capSize,
                        onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, sleeve, kaftanLength, babbanRigaLength, trouserLength, it, instructions) },
                        label = { Text(if (activeGenderTab == "Male") "Fula Cap size" else "Gele Head Circum") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_cap_size"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Specialty remarks
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { viewModel.updateProfileForm(formName, chest, shoulder, neck, sleeve, kaftanLength, babbanRigaLength, trouserLength, capSize, it) },
                    label = { Text("Special seamstress notes (e.g. Left-handed pocket, High collar)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("input_special_notes"),
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalEmerald)
                )

                // Save button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.clearProfileForm() },
                        modifier = Modifier.weight(0.4f),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
                    ) {
                        Text("Reset Form")
                    }

                    Button(
                        onClick = { viewModel.saveProfile() },
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("save_profile_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SAVE RECODRD")
                    }
                }
            }
        }
    }
}

@Composable
fun MeasurementProfileCard(
    profile: MeasurementProfile, 
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .testTag("profile_card_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = RoyalEmerald),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profile.profileName,
                    color = LightIvory,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = SaharanGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Profile",
                            tint = Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            
            Divider(color = LightIvory.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // Measurement specs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Chest: ${profile.chest}\"", color = SoftClay, fontSize = 11.sp)
                Text(text = "Shoulder: ${profile.shoulder}\"", color = SoftClay, fontSize = 11.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Neck: ${profile.neck}\"", color = SoftClay, fontSize = 11.sp)
                Text(text = "Sleeve: ${profile.sleeve}\"", color = SoftClay, fontSize = 11.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Riga/Gown: ${profile.lengthBabbanRiga}\"", color = SoftClay, fontSize = 11.sp)
                Text(text = "Cap/Gele: ${profile.fulaCapSize}\"", color = SoftClay, fontSize = 11.sp)
            }
        }
    }
}


// ==================== SCREEN 3: BOOKINGS & ACTIVE ORDERS ====================
@Composable
fun BookingAndOrdersScreen(viewModel: FashionViewModel) {
    val orders by viewModel.bespokeOrders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Workshop Title Header
        Text(
            text = "TAILORING WORKSHOP TRACKER",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = RoyalEmerald,
            letterSpacing = 0.8.sp
        )
        Text(
            text = "Real-time look inside the Wachiko workshop. Monitor the status of your bespoke outfits.",
            fontSize = 11.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPasteOff, 
                        contentDescription = "No Orders",
                        tint = Color.LightGray,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your Wardrobe is currently empty.",
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "Head to the Studio Catalog and order your custom designs today!",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp).padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.setTab(0) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald)
                    ) {
                        Text("EXPLORE Traditional CATALOG")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { order ->
                    BespokeOrderTrackerCard(order = order, onCancel = { viewModel.cancelOrder(order.id) })
                }
            }
        }
    }
}

@Composable
fun BespokeOrderTrackerCard(order: BespokeOrder, onCancel: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: client and style
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ORDER #${order.id + 1000}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaharanGold
                    )
                    Text(
                        text = order.styleName,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = OnyxBlack
                    )
                    Text(
                        text = "Client Fit Record: ${order.customerName}",
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Status badge
                Surface(
                    color = when (order.status) {
                        "Confirmed" -> RoyalEmerald.copy(alpha = 0.15f)
                        "Tailoring" -> SaharanGold.copy(alpha = 0.15f)
                        "Ready" -> Color.Green.copy(alpha = 0.15f)
                        else -> Color.LightGray
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = order.status.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = when (order.status) {
                            "Confirmed" -> RoyalEmerald
                            "Tailoring" -> RichGoldDark
                            "Ready" -> Color(0xFF1E824C)
                            else -> Color.DarkGray
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Configuration specification text summary
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "FABRIC MATERIAL", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(text = order.fabricType, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnyxBlack)
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "COLOR & THREADS", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(text = order.fabricColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnyxBlack)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "EMBROIDERY & TRIMS", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(text = order.embroideryStyle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnyxBlack)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "HEADWEAR ACCENT", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(text = order.chosenCapColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnyxBlack)
                }
            }

            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color.LightGray.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Notes: \"${order.notes}\"",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Traditional Tailoring timeline bar
            Text(
                text = "Tailoring Progress Schedule",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = when (order.status) {
                    "Confirmed" -> 0.35f
                    "Tailoring" -> 0.70f
                    "Ready" -> 1.0f
                    else -> 0.1f
                },
                color = RoyalEmerald,
                trackColor = Color.LightGray.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Handover Delivery: ${order.scheduledDate}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalEmerald
                )
                
                TextButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                    modifier = Modifier.testTag("cancel_order_${order.id}")
                ) {
                    Icon(imageVector = Icons.Default.Cancel, contentDescription = "Cancel", modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Cancel Fitting", fontSize = 10.sp)
                }
            }
        }
    }
}


// ==================== SCREEN 4: AI STYLE CONSULTANT ====================
@Composable
fun AiConsultantScreen(viewModel: FashionViewModel) {
    val aiInput by viewModel.aiOccasionInput.collectAsState()
    val aiResponse by viewModel.aiAdviceResponse.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()

    val keyPresets = listOf(
        Pair("Wedding", Icons.Default.Celebration),
        Pair("Friday Prayers", Icons.Default.Mosque),
        Pair("Eid Festival", Icons.Default.Festival),
        Pair("Sallah Celebration", Icons.Default.LocalActivity)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Atelier AI Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SaharanGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome, 
                    contentDescription = "AI",
                    tint = RoyalEmerald,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "WACHIKO AI STYLE ADVISOR",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = RoyalEmerald,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Direct consulting from our Head Designer's knowledge ledger.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preset prompts selection
        Text(
            text = "Select Royal Occasion Guidelines",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = OnyxBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(keyPresets) { (label, icon) ->
                Card(
                    modifier = Modifier
                        .clickable { viewModel.selectPresetOccasion(label) }
                        .testTag("preset_$label"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = icon, contentDescription = label, tint = RoyalEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = OnyxBlack)
                    }
                }
            }
        }

        // Custom Query Input Area
        OutlinedTextField(
            value = aiInput,
            onValueChange = { viewModel.setAiInput(it) },
            placeholder = { Text("Describe your custom occasion (e.g. Kaduna Polo Cup, Durban, Sallah festival)...") },
            label = { Text("Consult custom traditional match") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("ai_consultant_text_input"),
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalEmerald,
                focusedLabelColor = RoyalEmerald
            )
        )

        Button(
            onClick = { viewModel.askAiConsultant("") },
            enabled = aiInput.isNotBlank() && !aiLoading,
            colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, disabledContainerColor = Color.Gray),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("ask_ai_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (aiLoading) {
                CircularProgressIndicator(color = LightIvory, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CONSULTING THE ATELIER MASTER...")
            } else {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Consult")
                Spacer(modifier = Modifier.width(8.dp))
                Text("GET ROYAL STYLING BLUEPRINT")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Render AI Consultation Document Screen Output
        if (aiResponse != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_result_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = OnyxBlack)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ATELIER CONSULTATION MEMO",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SaharanGold,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Signature Seals",
                            tint = SaharanGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = aiResponse!!.trim(),
                        color = LightIvory,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        fontFamily = FontFamily.SansSerif
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = SaharanGold.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Issued by Royal Consultant Office at Wachiko Clothing, 2026",
                        fontSize = 10.sp,
                        color = SoftClay,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
