package com.ecolens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecolens.ui.theme.EcoLensTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

private val EcoGreen = Color(0xFF248A52)
private val LightBackground = Color(0xFFF4F8F3)
private val DarkGreen = Color(0xFF174D32)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Enable App Check Debug Provider
        FirebaseAppCheck.getInstance()
            .installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )

        enableEdgeToEdge()

        setContent {
            EcoLensTheme {

                var currentScreen by remember {
                    mutableStateOf("HOME")
                }

                val scanHistory = remember {
                    mutableStateListOf<String>()
                }

                // Back button handling
                BackHandler(enabled = currentScreen != "HOME") {
                    currentScreen = "HOME"
                }

                when (currentScreen) {

                    "HOME" -> {
                        EcoLensHomeScreen(
                            onScanClick = {
                                currentScreen = "SCANNER"
                            },
                            onGuideClick = {
                                currentScreen = "GUIDE"
                            },
                            onTipsClick = {
                                currentScreen = "TIPS"
                            },
                            onHistoryClick = {
                                currentScreen = "HISTORY"
                            }
                        )
                    }

                    "SCANNER" -> {
                        ScannerScreen(
                            onAnalysisComplete = { result ->
                                scanHistory.add(0, result)
                            },
                            onBackClick = {
                                currentScreen = "HOME"
                            }
                        )
                    }

                    "GUIDE" -> {
                        RecyclingGuideScreen {
                            currentScreen = "HOME"
                        }
                    }

                    "TIPS" -> {
                        EnvironmentalTipsScreen {
                            currentScreen = "HOME"
                        }
                    }

                    "HISTORY" -> {
                        ScanHistoryScreen(
                            history = scanHistory,
                            onBack = {
                                currentScreen = "HOME"
                            }
                        )
                    }
                }
            }
        }
    }
}


// ================= HOME SCREEN =================

@Composable
fun EcoLensHomeScreen(
    onScanClick: () -> Unit,
    onGuideClick: () -> Unit,
    onTipsClick: () -> Unit,
    onHistoryClick: () -> Unit
) {

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LightBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "🌱",
                    fontSize = 35.sp
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {

                    Text(
                        text = "EcoLens",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Text(
                        text = "Smart Waste Recycling Assistant",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Welcome Section
            Text(
                text = "Make Every Waste Count!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Identify waste, discover recycling options, and make our planet cleaner.",
                fontSize = 15.sp,
                color = Color.DarkGray,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            // Scan Waste Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = EcoGreen
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    Text(
                        text = "📸",
                        fontSize = 35.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Scan Your Waste",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Take a picture or select an image to identify your waste.",
                        fontSize = 14.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onScanClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = EcoGreen
                        )
                    ) {

                        Text(
                            text = "Start Scanning",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Features Heading
            Text(
                text = "Explore EcoLens",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(15.dp))

            FeatureCard(
                emoji = "♻️",
                title = "Recycling Guide",
                description = "Learn how to recycle different waste materials.",
                onClick = onGuideClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                emoji = "🌍",
                title = "Environmental Tips",
                description = "Discover simple ways to protect our planet.",
                onClick = onTipsClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                emoji = "📋",
                title = "Scan History",
                description = "View your previously identified waste items.",
                onClick = onHistoryClick
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Together for a Greener Future 🌱",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 15.dp),
                fontSize = 14.sp,
                color = EcoGreen,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


// ================= FEATURE CARD =================

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = emoji,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.width(15.dp))

            Column {

                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


// ================= RECYCLING GUIDE =================

@Composable
fun RecyclingGuideScreen(
    onBack: () -> Unit
) {

    ContentPage(
        title = "♻️ Recycling Guide",
        onBack = onBack,
        items = listOf(
            "🧴 Plastic" to
                    "Clean plastic bottles and containers before recycling. Avoid mixing them with food waste.",

            "📄 Paper" to
                    "Keep paper and cardboard dry. Remove food stains and recycle clean paper products.",

            "🍾 Glass" to
                    "Rinse glass bottles and jars. Separate glass from other waste materials.",

            "🥫 Metal" to
                    "Clean aluminium cans and metal containers before placing them in recycling bins.",

            "🔋 E-waste" to
                    "Never throw batteries, phones, or electronic devices into regular bins. Take them to an authorized e-waste collection point."
        )
    )
}


// ================= ENVIRONMENTAL TIPS =================

@Composable
fun EnvironmentalTipsScreen(
    onBack: () -> Unit
) {

    ContentPage(
        title = "🌍 Environmental Tips",
        onBack = onBack,
        items = listOf(
            "💧 Save Water" to
                    "Turn off taps when not in use and repair leaking taps.",

            "💡 Save Electricity" to
                    "Switch off lights, fans, and appliances when you leave a room.",

            "🛍️ Reduce Plastic" to
                    "Use reusable shopping bags and water bottles instead of single-use plastic.",

            "🌳 Plant Trees" to
                    "Plant trees and take care of green spaces around your home.",

            "♻️ Reuse and Recycle" to
                    "Reuse useful items and separate waste materials for recycling."
        )
    )
}


// ================= COMMON CONTENT PAGE =================

@Composable
fun ContentPage(
    title: String,
    onBack: () -> Unit,
    items: List<Pair<String, String>>
) {

    Scaffold(
        containerColor = LightBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EcoGreen
                )
            ) {
                Text("← Back")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(20.dp))

            items.forEach { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = item.first,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.second,
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}


// ================= SCAN HISTORY =================

@Composable
fun ScanHistoryScreen(
    history: List<String>,
    onBack: () -> Unit
) {

    Scaffold(
        containerColor = LightBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EcoGreen
                )
            ) {
                Text("← Back")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "📋 Scan History",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(15.dp))

            if (history.isEmpty()) {

                Text(
                    text = "No scans yet. Start scanning waste to see your history here.",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    lineHeight = 23.sp
                )

            } else {

                history.forEachIndexed { index, result ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {

                            Text(
                                text = "Scan ${history.size - index}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = EcoGreen
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = result,
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
        }
    }
}