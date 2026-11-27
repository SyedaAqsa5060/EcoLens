package com.ecolens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.content

import kotlinx.coroutines.launch

private val EcoGreen = Color(0xFF248A52)
private val LightBackground = Color(0xFFF4F8F3)

@OptIn(PublicPreviewAPI::class)
@Composable
fun ScannerScreen(
    onAnalysisComplete: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedImage by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var analysisResult by remember {
        mutableStateOf("")
    }

    var inferenceSource by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->

        if (bitmap != null) {
            selectedImage = bitmap
            analysisResult = ""
            errorMessage = ""
            inferenceSource = ""
        }
    }

    // Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri != null) {

            val bitmap = context.contentResolver
                .openInputStream(uri)
                ?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }

            selectedImage = bitmap
            analysisResult = ""
            errorMessage = ""
            inferenceSource = ""
        }
    }

    // Analyze Waste
    fun analyzeWaste(bitmap: Bitmap) {

        scope.launch {

            isLoading = true
            analysisResult = ""
            errorMessage = ""

            try {

                val model = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    modelName = "gemini-4-hydrogen",
                    onDeviceConfig = OnDeviceConfig(
                        mode = InferenceMode.PREFER_ON_DEVICE
                    )
                )

                val prompt = content {

                    image(bitmap)

                    text(
                        """
                        You are EcoLens, a smart waste sorting assistant.

                        Analyze this image and identify the waste.

                        Categories:
                        Plastic, Paper, Glass, Metal,
                        E-waste, Organic, Textile, Other.

                        Give the answer in this format:

                        Waste Category:
                        Object Identified:
                        Material:
                        Recycling Instructions:
                        Disposal Method:
                        Environmental Impact:
                        Eco Tip:

                        Use simple English.
                        Give practical recycling advice.
                        Do not invent information.
                        If the image is unclear, say so.
                        """.trimIndent()
                    )
                }

                val result = model.generateContent(prompt)

                analysisResult = result.text
                    ?: "No result received from Gemini."

                inferenceSource = result.inferenceSource.toString()

                // Save result in Scan History
                onAnalysisComplete(analysisResult)

            } catch (e: Exception) {

                errorMessage = e.localizedMessage
                    ?: "AI analysis failed."

            } finally {

                isLoading = false
            }
        }
    }

    // Scanner UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(10.dp))

        // BACK TO HOME BUTTON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {

            OutlinedButton(
                onClick = onBackClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = EcoGreen
                )
            ) {

                Text(
                    text = "← Back to Home",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Heading
        Text(
            text = "EcoLens Scanner 🌱",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = EcoGreen
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Image Preview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                if (selectedImage != null) {

                    Image(
                        bitmap = selectedImage!!.asImageBitmap(),
                        contentDescription = "Waste Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                } else {

                    Text(
                        text = "📸\n\nYour waste image will appear here",
                        fontSize = 17.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Camera Button
        Button(
            onClick = {
                cameraLauncher.launch(null)
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = EcoGreen
            )
        ) {

            Text(
                "📷 Take a Photo",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Gallery Button
        OutlinedButton(
            onClick = {
                galleryLauncher.launch("image/*")
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {

            Text(
                "🖼️ Choose from Gallery",
                fontSize = 16.sp,
                color = EcoGreen
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Analyze Button
        Button(
            onClick = {
                selectedImage?.let { bitmap ->
                    analyzeWaste(bitmap)
                }
            },

            enabled = selectedImage != null && !isLoading,

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = EcoGreen
            )
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text("Analyzing...")

            } else {

                Text(
                    "🔍 Analyze Waste",
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Error Message
        if (errorMessage.isNotEmpty()) {

            Text(
                text = "Error: $errorMessage",
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        // AI Result
        if (analysisResult.isNotEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "🌱 EcoLens AI Analysis",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EcoGreen
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = buildAnnotatedString {

                            val lines = analysisResult.lines()

                            lines.forEachIndexed { index, line ->

                                val colonIndex = line.indexOf(':')

                                if (colonIndex > 0) {

                                    withStyle(
                                        SpanStyle(
                                            color = EcoGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {

                                        append(
                                            line.substring(
                                                0,
                                                colonIndex + 1
                                            )
                                        )
                                    }

                                    append(
                                        line.substring(colonIndex + 1)
                                    )

                                } else {

                                    append(line)
                                }

                                if (index != lines.lastIndex) {
                                    append("\n")
                                }
                            }
                        },

                        fontSize = 15.sp,
                        color = Color.DarkGray,
                        lineHeight = 23.sp
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = "AI Inference: $inferenceSource",
                        fontSize = 12.sp,
                        color = EcoGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}