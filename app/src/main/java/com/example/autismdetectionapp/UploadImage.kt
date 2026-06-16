package com.example.autismdetectionapp

import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.tflite.java.TfLite
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.*
import org.tensorflow.lite.InterpreterApi
import org.tensorflow.lite.InterpreterApi.Options.TfLiteRuntime
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class UploadImage : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var checkAutisticButton: TextView
    private lateinit var uploadButton: TextView
    private lateinit var uploadButton1: TextView

    private var interpreter: InterpreterApi? = null
    private var selectedBitmap: Bitmap? = null
    private var isTfLiteInitialized = false

    // Camera capture variables
    private var capturedImageUri: Uri? = null
    private val CAMERA_REQUEST_CODE = 101
    private val PERMISSION_REQUEST_CODE = 102
    private val GALLERY_REQUEST_CODE = 103

    companion object {
        private const val TAG = "UploadImage"
        private const val MODEL_NAME = "Inception_v3.tflite"
        private const val IMAGE_SIZE = 299

        // Age range for the model
        private const val MIN_AGE = 4
        private const val MAX_AGE = 14
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply edge-to-edge fix for Android 15+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.upload_image)

        // Handle system bars for all Android versions
        setupSystemBars()

        initViews()
        initTensorFlow()
        setupClickListeners()
    }

    private fun setupSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+
            window.setDecorFitsSystemWindows(false)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = true
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6-10
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true
        }

        // For older versions
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
    }

    private fun initViews() {
        imageView = findViewById(R.id.bg_img1)
        checkAutisticButton = findViewById(R.id.check_autistic)
        uploadButton = findViewById(R.id.upload_img)
        uploadButton1 = findViewById(R.id.upload_img1)

        checkAutisticButton.visibility = View.GONE
        uploadButton1.visibility = View.GONE
    }

    private fun initTensorFlow() {
        // Initialize TensorFlow Lite via Google Play Services
        TfLite.initialize(this)
            .addOnSuccessListener {
                Log.d(TAG, "TensorFlow Lite initialized successfully")
                isTfLiteInitialized = true
                loadModel()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to initialize TensorFlow Lite: ${e.message}")
                showErrorDialog("Failed to initialize AI model. Please check your internet connection and try again.")
            }
    }

    private fun loadModel() {
        try {
            val modelBuffer = loadModelFile(MODEL_NAME)

            val options = InterpreterApi.Options()
                .setRuntime(TfLiteRuntime.FROM_SYSTEM_ONLY)

            interpreter = InterpreterApi.create(modelBuffer, options)
            Log.d(TAG, "Model loaded successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Error loading model: ${e.message}")
            runOnUiThread {
                showErrorDialog("Failed to load AI model: ${e.message}")
            }
        }
    }

    private fun loadModelFile(modelName: String): MappedByteBuffer {
        val assetFileDescriptor = assets.openFd(modelName)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun setupClickListeners() {
        uploadButton.setOnClickListener {
            showImagePickerOptions()
        }

        uploadButton1.setOnClickListener {
            showImagePickerOptions()
        }

        checkAutisticButton.setOnClickListener {
            if (!isTfLiteInitialized || interpreter == null) {
                showErrorDialog("AI model is not ready. Please wait or restart the app.")
                return@setOnClickListener
            }

            selectedBitmap?.let { bitmap ->
                runModel(bitmap)
            } ?: showErrorDialog("Please upload a face image first.")
        }
    }

    private fun showImagePickerOptions() {
        val options = arrayOf("Take Photo", "Choose from Gallery")

        AlertDialog.Builder(this)
            .setTitle("Select Image")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> pickImageFromGallery()
                }
            }
            .show()
    }

    private fun checkCameraPermissionAndOpen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val permissions = mutableListOf<String>()

            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(android.Manifest.permission.CAMERA)
            }

            if (permissions.isNotEmpty()) {
                ActivityCompat.requestPermissions(
                    this,
                    permissions.toTypedArray(),
                    PERMISSION_REQUEST_CODE
                )
            } else {
                openCamera()
            }
        } else {
            openCamera()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                showErrorDialog("Camera permission is required to take photos")
            }
        }
    }

    private fun openCamera() {
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/AutismDetectionApp")
                }
            }

            capturedImageUri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            intent.putExtra(MediaStore.EXTRA_OUTPUT, capturedImageUri)

            if (intent.resolveActivity(packageManager) != null) {
                startActivityForResult(intent, CAMERA_REQUEST_CODE)
            } else {
                showErrorDialog("Camera not available")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening camera: ${e.message}")
            showErrorDialog("Failed to open camera: ${e.message}")
        }
    }

    private fun pickImageFromGallery() {
        // Use simple gallery picker without cropping to avoid UI issues
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, GALLERY_REQUEST_CODE)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            GALLERY_REQUEST_CODE -> {
                if (resultCode == RESULT_OK && data != null) {
                    val imageUri = data.data
                    if (imageUri != null) {
                        detectFace(imageUri)
                    }
                }
            }
            CAMERA_REQUEST_CODE -> {
                if (resultCode == RESULT_OK) {
                    capturedImageUri?.let { uri ->
                        detectFace(uri)
                    } ?: showErrorDialog("Failed to capture image")
                } else if (resultCode == RESULT_CANCELED) {
                    Toast.makeText(this, "Camera cancelled", Toast.LENGTH_SHORT).show()
                } else {
                    showErrorDialog("Failed to capture image")
                }
            }
        }
    }

    private fun detectFace(imageUri: Uri) {
        // Show loading
        showLoading(true)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Load and resize bitmap to avoid memory issues
                val bitmap = Glide.with(this@UploadImage)
                    .asBitmap()
                    .load(imageUri)
                    .submit()
                    .get()

                // Scale down if too large
                val scaledBitmap = if (bitmap.width > 1200 || bitmap.height > 1200) {
                    val scale = 1200f / maxOf(bitmap.width, bitmap.height)
                    val newWidth = (bitmap.width * scale).toInt()
                    val newHeight = (bitmap.height * scale).toInt()
                    Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
                } else {
                    bitmap
                }

                val image = InputImage.fromBitmap(scaledBitmap, 0)

                val detectorOptions = FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                    .build()

                val detector = FaceDetection.getClient(detectorOptions)

                detector.process(image)
                    .addOnSuccessListener { faces ->
                        showLoading(false)
                        if (faces.isNotEmpty()) {
                            // Show age verification dialog before processing
                            showAgeVerificationDialog(scaledBitmap, faces[0])
                        } else {
                            showErrorDialog("No face detected! Please upload a clear face image of a child.")
                        }
                    }
                    .addOnFailureListener { e ->
                        showLoading(false)
                        Log.e(TAG, "Face detection failed: ${e.message}")
                        showErrorDialog("Face detection failed. Please try again with a clearer image.")
                    }

            } catch (e: Exception) {
                Log.e(TAG, "Error processing image: ${e.message}")
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showErrorDialog("Failed to process the image. Please try again.")
                }
            }
        }
    }

    private fun showAgeVerificationDialog(bitmap: Bitmap, face: Face) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Age Verification Required")
                .setMessage("""
                    Our AI model is specifically trained to detect autism in children aged $MIN_AGE to $MAX_AGE years.
                    
                    Is the child in this image between $MIN_AGE and $MAX_AGE years old?
                    
                    Note: The model works best with children around 12 years old.
                    Results may be inaccurate for children outside this age range.
                """.trimIndent())
                .setPositiveButton("Yes, Continue") { _, _ ->
                    // User confirmed age is within range
                    processValidImage(bitmap, face)
                }
                .setNegativeButton("No, Try Again") { _, _ ->
                    // User says age is not in range, ask if they want to continue anyway
                    showAgeMismatchDialog(bitmap, face)
                }
                .setNeutralButton("Info") { _, _ ->
                    showModelInfoDialog()
                }
                .show()
        }
    }

    private fun showAgeMismatchDialog(bitmap: Bitmap, face: Face) {
        AlertDialog.Builder(this)
            .setTitle("Age Range Mismatch")
            .setMessage("""
                The child appears to be outside the $MIN_AGE-$MAX_AGE years age range.
                
                Our model was not trained on children outside this range, so predictions may be:
                • Less accurate
                • Unreliable
                • Potentially misleading
                
                Do you still want to continue with the analysis?
            """.trimIndent())
            .setPositiveButton("Continue Anyway") { _, _ ->
                // User wants to proceed despite age mismatch
                processValidImage(bitmap, face)
            }
            .setNegativeButton("Cancel") { _, _ ->
                // User cancelled, reset the selection
                resetImageSelection()
            }
            .show()
    }

    private fun showModelInfoDialog() {
        AlertDialog.Builder(this)
            .setTitle("About the Model")
            .setMessage("""
                Autism Detection Model Information:
                
                • Trained on children aged $MIN_AGE-$MAX_AGE years
                • Optimized for ages 10-14 years
                • Uses facial features analysis
                • Accuracy: Best results with clear, front-facing images
                • Limitations: May not work well with:
                  - Poor lighting
                  - Side profiles
                  - Children outside the training age range
                  - Images with multiple faces
                
                For best results:
                ✓ Use well-lit photos
                ✓ Child looking directly at camera
                ✓ Neutral expression
                ✓ Clear face visibility
            """.trimIndent())
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun processValidImage(bitmap: Bitmap, face: Face) {
        val croppedFace = cropFace(bitmap, face)
        selectedBitmap = Bitmap.createScaledBitmap(croppedFace, IMAGE_SIZE, IMAGE_SIZE, true)

        showImage(selectedBitmap!!)
        checkAutisticButton.visibility = View.VISIBLE
        uploadButton.visibility = View.GONE
        uploadButton1.visibility = View.VISIBLE

        // Show success message
        Toast.makeText(this, "Image ready for analysis", Toast.LENGTH_SHORT).show()
    }

    private fun resetImageSelection() {
        selectedBitmap = null
        uploadButton.visibility = View.VISIBLE
        uploadButton1.visibility = View.GONE
        checkAutisticButton.visibility = View.GONE
        imageView.setImageDrawable(null)
        imageView.setBackgroundColor(Color.LTGRAY)
    }

    private fun cropFace(bitmap: Bitmap, face: Face): Bitmap {
        val bounds = face.boundingBox
        // Add padding around the face (20% padding)
        val padding = (bounds.width() * 0.2).toInt()
        val x = (bounds.left - padding).coerceAtLeast(0)
        val y = (bounds.top - padding).coerceAtLeast(0)
        val width = (bounds.width() + padding * 2).coerceAtMost(bitmap.width - x)
        val height = (bounds.height() + padding * 2).coerceAtMost(bitmap.height - y)

        return Bitmap.createBitmap(bitmap, x, y, width, height)
    }

    private fun runModel(bitmap: Bitmap) {
        showLoading(true)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val input = preprocessImage(bitmap)
                val output = Array(1) { FloatArray(1) }

                // Run inference
                interpreter?.run(input, output)

                withContext(Dispatchers.Main) {
                    showLoading(false)

                    val prediction = output[0][0]
                    val resultText = if (prediction < 0.5f) "Autistic" else "Non-Autistic"
                    val confidence = if (prediction < 0.5f) {
                        ((1 - prediction) * 100).toInt()
                    } else {
                        (prediction * 100).toInt()
                    }

                    showResultDialog(resultText, confidence)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error running model: ${e.message}")
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showErrorDialog("Failed to analyze the image: ${e.message}")
                }
            }
        }
    }

    private fun preprocessImage(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
        val imgData = Array(1) { Array(IMAGE_SIZE) { Array(IMAGE_SIZE) { FloatArray(3) } } }

        for (y in 0 until IMAGE_SIZE) {
            for (x in 0 until IMAGE_SIZE) {
                val pixel = bitmap.getPixel(x, y)
                imgData[0][y][x][0] = Color.red(pixel) / 255.0f
                imgData[0][y][x][1] = Color.green(pixel) / 255.0f
                imgData[0][y][x][2] = Color.blue(pixel) / 255.0f
            }
        }

        return imgData
    }

    private fun showImage(bitmap: Bitmap) {
        runOnUiThread {
            Glide.with(this)
                .load(bitmap)
                .into(imageView)
        }
    }

    private fun showLoading(show: Boolean) {
        runOnUiThread {
            checkAutisticButton.isEnabled = !show
            uploadButton.isEnabled = !show
            uploadButton1.isEnabled = !show

            if (show) {
                checkAutisticButton.text = "Analyzing..."
            } else {
                checkAutisticButton.text = "Check Autistic"
            }
        }
    }

    private fun showErrorDialog(message: String) {
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun showResultDialog(result: String, confidence: Int) {
        AlertDialog.Builder(this)
            .setTitle("Prediction Result")
            .setMessage("The model predicts: $result\nConfidence: $confidence%")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up interpreter
        interpreter?.close()
        interpreter = null
    }
}