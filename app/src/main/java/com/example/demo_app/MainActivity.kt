package com.example.demo_app
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.demo_app.chat.ChatScreen
import com.example.demo_app.chat.ChatViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo_app.ui.theme.Demo_AppTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import android.graphics.Bitmap

import androidx.compose.ui.graphics.asImageBitmap

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Demo_AppTheme {
                Homescreen()
            }
        }
    }
}



val Pacifico: FontFamily = FontFamily(
    Font(R.font.pacifico_regular)
)

fun uriToBitmap(uri: Uri, context: android.content.Context): Bitmap? {

    return try {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {

            val source = ImageDecoder.createSource(
                context.contentResolver,
                uri
            )

            ImageDecoder.decodeBitmap(source)

        } else {

            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(
                context.contentResolver,
                uri
            )
        }

    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun Homescreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val vm: ChatViewModel = viewModel()

    var showChat by remember {
        mutableStateOf(false)
    }


    val detector = remember {
        YoloDetector(context)
    }

    var selectedImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var capturedImage by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var showResults by remember {
        mutableStateOf(false)
    }

    var prediction by remember {
        mutableStateOf<YoloPrediction?>(null)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {

            selectedImageUri = uri

            val bitmap = uriToBitmap(uri, context)

            if (bitmap != null) {
                capturedImage = bitmap
                showResults = false
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedImage = bitmap
            showResults = false
        }
    }


    // Chat screen
    if (showChat) {

        ChatScreen(
            viewModel = vm,
            onBack = {
                showChat = false
            }
        )

    }

// Detection Results screen
    else if (showResults && capturedImage != null) {

        DetectionResultsScreen(
            bitmap = capturedImage!!,
            prediction = prediction,
            onAskAboutDetection = {
                if (prediction != null) {
                    vm.askAboutDetection(prediction!!.className)
                    showChat = true
                }
            },
            onAskGeneral = {
                vm.clearClass()
                showChat = true
            }
        )

    }

// Captured image preview screen
    else if (capturedImage != null) {

        CapturedImageScreen(
            bitmap = capturedImage!!,

            onDetect = {
                prediction = detector.detect(capturedImage!!)
                showResults = true
            },

            onClickAgain = {
                cameraLauncher.launch(null)
            }
        )

    }

// Home screen
    else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Digital Museum of Krishna",
                fontSize = 28.sp,
                fontFamily = Pacifico
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Explore Krishna's Life Phases",
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Image(
                painter = painterResource(id = R.drawable.krishna_home),
                contentDescription = "Krishna",
                modifier = Modifier
                    .size(width = 220.dp, height = 280.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Discover the different phases of Krishna's life",
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    imagePickerLauncher.launch("image/*")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ADD IMAGE")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    cameraLauncher.launch(null)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SCAN IMAGE")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    vm.clearClass()
                    showChat = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ASK ABOUT KRISHNA")
            }
        }
    }
}

@Composable
fun CapturedImageScreen(
    bitmap: Bitmap,
    onDetect: () -> Unit,
    onClickAgain: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Image captured successfully!",
            fontSize = 24.sp,
            fontFamily = Pacifico
        )

        Spacer(modifier = Modifier.height(25.dp))

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Captured image",
            modifier = Modifier
                .size(width = 300.dp, height = 400.dp)
                .clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = onDetect,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("DETECT IMAGE")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onClickAgain,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CLICK AGAIN")
        }
    }
}

    @Composable
    fun DetectionResultsScreen(
        bitmap: Bitmap,
        prediction: YoloPrediction?,
        onAskAboutDetection: () -> Unit,
        onAskGeneral: () -> Unit
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Detection Results",
                fontSize = 28.sp,
                fontFamily = Pacifico
            )

            Spacer(modifier = Modifier.height(25.dp))

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Detected image",
                modifier = Modifier
                    .size(
                        width = 280.dp,
                        height = 360.dp
                    )
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Detected Phase:",
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = prediction?.className ?: "No detection",
                fontSize = 26.sp,
                fontFamily = Pacifico
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Confidence:",
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = if (prediction != null) {
                    String.format("%.1f%%", prediction.confidence * 100)
                } else {
                    "N/A"
                },
                fontSize = 24.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onAskAboutDetection,
                modifier = Modifier.fillMaxWidth(),
                enabled = prediction != null
            ) {
                Text("ASK ABOUT THIS LIFE PHASE")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAskGeneral,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ASK ANOTHER KRISHNA QUESTION")
            }
        }
    }


