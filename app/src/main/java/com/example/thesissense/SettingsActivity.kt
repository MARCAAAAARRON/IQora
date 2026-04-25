package com.example.thesissense

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.thesissense.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // VIEW BINDING
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Inzagi AI related toggles
        binding.notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(
                this,
                if (isChecked) "Daily thesis tips enabled" else "Daily thesis tips disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.switchDetailedAnswers.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(
                this,
                if (isChecked) "Inzagi will give more detailed answers." else "Inzagi will keep answers shorter.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Focus / volume slider
        binding.volumeSlider.addOnChangeListener { _, value, _ ->
            Toast.makeText(
                this,
                "Inzagi voice volume: ${value.toInt()}%",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Writing workspace style
        val themes = listOf("Clean (default)", "High contrast", "Dark workspace")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, themes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.themeSelector.adapter = adapter

        binding.themeSelector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                Toast.makeText(
                    this@SettingsActivity,
                    "Theme Selected: ${themes[position]}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
