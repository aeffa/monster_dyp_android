package com.example.monsterdypapp.ui

import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.MenuItem
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.monsterdypapp.R

data class PlayerStats(
    val name: String,
    val gamesPlayed: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val points: Int,
    val goalDifference: Int
)

class StatsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val statsTable = findViewById<TableLayout>(R.id.stats_table)
        val monsterDyp = MatchesActivity.monsterDyp

        if (monsterDyp == null) {
            finish()
            return
        }

        val playerStatsList = (0 until monsterDyp.numPlayers).map {
            PlayerStats(
                name = monsterDyp.playerNames[it],
                gamesPlayed = monsterDyp.gamesPlayed[it],
                wins = monsterDyp.wins[it],
                draws = monsterDyp.draws[it],
                losses = monsterDyp.losses[it],
                points = monsterDyp.points[it],
                goalDifference = monsterDyp.pointsFor[it] - monsterDyp.pointsAgainst[it]
            )
        }

        val sortedPlayerStats = playerStatsList.sortedWith(
            compareByDescending<PlayerStats> { it.points }
                .thenByDescending { it.goalDifference }
                .thenByDescending { it.wins }
        )

        sortedPlayerStats.forEach { stats ->
            val row = TableRow(this)

            val playerName = TextView(this).apply {
                text = stats.name
                setPadding(8, 8, 8, 8)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }
            val gamesPlayed = TextView(this).apply {
                text = stats.gamesPlayed.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            val wins = TextView(this).apply {
                text = stats.wins.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            val draws = TextView(this).apply {
                text = stats.draws.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            val losses = TextView(this).apply {
                text = stats.losses.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            val goalDifference = TextView(this).apply {
                text = stats.goalDifference.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            val points = TextView(this).apply {
                text = stats.points.toString()
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }

            row.addView(playerName)
            row.addView(gamesPlayed)
            row.addView(wins)
            row.addView(draws)
            row.addView(losses)
            row.addView(goalDifference)
            row.addView(points)

            statsTable.addView(row)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
