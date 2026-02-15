package com.example.monsterdypapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.monsterdypapp.R

class TournamentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tournament)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        val startButton = findViewById<Button>(R.id.start_tournament_button)
        startButton.setOnClickListener {
            val intent = Intent(this, TournamentSettingsActivity::class.java)
            startActivity(intent)
        }
    }
}
