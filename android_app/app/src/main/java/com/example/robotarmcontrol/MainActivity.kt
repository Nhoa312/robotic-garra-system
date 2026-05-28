package com.example.robotarmcontrol
import java.nio.ByteBuffer
import androidx.camera.core.ImageCapture
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.*
import androidx.camera.core.ImageCaptureException
import java.nio.ByteOrder
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.ui.layout.ContentScale
import androidx.camera.core.ImageAnalysis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.YuvImage
import java.io.ByteArrayOutputStream
import android.graphics.Rect
import androidx.camera.core.ImageProxy
import java.util.concurrent.Executors
import org.tensorflow.lite.Interpreter
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.io.FileInputStream
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import androidx.navigation.NavController
import androidx.navigation.compose.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.util.UUID
import android.bluetooth.BluetoothSocket
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.camera.core.Preview
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import android.graphics.BitmapFactory
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var bluetoothSocket by remember { mutableStateOf<BluetoothSocket?>(null) }

    val navController = rememberNavController()
    var showBluetooth by remember { mutableStateOf(false) }
    val sendData: (String) -> Unit = { message ->
        try {
            bluetoothSocket?.outputStream?.write((message + "\n").toByteArray())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },

        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Image(
                            painter = painterResource(id = R.drawable.logorobot),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "ROBOT ARM CONTROL",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = Color.Black
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        showBluetooth = true
                    }) {
                        Icon(Icons.Default.Bluetooth, contentDescription = "Bluetooth")
                    }
                }
            )
        },




        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("manual") },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Manual") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("voice") },
                    icon = { Icon(Icons.Default.Mic, contentDescription = null) },
                    label = { Text("Voice") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("vision") },
                    icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                    label = { Text("Vision") }
                )
            }
        }

    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "manual",
            modifier = Modifier.padding(padding)
        ) {
            composable("manual") { ManualScreen(sendData) }
            composable("voice") { VoiceScreen(sendData) }
            composable("vision") { VisionScreen(sendData) }
        }
    }
    if (showBluetooth) {
        AlertDialog(
            onDismissRequest = { showBluetooth = false },
            confirmButton = {},
            text = {
                BluetoothScreen { device ->

                    val uuid = java.util.UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

                    Thread {
                        try {
                            val socket = device.createInsecureRfcommSocketToServiceRecord(uuid)
                            socket.connect()
                            bluetoothSocket = socket

                            scope.launch {
                                snackbarHostState.showSnackbar("Connected to ${device.name}")
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                            scope.launch {
                                snackbarHostState.showSnackbar("Connection failed")
                            }
                        }
                    }.start()

                    showBluetooth = false
                }
            }
        )
    }
}


//Data classes
data class ServoState(
    val name: String,
    var value: Float
)

//Sliders
@Composable
fun ServoSlider(servo: ServoState, onChange: (Float) -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(servo.name, style = MaterialTheme.typography.bodyLarge)

        Slider(
            value = servo.value,
            onValueChange = {
                servo.value = it
                onChange(it)
            },
            valueRange = 0f..180f
        )

        Text("${servo.value.toInt()}°")
    }
}

//Real Control
@Composable
fun ManualScreen(sendData: (String) -> Unit) {

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()


    val sequence = remember { mutableStateListOf<List<Int>>() }


    val servoCount = 5

    val servos = remember {
        mutableStateListOf<Float>().apply {
            repeat(servoCount) { add(90f) }
        }
    }

    val names = listOf(
        "Gripper",
        "Wrist",
        "Arm",
        "Elbow",
        "Base"
    )

    var repeatCount by remember { mutableStateOf(1f) }
    var loopMode by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()) // 🔥 SCROLL FIX
        ) {

            Text("Manual Control", style = MaterialTheme.typography.titleLarge)
            Robot3DView()

            Spacer(modifier = Modifier.height(10.dp))


            names.forEachIndexed { index, name ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {

                    Text(name)

                    Slider(
                        value = servos[index],

                        onValueChange = { value ->

                            servos[index] = value

                            val command = "S${index + 1}:${value.toInt()}"
                            sendData(command)
                        },

                        valueRange = if (index == 0) {
                            93f..120f
                        } else {
                            0f..180f
                        }
                    )

                    Text("${servos[index].toInt()}°")
                }
            }

            Text("Execution Mode", style = MaterialTheme.typography.titleMedium)

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text("Loop")

                Switch(
                    checked = loopMode,
                    onCheckedChange = { loopMode = it }
                )
            }

            if (!loopMode) {

                Text("Repeat: ${repeatCount.toInt()} times")

                Slider(
                    value = repeatCount,
                    onValueChange = { repeatCount = it },
                    valueRange = 1f..10f
                )
            }

            Spacer(modifier = Modifier.height(20.dp))


            Spacer(modifier = Modifier.height(20.dp))
            Text("Sequence:", style = MaterialTheme.typography.titleMedium)

            sequence.forEachIndexed { index, step ->

                Text(
                    text = "Move ${index + 1}: ${step.joinToString()}",
                    modifier = Modifier.padding(4.dp)
                )
            }



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = {
                    val pos = servos.map { it.toInt() }
                    sequence.add(pos)

                    scope.launch {
                        snackbarHostState.showSnackbar("Position saved")
                    }
                }) {
                    Text("Save")
                }


                Button(onClick = {

                    if (sequence.isEmpty()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No sequence saved")
                        }
                        return@Button
                    }

                    isRunning = true

                    scope.launch {

                        if (loopMode) {

                            //Loop mode
                            while (isRunning) {

                                for (step in sequence) {

                                    if (!isRunning) return@launch

                                    step.forEachIndexed { index, angle ->
                                        sendData("S${index + 1}:$angle")
                                    }

                                    delay(1500)
                                }
                            }

                        } else {

                            val times = repeatCount.toInt()

                            for (i in 0 until times) {

                                if (!isRunning) return@launch

                                for (step in sequence) {

                                    if (!isRunning) return@launch

                                    step.forEachIndexed { index, angle ->
                                        sendData("S${index + 1}:$angle")
                                    }

                                    delay(1500)
                                }
                            }
                        }

                        isRunning = false

                        snackbarHostState.showSnackbar("Sequence finished")

                    }

                }) {
                    Text("Run")
                }

                Button(onClick = {

                    isRunning = false

                    scope.launch {
                        snackbarHostState.showSnackbar("Stopped")
                    }

                }) {
                    Text("Stop")
                }

                Button(onClick = {


                    sequence.clear()


                    servos.indices.forEach {
                        servos[it] = 90f
                    }

                    //ESP32
                    servos.forEachIndexed { index, value ->
                        val command = "S${index + 1}:${value.toInt()}"
                        sendData(command)
                    }

                    scope.launch {
                        snackbarHostState.showSnackbar("Sequence cleared & reset position")
                    }

                }) {
                    Text("Reset")
                }

            }
        }
    }
}

fun processVoiceCommand(
    command: String,
    sendData: (String) -> Unit
) {

    val text = command.lowercase()

    println("VOICE COMMAND = $text")

    fun extractNumber(): Int {

        val regex = "\\d+".toRegex()
        val match = regex.find(text)

        return match?.value
            ?.toInt()
            ?.coerceIn(0, 180)
            ?: 90
    }

    when {

        text.contains("base") -> {

            val angle = extractNumber()

            println("MOVING BASE TO $angle")

            sendData("S5:$angle")
        }


        text.contains("elbow") -> {

            val angle = extractNumber()

            println("MOVING ELBOW TO $angle")

            sendData("S4:$angle")
        }


        text.contains("arm") -> {

            val angle = extractNumber()

            println("MOVING ARM TO $angle")

            sendData("S3:$angle")
        }


        text.contains("wrist") -> {

            val angle = extractNumber()

            println("MOVING WRIST TO $angle")

            sendData("S2:$angle")
        }


        text.contains("open") -> {

            println("OPENING GRIPPER")

            sendData("S1:120")
        }

        text.contains("close") -> {

            println("CLOSING GRIPPER")

            sendData("S1:93")
        }

        else -> {

            println("COMMAND NOT RECOGNIZED")
        }
    }
}

//Voice
@Composable
fun VoiceScreen(sendData: (String) -> Unit) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var recognizedText by remember { mutableStateOf("Press button and speak") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == android.app.Activity.RESULT_OK) {

            val data = result.data
            val results = data?.getStringArrayListExtra(
                android.speech.RecognizerIntent.EXTRA_RESULTS
            )

            val spokenText = results?.get(0)?.lowercase() ?: ""

            recognizedText = spokenText

            processVoiceCommand(spokenText, sendData)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "VOICE CONTROL",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {

            val intent = android.content.Intent(
                android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                android.speech.RecognizerIntent.EXTRA_LANGUAGE,
                "en-US"
            )

            speechLauncher.launch(intent)

        }) {
            Text("🎤 Speak")
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text("You said:", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = recognizedText,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}



data class DetectionBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

fun followObjectX(
    xCenter: Float,
    currentBase: Int
): Int {

    var newBase = currentBase

    val threshold = 0.08f

    if (xCenter < 0.5f - threshold) {

        newBase += 2

    }
    else if (xCenter > 0.5f + threshold) {

        newBase -= 2
    }

    return newBase.coerceIn(0, 180)
}

@Composable
fun VisionScreen(sendData: (String) -> Unit) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val interpreter = remember {
        Interpreter(loadModelFile(context))
    }

    var stableFrames by remember { mutableStateOf(0) }
    var isGrabbing by remember { mutableStateOf(false) }

    var bestScoreText by remember { mutableStateOf("0.0") }
    var detectedObject by remember {
        mutableStateOf("Unidentified Object")
    }

    val scope = rememberCoroutineScope()

    val imageAnalyzer = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    imageAnalyzer.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->

        try {

            println("FRAME ANALYZER RUNNING")

            val bitmap = imageProxyToBitmap(imageProxy)
            val resized = Bitmap.createScaledBitmap(bitmap, 416, 416, true)

            val input = bitmapToFloatBuffer(resized)

            val output = Array(1) {
                Array(300) { FloatArray(6) }
            }

            interpreter.run(input, output)

            var bestScore = 0f
            var best: FloatArray? = null
            var detectedClass = "Unidentified Object"

            for (i in 0 until 300) {

                val det = output[0][i]

                val x = det[0]
                val y = det[1]
                val boxWidth = det[2]
                val boxHeight = det[3]
                val confidence = det[4]
                val classId = det[5].toInt()

                if (confidence < 0.60f) continue


                if (boxWidth < 0.15f || boxHeight < 0.15f) continue


                if (boxWidth > 1.0f || boxHeight > 1.0f) continue


                if (classId !in 0..3) continue

                println(
                    "CONF=$confidence CLASS=$classId W=$boxWidth H=$boxHeight"
                )

                if (confidence > bestScore) {

                    bestScore = confidence
                    best = det

                    detectedClass = when (classId) {
                        0 -> "Scalpel"
                        1 -> "Forceps"
                        2 -> "Straight Scissors"
                        3 -> "Curved Scissors"
                        else -> "Unidentified Object"
                    }
                }
            }

            bestScoreText =
                "${(bestScore * 100).toInt()}%"
            println("BEST SCORE = $bestScore")
            println("CLASS = $detectedClass")

            if (bestScore > 0.85f) {

                stableFrames++

                if (stableFrames > 5) {
                    detectedObject = detectedClass
                }

            } else {

                stableFrames = 0
                detectedObject = "Unidentified Object"
            }

            println("DETECTED OBJECT = $detectedObject")
            println("BEST SCORE = $bestScore")



            if (stableFrames > 10 && !isGrabbing && best != null) {

                isGrabbing = true

                val xCenter = best[0]
                val boxWidth = best[2]

                val base = followObjectX(xCenter, 90)
                sendData("S5:$base")

                scope.launch {


                    sendData("S4:70")
                    delay(600)

                    sendData("S3:80")
                    delay(600)

                    sendData("S2:100")
                    delay(600)


                    val grip = when {
                        boxWidth < 0.25f -> 120
                        boxWidth < 0.5f -> 105
                        else -> 93
                    }

                    sendData("S1:$grip")
                    delay(800)


                    sendData("S2:90")
                    sendData("S3:90")
                    sendData("S4:90")

                    delay(1000)

                    isGrabbing = false
                    stableFrames = 0
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            imageProxy.close()
        }
    }

    val cameraProviderFuture = remember {
        ProcessCameraProvider.getInstance(context)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        AndroidView(
            factory = { ctx ->

                val previewView = PreviewView(ctx)

                cameraProviderFuture.addListener({

                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    cameraProvider.unbindAll()

                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalyzer
                    )

                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Score: $bestScoreText",
                color = Color.Red,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = detectedObject,
                color = Color.Green,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}


@Composable
fun Robot3DView() {

    Image(
        painter = painterResource(id = R.drawable.nuevo),
        contentDescription = "Robot Arm",
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    )
}
@Composable
fun BluetoothScreen(onDeviceSelected: (BluetoothDevice) -> Unit) {

    val context = LocalContext.current

    val bluetoothPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            println("BLUETOOTH PERMISSION = $granted")
        }

    val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

    val hasPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.BLUETOOTH_CONNECT
    ) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(Unit) {

        if (!hasPermission) {

            bluetoothPermissionLauncher.launch(
                Manifest.permission.BLUETOOTH_CONNECT
            )
        }
    }

    val devices = if (hasPermission) {
        bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    } else {
        emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {

        Text(
            "Select Device",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn {

            items(devices) { device ->

                Text(
                    text = device.name ?: "Unknown Device",

                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDeviceSelected(device)
                        }
                        .padding(12.dp)
                )
            }
        }
    }
}

fun loadModelFile(context: android.content.Context): MappedByteBuffer {

    val fileDescriptor = context.assets.openFd("objeto.tflite")

    val inputStream = FileInputStream(fileDescriptor.fileDescriptor)

    val fileChannel = inputStream.channel

    val startOffset = fileDescriptor.startOffset

    val declaredLength = fileDescriptor.declaredLength

    return fileChannel.map(
        FileChannel.MapMode.READ_ONLY,
        startOffset,
        declaredLength
    )
}



fun imageProxyToBitmap(image: ImageProxy): Bitmap {

    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)

    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(
        nv21,
        ImageFormat.NV21,
        image.width,
        image.height,
        null
    )

    val out = ByteArrayOutputStream()

    yuvImage.compressToJpeg(
        Rect(0, 0, image.width, image.height),
        100,
        out
    )

    val imageBytes = out.toByteArray()

    return android.graphics.BitmapFactory.decodeByteArray(
        imageBytes,
        0,
        imageBytes.size
    )
}
fun bitmapToFloatBuffer(bitmap: Bitmap): ByteBuffer {

    val inputBuffer = ByteBuffer.allocateDirect(1 * 416 * 416 * 3 * 4)
    inputBuffer.order(ByteOrder.nativeOrder())

    inputBuffer.rewind() // 🔥 CLAVE

    val pixels = IntArray(416 * 416)

    bitmap.getPixels(
        pixels,
        0,
        416,
        0,
        0,
        416,
        416
    )

    for (pixel in pixels) {
        val r = (pixel shr 16 and 0xFF) / 255f
        val g = (pixel shr 8 and 0xFF) / 255f
        val b = (pixel and 0xFF) / 255f

        inputBuffer.putFloat(r)
        inputBuffer.putFloat(g)
        inputBuffer.putFloat(b)
    }

    inputBuffer.rewind()

    return inputBuffer
}



fun rotateBitmapIfRequired(
    bitmap: Bitmap,
    photoPath: String
): Bitmap {

    val exif = ExifInterface(photoPath)

    val orientation = exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL
    )

    val matrix = Matrix()

    when (orientation) {

        ExifInterface.ORIENTATION_ROTATE_90 -> {
            matrix.postRotate(90f)
        }

        ExifInterface.ORIENTATION_ROTATE_180 -> {
            matrix.postRotate(180f)
        }

        ExifInterface.ORIENTATION_ROTATE_270 -> {
            matrix.postRotate(270f)
        }

        else -> return bitmap
    }

    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true
    )
}