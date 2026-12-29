package com.fixo.gpt

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_splash)

        val logo = findViewById<ImageView>(R.id.splashLogo)
        val title = findViewById<TextView>(R.id.logoText)
        val sub = findViewById<TextView>(R.id.subText)

        logo.alpha = 0f
        logo.scaleX = 0.6f; logo.scaleY = 0.6f
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(900).setInterpolator(AccelerateDecelerateInterpolator()).start()

        title.alpha = 0f
        title.animate().alpha(1f).setStartDelay(400).setDuration(700).start()
        sub.alpha = 0f
        sub.animate().alpha(1f).setStartDelay(700).setDuration(600).start()

        Handler(Looper.getMainLooper()).postDelayed({
            try {
                startActivity(Intent(this, MainActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()
            } catch (_: Exception) {}
        }, 2000)
    }
}
