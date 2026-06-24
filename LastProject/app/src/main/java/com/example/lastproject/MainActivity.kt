package com.example.lastproject

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lastproject.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonSequenceMemory.setOnClickListener {
            val intent = Intent(this@MainActivity, SequenceMemoryActivity::class.java)
            startActivity(intent)
        }

        binding.buttonVisualMemory.setOnClickListener {
            val intent = Intent(this@MainActivity, VisualMemoryActivity::class.java)
            startActivity(intent)
        }

        binding.buttonReactionTime.setOnClickListener {
            val intent = Intent(this@MainActivity, ReactionTimeActivity::class.java)
            startActivity(intent)
        }
    }
}
