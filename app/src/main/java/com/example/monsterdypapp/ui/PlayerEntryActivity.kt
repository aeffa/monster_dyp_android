package com.example.monsterdypapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.monsterdypapp.R

class PlayerEntryActivity : AppCompatActivity() {

    private lateinit var playerNameInput: EditText
    private lateinit var addPlayerButton: Button
    private lateinit var playerListView: ListView
    private lateinit var startMatchesButton: Button

    private val playerNames = ArrayList<String>()
    private lateinit var adapter: PlayerAdapter
    private var teamSize: Int = 2
    private var pointsForWin: Int = 2
    private var pointsForDraw: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player_entry)

        teamSize = intent.getIntExtra("teamSize", 2)
        pointsForWin = intent.getIntExtra("pointsForWin", 2)
        pointsForDraw = intent.getIntExtra("pointsForDraw", 1)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        playerNameInput = findViewById(R.id.player_name_input)
        addPlayerButton = findViewById(R.id.add_player_button)
        playerListView = findViewById(R.id.player_list)
        startMatchesButton = findViewById(R.id.start_matches_button)

        adapter = PlayerAdapter(this, playerNames) { playerToDelete ->
            playerNames.remove(playerToDelete)
            adapter.notifyDataSetChanged()
        }
        playerListView.adapter = adapter

        addPlayerButton.setOnClickListener {
            val playerName = playerNameInput.text.toString().trim()
            if (playerName.isNotBlank()) {
                if (!playerNames.contains(playerName)) {
                    playerNames.add(playerName)
                    adapter.notifyDataSetChanged()
                    playerNameInput.text.clear()
                } else {
                    Toast.makeText(this, "Spieler bereits vorhanden", Toast.LENGTH_SHORT).show()
                }
            }
        }

        startMatchesButton.setOnClickListener {
            if (playerNames.size < teamSize * 2) {
                Toast.makeText(this, "Mindestens ${teamSize * 2} Spieler erforderlich", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            MatchesActivity.monsterDyp = null
            val intent = Intent(this, MatchesActivity::class.java)
            intent.putStringArrayListExtra("playerNames", playerNames)
            intent.putExtra("teamSize", teamSize)
            intent.putExtra("pointsForWin", pointsForWin)
            intent.putExtra("pointsForDraw", pointsForDraw)
            startActivity(intent)
        }
    }
}
