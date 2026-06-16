//package com.example.autismdetectionapp
//
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.os.Bundle
//import android.util.Log
//import android.widget.ImageView
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import java.io.ByteArrayInputStream
//import kotlin.math.roundToInt
//
//class ImageDisplayActivity : AppCompatActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.check_autistic)
//
//        val displayedImage = findViewById<ImageView>(R.id.displayed_image)
//        val checkAutisticButton = findViewById<TextView>(R.id.check_autistic_button)
//        val homeButton = findViewById<TextView>(R.id.home_button)
//
//        // Retrieve and display the image
//        val imageByteArray = intent.getByteArrayExtra("uploaded_image")
//        if (imageByteArray != null) {
//            try {
//                val bitmap = decodeAndScaleBitmap(imageByteArray, 1000, 1000)
//                displayedImage.setImageBitmap(bitmap) // Set image on ImageView
//            } catch (e: OutOfMemoryError) {
//                handleOutOfMemoryError("Image is too large to display. Please try again with a smaller image.")
//            } catch (e: Exception) {
//                handleImageError("Error displaying image. Please try again.", e)
//            }
//        } else {
//            showError("No image data received.")
//        }
//
//        // Set up button listeners
//        checkAutisticButton.setOnClickListener { detectAutism(imageByteArray) }
//        homeButton.setOnClickListener { navigateToHome() }
//    }
//
//    // Decode and scale the bitmap to avoid memory issues
//    private fun decodeAndScaleBitmap(imageByteArray: ByteArray, maxWidth: Int, maxHeight: Int): Bitmap {
//        val options = BitmapFactory.Options().apply {
//            inJustDecodeBounds = true
//        }
//
//        ByteArrayInputStream(imageByteArray).use {
//            BitmapFactory.decodeStream(it, null, options)
//        }
//
//        options.inSampleSize = calculateInSampleSize(options, maxWidth, maxHeight)
//        options.inJustDecodeBounds = false
//
//        return ByteArrayInputStream(imageByteArray).use {
//            BitmapFactory.decodeStream(it, null, options) ?: throw IllegalArgumentException("Failed to decode bitmap.")
//        }
//    }
//
//    // Calculate an appropriate inSampleSize for scaling the image
//    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
//        val (height, width) = options.run { outHeight to outWidth }
//        var inSampleSize = 1
//
//        if (height > reqHeight || width > reqWidth) {
//            val heightRatio = (height.toFloat() / reqHeight).roundToInt()
//            val widthRatio = (width.toFloat() / reqWidth).roundToInt()
//            inSampleSize = minOf(heightRatio, widthRatio)
//        }
//
//        return inSampleSize
//    }
//
//    // Autism detection logic placeholder
//    private fun detectAutism(imageByteArray: ByteArray?) {
//        if (imageByteArray == null) {
//            showError("No image data available for detection.")
//            return
//        }
//
//        // Placeholder logic: Replace with actual detection logic in the future
//        androidx.appcompat.app.AlertDialog.Builder(this)
//            .setTitle("Detection Result")
//            .setMessage("Autism detection logic will be implemented here. Please implement it in future iterations.")
//            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
//            .show()
//    }
//
//    // Navigate back to the UploadImage activity
//    private fun navigateToHome() {
//        Intent(this, UploadImage::class.java).apply {
//            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//            startActivity(this)
//        }
//        finish()
//    }
//
//    // Helper function to handle OutOfMemoryError
//    private fun handleOutOfMemoryError(message: String) {
//        Log.e("ImageDisplayActivity", message)
//        showError(message)
//    }
//
//    // Helper function to handle general image errors
//    private fun handleImageError(message: String, exception: Exception) {
//        Log.e("ImageDisplayActivity", "$message: ${exception.message}")
//        showError(message)
//    }
//
//    // Helper function to show an error message
//    private fun showError(message: String) {
//        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
//    }
//}
