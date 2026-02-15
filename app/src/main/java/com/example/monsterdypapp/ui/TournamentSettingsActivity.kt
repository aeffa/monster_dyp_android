package com.example.monsterdypapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.monsterdypapp.R
import com.google.android.material.textfield.TextInputEditText

class TournamentSettingsActivity : AppCompatActivity() {

    private lateinit var teamSizeInput: TextInputEditText
    private lateinit var pointsWinInput: TextInputEditText
    private lateinit var pointsDrawInput: TextInputEditText
    private lateinit var nextButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tournament_settings)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        teamSizeInput = findViewById(R.id.team_size_input)
        pointsWinInput = findViewById(R.id.points_win_input)
        pointsDrawInput = findViewById(R.id.points_draw_input)
        nextButton = findViewById(R.id.next_button)

        nextButton.setOnClickListener {
            val teamSize = teamSizeInput.text.toString().toIntOrNull()
            val pointsForWin = pointsWinInput.text.toString().toIntOrNull()
            val pointsForDraw = pointsDrawInput.text.toString().toIntOrNull()

            if (teamSize == null || teamSize <= 0) {
                Toast.makeText(this, "Ungültige Teamgröße", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pointsForWin == null || pointsForWin < 0) {
                Toast.makeText(this, "Ungültige Punkte für Sieg", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pointsForDraw == null || pointsForDraw < 0) {
                Toast.makeText(this, "Ungültige Punkte für Unentschieden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, PlayerEntryActivity::class.java)
            intent.putExtra("teamSize", teamSize)
            intent.putExtra("pointsForWin", pointsForWin)
            intent.putExtra("pointsForDraw", pointsForDraw)
            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
