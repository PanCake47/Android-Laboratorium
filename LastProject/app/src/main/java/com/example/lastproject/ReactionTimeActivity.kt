package com.example.lastproject

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import com.example.lastproject.databinding.ActivityReactionTimeBinding

class ReactionTimeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReactionTimeBinding

    private var gameState = "idle"
    private var readyTime = 0L

    private val colorIdle = "#1A1A2E".toColorInt()
    private val colorWait = "#C0392B".toColorInt()
    private val colorGo = "#27AE60".toColorInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReactionTimeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showIdle()

        binding.reactionRoot.setOnClickListener {
            onScreenTapped()
        }

        binding.buttonBack.setOnClickListener {
            finish()
        }
    }

    private fun onScreenTapped() {
        when (gameState) {
            "idle", "result", "tooSoon" -> startWaiting()
            "waiting" -> showTooSoon()
            "ready" -> showResult(System.currentTimeMillis() - readyTime)
        }
    }

    private fun showIdle() {
        gameState = "idle"
        binding.reactionRoot.setBackgroundColor(colorIdle)
        binding.instructionText.setTextColor("#F7FAFC".toColorInt())
        binding.instructionText.text = "Click anywhere to start"
        binding.resultText.visibility = View.GONE
    }

    private fun startWaiting() {
        gameState = "waiting"
        binding.reactionRoot.setBackgroundColor(colorWait)
        binding.instructionText.setTextColor("#FFFFFF".toColorInt())
        binding.instructionText.text = "Wait for green..."
        binding.resultText.visibility = View.GONE

        val delay = (2000..5500).random().toLong()
        Handler(Looper.getMainLooper()).postDelayed({
            if (gameState == "waiting") {
                showReady()
            }
        }, delay)
    }

    private fun showReady() {
        gameState = "ready"
        readyTime = System.currentTimeMillis()
        binding.reactionRoot.setBackgroundColor(colorGo)
        binding.instructionText.text = "Click!"
    }

    private fun showTooSoon() {
        gameState = "tooSoon"
        binding.reactionRoot.setBackgroundColor(colorWait)
        binding.instructionText.text = "Too soon! Click to try again."
        binding.resultText.visibility = View.GONE
        Toast.makeText(this, "Too soon!", Toast.LENGTH_SHORT).show()
    }

    private fun showResult(reactionMs: Long) {
        gameState = "result"
        binding.reactionRoot.setBackgroundColor(colorIdle)
        binding.instructionText.setTextColor("#F7FAFC".toColorInt())
        binding.instructionText.text = "Click to try again"
        binding.resultText.visibility = View.VISIBLE
        binding.resultText.text = "$reactionMs ms"
        Toast.makeText(this, "Reaction time: $reactionMs ms", Toast.LENGTH_SHORT).show()
    }
}
