package com.example.lab_04_2

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lab_04_2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    // Stan każdej monety niezależnie
    private var showingObverse1 = true
    private var showingObverse2 = true
    private var isAnimating1 = false
    private var isAnimating2 = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.button.setOnClickListener {
            if (isAnimating1 && isAnimating2) return@setOnClickListener

            spinCoin(
                coinView = binding.losowanie,
                textView = binding.textView,
                isObverse = showingObverse1,
                onObverseChanged = { showingObverse1 = it },
                isAnimating = { isAnimating1 },
                setAnimating = { isAnimating1 = it }
            )

            spinCoin(
                coinView = binding.losowanie2,
                textView = binding.textView2,
                isObverse = showingObverse2,
                onObverseChanged = { showingObverse2 = it },
                isAnimating = { isAnimating2 },
                setAnimating = { isAnimating2 = it }
            )
        }
    }

    private fun spinCoin(
        coinView: View,
        textView: TextView,
        isObverse: Boolean,
        onObverseChanged: (Boolean) -> Unit,
        isAnimating: () -> Boolean,
        setAnimating: (Boolean) -> Unit
    ) {
        if (isAnimating()) return

        setAnimating(true)

        val result = (0..1).random()
        val totalHalfFlips = 6 + (0..3).random()
        val resultIsObverse = result == 0
        val landsCorrectly = (totalHalfFlips % 2 == 0) == (isObverse == resultIsObverse)
        val adjustedFlips = if (landsCorrectly) totalHalfFlips else totalHalfFlips + 1

        var currentObverse = isObverse
        var flipsLeft = adjustedFlips

        fun swapSide() {
            currentObverse = !currentObverse
            onObverseChanged(currentObverse)
            coinView.setBackgroundResource(
                if (currentObverse) R.drawable.orzel else R.drawable.reszka
            )
        }

        fun halfFlip(onDone: () -> Unit) {
            val toEdge = ObjectAnimator.ofFloat(coinView, "rotationX", 0f, 90f).apply {
                duration = 80
            }
            val fromEdge = ObjectAnimator.ofFloat(coinView, "rotationX", -90f, 0f).apply {
                duration = 80
            }

            toEdge.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    swapSide()
                    fromEdge.start()
                }
            })
            fromEdge.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    coinView.rotationX = 0f
                    onDone()
                }
            })

            toEdge.start()
        }

        fun runNextFlip() {
            if (flipsLeft == 0) {
                textView.text = if (currentObverse) "ORZEŁ" else "RESZKA"
                setAnimating(false)

                if (!isAnimating1 && !isAnimating2) {
                    Toast.makeText(
                        this,
                        "WYNIK: ${binding.textView.text} | ${binding.textView2.text}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return
            }
            flipsLeft--
            halfFlip { runNextFlip() }
        }

        runNextFlip()
    }
}