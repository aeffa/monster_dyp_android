package com.example.monsterdypapp.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ListView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.monsterdypapp.R
import com.example.monsterdypapp.logic.MonsterDyp
import com.example.monsterdypapp.logic.defaultScoringFunction

class MatchesActivity : AppCompatActivity() {

    private lateinit var matchesListView: ListView
    private lateinit var nextRoundButton: Button
    private lateinit var statsButton: Button

    private lateinit var adapter: MatchesAdapter
    private val matchesData = mutableListOf<MatchDisplayData>()
    companion object {
        var monsterDyp: MonsterDyp? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_matches)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        matchesListView = findViewById(R.id.matches_list)
        nextRoundButton = findViewById(R.id.next_round_button)
        statsButton = findViewById(R.id.stats_button)

        adapter = MatchesAdapter(this, matchesData)
        matchesListView.adapter = adapter

        val playerNames = intent.getStringArrayListExtra("playerNames")
        val teamSize = intent.getIntExtra("teamSize", 2)
        val pointsForWin = intent.getIntExtra("pointsForWin", 2)
        val pointsForDraw = intent.getIntExtra("pointsForDraw", 1)

        if (monsterDyp == null) {
            if (playerNames == null) {
                finish()
                return
            }
            monsterDyp = MonsterDyp(
                playerNames = playerNames,
                scoringFunction = ::defaultScoringFunction,
                sfParams = mapOf("alpha" to 1.5, "beta" to 0.5, "gamma" to 2.0, "lam" to 0.3),
                teamSize = teamSize,
                pointsForWin = pointsForWin,
                pointsForDraw = pointsForDraw
            )
            generateNewRound()
        } else {
            restoreMatchDisplay()
        }

        nextRoundButton.setOnClickListener {
            hideKeyboard()
            recalculateStats()
            generateNewRound()
        }

        statsButton.setOnClickListener {
            hideKeyboard()
            recalculateStats()
            val intent = Intent(this, StatsActivity::class.java)
            startActivity(intent)
        }

        // Intercept back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showEndTournamentDialog()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.matches_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_end_tournament -> {
                showEndTournamentDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showEndTournamentDialog() {
        AlertDialog.Builder(this)
            .setTitle("Turnier beenden?")
            .setMessage("Möchtest du das aktuelle Turnier wirklich beenden? Alle Daten gehen verloren.")
            .setPositiveButton("Ja") { _, _ -> endTournament() }
            .setNegativeButton("Nein", null)
            .show()
    }

    private fun endTournament() {
        monsterDyp = null
        val intent = Intent(this, TournamentActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
            view.clearFocus()
        }
    }

    private fun recalculateStats() {
        val md = monsterDyp ?: return
        md.resetStats()
        matchesData.forEachIndexed { index, matchData ->
            val score1 = matchData.team1Score.toIntOrNull()
            val score2 = matchData.team2Score.toIntOrNull()
            if (score1 != null && score2 != null) {
                if (index < md.allMatches.size) {
                    md.recordResult(md.allMatches[index], score1, score2)
                }
            }
        }
    }
    
    private fun generateNewRound() {
        val md = monsterDyp ?: return
        val newMatches = md.generateRound()
        val newMatchesData = newMatches.map { match ->
            MatchDisplayData(
                team1Players = match[0].map { md.playerNames[it] },
                team2Players = match[1].map { md.playerNames[it] }
            )
        }
        matchesData.addAll(newMatchesData)
        adapter.notifyDataSetChanged()
        matchesListView.smoothScrollToPosition(matchesData.size - 1)
    }

    private fun restoreMatchDisplay() {
        val md = monsterDyp ?: return
        if (matchesData.size < md.allMatches.size) {
             val storedScores = matchesData.toList()
             matchesData.clear()
             md.allMatches.forEachIndexed { index, match ->
                 matchesData.add(
                     MatchDisplayData(
                         team1Players = match[0].map { md.playerNames[it] },
                         team2Players = match[1].map { md.playerNames[it] },
                         team1Score = storedScores.getOrNull(index)?.team1Score ?: "",
                         team2Score = storedScores.getOrNull(index)?.team2Score ?: ""
                     )
                 )
             }
        }
        adapter.notifyDataSetChanged()
    }
}
