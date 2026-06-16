package com.example.autismdetectionapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = true


        // Wait for 2 seconds and transition to MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, GetStarted::class.java)
            startActivity(intent)

            // Apply the transition animation
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)

            // Finish SplashActivity
            finish()
        }, 2500) // Delay for 2 seconds

        val imageView = findViewById<ImageView>(R.id.bg_img)
        val textView = findViewById<TextView>(R.id.text1)

        val animation = AnimationUtils.loadAnimation(this, R.anim.bottom_to_top)

        imageView.startAnimation(animation)
        textView.startAnimation(animation)
    }

}
