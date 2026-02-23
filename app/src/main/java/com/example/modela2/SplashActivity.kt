package com.example.modela2
import android.os.Bundle
import android.os.Handler
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.modela2.databinding.ActivitySplashBinding
import android.view.animation.AlphaAnimation
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.delay
import android.content.Intent
import android.os.Looper

class SplashActivity: AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 2000 }
        val fadeIntext = AlphaAnimation(1f, 0f).apply {
            duration = 1000
            startOffset = 2000
        }
        binding.ivLogo.startAnimation(fadeIn)
        binding.ivTitle.startAnimation(fadeIntext)
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, SigninActivity::class.java)
            startActivity(intent)
            finish()
        },2500)

    }
}