package com.example.autismdetectionapp

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

class GetStarted : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.get_started)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true

        val imageView = findViewById<ImageView>(R.id.bg_img)
        val textView = findViewById<TextView>(R.id.get_started)
        val textView1 = findViewById<TextView>(R.id.Apptext)

        // Load animations
        val animation = AnimationUtils.loadAnimation(this, R.anim.top_to_bottom)
        val animation1 = AnimationUtils.loadAnimation(this, R.anim.bottom_to_top)

        // Start animations
        imageView.startAnimation(animation)
        textView.startAnimation(animation)
        textView1.startAnimation(animation1)

        // Set click listener for the "Get Started" button
        textView.setOnClickListener {
            val intent = Intent(this, UploadImage::class.java)
            startActivity(intent)

            // Apply fade-in and fade-out animation for the transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

}
