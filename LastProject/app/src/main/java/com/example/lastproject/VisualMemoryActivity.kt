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
import com.example.lastproject.databinding.ActivityVisualMemoryBinding
import kotlin.math.ceil
import kotlin.math.sqrt

class VisualMemoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVisualMemoryBinding

    private val tiles = mutableListOf<Button>()
    private val targetTiles = mutableSetOf<Int>()
    private val selectedTiles = mutableSetOf<Int>()

    private var level = 0
    private var gridSize = 3
    private var inputEnabled = false
    private var isGameOver = false

    private val colorNormal = "#2D3748".toColorInt()
    private val colorHighlight = "#FFFFFF".toColorInt()
    private val colorSelected = "#4299E1".toColorInt()
    private val colorCorrect = "#48BB78".toColorInt()
    private val colorWrong = "#FC8181".toColorInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVisualMemoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

    private fun resetGame() {
        level = 0
        gridSize = 3
        isGameOver = false
        inputEnabled = false
        targetTiles.clear()
        selectedTiles.clear()
        binding.buttonStart.text = "Start"
        binding.buttonStart.visibility = View.VISIBLE
        binding.statusText.text = "Memorize the highlighted tiles..."
        binding.levelText.text = "Level 0"
    }

    private fun startLevel() {
        level++
        targetTiles.clear()
        selectedTiles.clear()
        inputEnabled = false

        val tileCount = level + 2
        gridSize = ceil(sqrt(tileCount.toDouble())).toInt().coerceAtLeast(3)

        setupGrid()
        binding.buttonStart.visibility = View.GONE
        binding.levelText.text = "Level $level"
        binding.statusText.text = "Memorize the highlighted tiles..."

        while (targetTiles.size < tileCount) {
            targetTiles.add((0 until tiles.size).random())
        }

        showTargets()
    }

    private fun setupGrid() {
        binding.gridLayout.removeAllViews()
        tiles.clear()
        binding.gridLayout.columnCount = gridSize
        binding.gridLayout.rowCount = gridSize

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

    private fun showTargets() {
        targetTiles.forEach { index ->
            tiles[index].setBackgroundColor(colorHighlight)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            resetTileColors()
            inputEnabled = true
            binding.statusText.text = "Select the tiles you saw"
        }, 1200)
    }

    private fun onTileClicked(index: Int) {
        if (!inputEnabled || selectedTiles.contains(index)) return

        if (targetTiles.contains(index)) {
            selectedTiles.add(index)
            tiles[index].setBackgroundColor(colorSelected)

            if (selectedTiles.size == targetTiles.size) {
                inputEnabled = false
                Toast.makeText(this, "Level $level complete!", Toast.LENGTH_SHORT).show()
                Handler(Looper.getMainLooper()).postDelayed({
                    startLevel()
                }, 500)
            }
        } else {
            tiles[index].setBackgroundColor(colorWrong)
            endGame()
        }
    }

    private fun endGame() {
        isGameOver = true
        inputEnabled = false
        targetTiles.forEach { index ->
            if (!selectedTiles.contains(index)) {
                tiles[index].setBackgroundColor(colorCorrect)
            }
        }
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
