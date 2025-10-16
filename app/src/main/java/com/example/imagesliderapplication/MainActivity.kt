package com.example.imagesliderapplication

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AlphaAnimation
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.imagesliderapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val imageList = arrayOf(
        R.drawable.uog,
        R.drawable.ferris_wheel,
        R.drawable.cake,
        R.drawable.flower,
        R.drawable.tree,
    )
    private var currentIndex = 0
    private var isFullscreen = false
    private var wasSlideshowRunningBeforeFullscreen = true

    // Slideshow
    private val handler = Handler(Looper.getMainLooper())
    private var isSlideshowRunning = true
    private val slideDelay = 3000L // 3 seconds

    private val slideRunnable = object : Runnable {
        override fun run() {
            if (isSlideshowRunning) {
                if (currentIndex < imageList.size - 1) {
                    currentIndex++
                } else {
                    currentIndex = 0
                }
                changeImage()
            }
            handler.postDelayed(this, slideDelay)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.imageView.setImageResource(imageList[currentIndex])
        updateCounter()
        updateButtonState()
        updateSlideshowButtonColor()

        binding.btnNext.setOnClickListener {
            if (currentIndex < imageList.size - 1) {
                currentIndex++
                changeImage()
            }
        }

        binding.btnPrev.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                changeImage()
            }
        }

        handler.postDelayed(slideRunnable, slideDelay)

        binding.btnToggleSlideshow.setOnClickListener {
            isSlideshowRunning = !isSlideshowRunning
            binding.btnToggleSlideshow.text = if (isSlideshowRunning) {
                "Pause Slideshow"
            } else {
                "Resume Slideshow"
            }
            updateSlideshowButtonColor()
        }

        binding.imageView.setOnClickListener {
            toggleFullscreen()
        }

        binding.btnCloseFullscreen.setOnClickListener {
            toggleFullscreen()
        }
    }

    private fun changeImage() {
        val fade = AlphaAnimation(0f, 1f)
        fade.duration = 400
        binding.imageView.startAnimation(fade)

        binding.imageView.setImageResource(imageList[currentIndex])
        updateCounter()
        updateButtonState()
    }

    private fun updateCounter() {
        binding.imageCounter.text = "${currentIndex + 1} / ${imageList.size}"
    }

    private fun updateButtonState() {
        binding.btnPrev.isEnabled = currentIndex != 0
        binding.btnNext.isEnabled = currentIndex != imageList.size - 1

        binding.btnPrev.alpha = if (binding.btnPrev.isEnabled) 1f else 0.5f
        binding.btnNext.alpha = if (binding.btnNext.isEnabled) 1f else 0.5f
    }

    // Update button color
    private fun updateSlideshowButtonColor() {
        if (isSlideshowRunning) {
            // Red when slideshow is running (pause)
            binding.btnToggleSlideshow.setBackgroundColor(Color.parseColor("#F44336"))
            binding.btnToggleSlideshow.setTextColor(Color.WHITE)
        } else {
            // Green when paused (resume)
            binding.btnToggleSlideshow.setBackgroundColor(Color.parseColor("#4CAF50"))
            binding.btnToggleSlideshow.setTextColor(Color.WHITE)
        }
    }

    private fun toggleFullscreen() {
        isFullscreen = !isFullscreen

        if (isFullscreen) {
            // Remember slideshow state and pause
            wasSlideshowRunningBeforeFullscreen = isSlideshowRunning
            isSlideshowRunning = false
            binding.btnToggleSlideshow.text = "Resume Slideshow"
            updateSlideshowButtonColor()

            // Enter fullscreen mode
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )

            // Remove padding and margin for full image view
            binding.root.setPadding(0, 0, 0, 0)
            val params = binding.imageCard.layoutParams as ConstraintLayout.LayoutParams
            params.height = ConstraintLayout.LayoutParams.MATCH_PARENT
            params.width = ConstraintLayout.LayoutParams.MATCH_PARENT
            params.topMargin = 0
            params.bottomMargin = 0
            params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            binding.imageCard.layoutParams = params

            // Remove corner radius when fullscreen
            binding.imageCard.radius = 0f

            // Hide other UI
            binding.titleText.visibility = View.GONE
            binding.buttonLayout.visibility = View.GONE
            binding.imageCounter.visibility = View.GONE
            binding.btnToggleSlideshow.visibility = View.GONE
            binding.btnCloseFullscreen.visibility = View.VISIBLE

        } else {
            // Exit fullscreen mode
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE

            // Restore padding and image size
            binding.root.setPadding(
                (24 * resources.displayMetrics.density).toInt(),
                (24 * resources.displayMetrics.density).toInt(),
                (24 * resources.displayMetrics.density).toInt(),
                (24 * resources.displayMetrics.density).toInt()
            )

            val params = binding.imageCard.layoutParams as ConstraintLayout.LayoutParams
            params.height = (350 * resources.displayMetrics.density).toInt()
            params.width = ConstraintLayout.LayoutParams.MATCH_PARENT
            params.topMargin = (40 * resources.displayMetrics.density).toInt()
            binding.imageCard.layoutParams = params

            // Restore corner radius after exiting fullscreen
            binding.imageCard.radius = 20 * resources.displayMetrics.density

            // Show other UI
            binding.titleText.visibility = View.VISIBLE
            binding.buttonLayout.visibility = View.VISIBLE
            binding.imageCounter.visibility = View.VISIBLE
            binding.btnToggleSlideshow.visibility = View.VISIBLE
            binding.btnCloseFullscreen.visibility = View.GONE

            // Resume slideshow if it was running before fullscreen
            if (wasSlideshowRunningBeforeFullscreen) {
                isSlideshowRunning = true
                binding.btnToggleSlideshow.text = "Pause Slideshow"
            }
            updateSlideshowButtonColor()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(slideRunnable)
    }
}