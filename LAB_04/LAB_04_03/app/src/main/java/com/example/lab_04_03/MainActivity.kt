package com.example.lab_04_03

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lab_04_03.databinding.ActivityMainBinding
import pl.droidsonroids.gif.GifDrawable

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isAnimating = false

    private val diceDrawables = listOf(
        R.drawable.dice_1,
        R.drawable.dice_2,
        R.drawable.dice_3,
        R.drawable.dice_4,
        R.drawable.dice_5,
        R.drawable.dice_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonDice.setOnClickListener {
            if (isAnimating) return@setOnClickListener
            isAnimating = true

            val result = (1..6).random()

            binding.gifDice.setImageResource(R.drawable.dice_roll)
            binding.gifDice.visibility = View.VISIBLE
            (binding.gifDice.drawable as? GifDrawable)?.start()
            binding.diceResult.visibility = View.GONE
            binding.textDiceResult.text = ""

            Toast.makeText(this, "Rzuciles kostka!", Toast.LENGTH_SHORT).show()

            Handler(Looper.getMainLooper()).postDelayed({
                binding.gifDice.visibility = View.GONE
                binding.diceResult.visibility = View.VISIBLE
                binding.diceResult.setImageResource(diceDrawables[result - 1])
                binding.textDiceResult.text = "Wyrzuciles $result oczka!"
                Toast.makeText(this, "Wyrzuciles $result oczka!", Toast.LENGTH_SHORT).show()
                isAnimating = false
            }, 2000)
        }
    }
}