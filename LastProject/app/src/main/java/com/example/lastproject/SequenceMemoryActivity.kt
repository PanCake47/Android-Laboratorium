package com.example.lastproject

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import com.example.lastproject.databinding.ActivitySequenceMemoryBinding

class SequenceMemoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySequenceMemoryBinding

    private val tiles = mutableListOf<Button>()
    private val sequence = mutableListOf<Int>()

    private var level = 0
    private var userIndex = 0
    private var inputEnabled = false
    private var isShowingSequence = false
    private var isGameOver = false

    private val colorNormal = "#2D3748".toColorInt()
    private val colorHighlight = "#FFFFFF".toColorInt()
    private val colorWrong = "#FC8181".toColorInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySequenceMemoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGrid()

        binding.buttonStart.setOnClickListener {
            if (isGameOver || level == 0) {
                resetGame()
                startLevel()
            }
        }

        binding.buttonBack.setOnClickListener {
            finish()
        }
    }

    private fun setupGrid() {
        binding.gridLayout.removeAllViews()
        tiles.clear()

        val gridSize = binding.gridLayout.columnCount
        val tileSize = resources.displayMetrics.widthPixels / (gridSize + 2)

        repeat(gridSize * gridSize) { index ->
            val tile = Button(this).apply {
                text = ""
                setBackgroundColor(colorNormal)
                setOnClickListener { onTileClicked(index) }
            }

            val params = GridLayout.LayoutParams().apply {
                width = tileSize
                height = tileSize
                columnSpec = GridLayout.spec(index % gridSize, 1f)
                rowSpec = GridLayout.spec(index / gridSize, 1f)
                setGravity(Gravity.FILL)
            }
            tile.layoutParams = params
            tiles.add(tile)
            binding.gridLayout.addView(tile)
        }
    }

    private fun resetGame() {
        sequence.clear()
        level = 0
        userIndex = 0
        isGameOver = false
        inputEnabled = false
        isShowingSequence = false
        resetTileColors()
        binding.buttonStart.text = "Start"
        binding.buttonStart.visibility = View.VISIBLE
        binding.statusText.text = "Watch the sequence..."
        binding.levelText.text = "Level 0"
    }

    private fun startLevel() {
        level++
        sequence.add((0 until tiles.size).random())
        userIndex = 0
        inputEnabled = false
        isShowingSequence = true
        binding.buttonStart.visibility = View.GONE
        binding.levelText.text = "Level $level"
        binding.statusText.text = "Watch the sequence..."
        showSequence(0)
    }

    private fun showSequence(index: Int) {
        if (index >= sequence.size) {
            isShowingSequence = false
            inputEnabled = true
            binding.statusText.text = "Your turn!"
            return
        }

        val tileIndex = sequence[index]
        tiles[tileIndex].setBackgroundColor(colorHighlight)

        Handler(Looper.getMainLooper()).postDelayed({
            resetTileColors()
            Handler(Looper.getMainLooper()).postDelayed({
                showSequence(index + 1)
            }, 200)
        }, 600)
    }

    private fun onTileClicked(index: Int) {
        if (!inputEnabled || isShowingSequence) return

        if (index == sequence[userIndex]) {
            tiles[index].setBackgroundColor(colorHighlight)
            userIndex++

            Handler(Looper.getMainLooper()).postDelayed({
                resetTileColors()
                if (userIndex == sequence.size) {
                    Toast.makeText(this, "Level $level complete!", Toast.LENGTH_SHORT).show()
                    Handler(Looper.getMainLooper()).postDelayed({
                        startLevel()
                    }, 400)
                }
            }, 200)
        } else {
            endGame()
        }
    }

    private fun endGame() {
        isGameOver = true
        inputEnabled = false
        tiles[sequence[userIndex]].setBackgroundColor(colorWrong)
        binding.statusText.text = "Game Over"
        binding.levelText.text = "You reached level $level"
        binding.buttonStart.text = "Try Again"
        binding.buttonStart.visibility = View.VISIBLE
        Toast.makeText(this, "Game Over! Level $level", Toast.LENGTH_SHORT).show()
    }

    private fun resetTileColors() {
        tiles.forEach { tile ->
            tile.setBackgroundColor(colorNormal)
        }
    }
}
