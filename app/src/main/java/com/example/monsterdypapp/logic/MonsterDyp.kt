package com.example.monsterdypapp.logic

import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

typealias ScoringFunction = (
    partnerMatrix: Array<IntArray>,
    opponentMatrix: Array<IntArray>,
    gamesPlayed: IntArray,
    alpha: Double,
    beta: Double,
    gamma: Double,
    lambda: Double
) -> Double

class MonsterDyp(
    val playerNames: List<String>,
    val scoringFunction: ScoringFunction,
    val sfParams: Map<String, Double>,
    val teamSize: Int,
    val pointsForWin: Int,
    val pointsForDraw: Int,
    val numRestarts: Int = 500
) {
    val numPlayers: Int = playerNames.size
    var partnerMatrix: Array<IntArray> = Array(numPlayers) { IntArray(numPlayers) }
    var opponentMatrix: Array<IntArray> = Array(numPlayers) { IntArray(numPlayers) }
    var gamesPlayed: IntArray = IntArray(numPlayers)
    val wins = IntArray(numPlayers)
    val losses = IntArray(numPlayers)
    val draws = IntArray(numPlayers)
    val points = IntArray(numPlayers)
    val pointsFor = IntArray(numPlayers)
    val pointsAgainst = IntArray(numPlayers)
    var rest: List<Int>? = null
    var lastIterScore: Double = 0.0
    private val rng = Random.Default

    val allMatches = mutableListOf<Array<IntArray>>()

    fun generateRound(): Array<Array<IntArray>> {
        val perm = getNextPermutation()
        val newMatchesInRound = getMatches(perm)
        
        newMatchesInRound.forEach { match ->
            allMatches.add(match)
        }

        val flatMatches = newMatchesInRound.flatMap { it.flatMap { it.toList() } }.toIntArray()
        flatMatches.forEach { gamesPlayed[it]++ }
        if (teamSize > 1) {
            partnerMatrix = updatePartnerMatrix(partnerMatrix.deepCopy(), newMatchesInRound)
        }
        opponentMatrix = updateOpponentMatrix(opponentMatrix.deepCopy(), newMatchesInRound)
        lastIterScore = calcScore()
        return newMatchesInRound
    }

    fun resetStats() {
        wins.fill(0)
        losses.fill(0)
        draws.fill(0)
        points.fill(0)
        pointsFor.fill(0)
        pointsAgainst.fill(0)
    }

    fun recordResult(match: Array<IntArray>, score1: Int, score2: Int) {
        val team1 = match[0]
        val team2 = match[1]

        team1.forEach { playerIndex ->
            pointsFor[playerIndex] += score1
            pointsAgainst[playerIndex] += score2
        }
        team2.forEach { playerIndex ->
            pointsFor[playerIndex] += score2
            pointsAgainst[playerIndex] += score1
        }

        when {
            score1 > score2 -> {
                team1.forEach { playerIndex -> 
                    wins[playerIndex]++
                    points[playerIndex] += pointsForWin
                }
                team2.forEach { playerIndex -> losses[playerIndex]++ }
            }
            score2 > score1 -> {
                team2.forEach { playerIndex -> 
                    wins[playerIndex]++
                    points[playerIndex] += pointsForWin
                }
                team1.forEach { playerIndex -> losses[playerIndex]++ }
            }
            else -> { // Draw
                team1.forEach { playerIndex -> 
                    draws[playerIndex]++
                    points[playerIndex] += pointsForDraw
                }
                team2.forEach { playerIndex -> 
                    draws[playerIndex]++
                    points[playerIndex] += pointsForDraw
                }
            }
        }
    }

    private fun getNextPermutation(): IntArray {
        var bestPerm: IntArray? = null
        var bestScore = Double.POSITIVE_INFINITY
        
        for (i in 0 until numRestarts) {
            val perm = (0 until numPlayers).shuffled(rng).toIntArray()

            if (partnerMatrix.isAllSameValue() && opponentMatrix.isAllSameValue()) {
                return perm
            }

            val matches = getMatches(perm)
            val M_partner = updatePartnerMatrix(partnerMatrix.deepCopy(), matches)
            val M_opponent = updateOpponentMatrix(opponentMatrix.deepCopy(), matches)
            val currentGamesPlayed = gamesPlayed.copyOf()
            matches.flatMap { it.flatMap { it.toList() } }.forEach { currentGamesPlayed[it]++ }
            
            val score = scoringFunction(
                M_partner,
                M_opponent,
                currentGamesPlayed,
                sfParams["alpha"] ?: 1.5,
                sfParams["beta"] ?: 0.5,
                sfParams["gamma"] ?: 2.0,
                sfParams["lam"] ?: 0.3
            )

            if (score < bestScore) {
                bestScore = score
                bestPerm = perm
            }
        }
        return bestPerm ?: (0 until numPlayers).shuffled(rng).toIntArray()
    }
    
    private fun calcScore(): Double {
        return scoringFunction(
            partnerMatrix,
            opponentMatrix,
            gamesPlayed,
            sfParams["alpha"] ?: 1.5,
            sfParams["beta"] ?: 0.5,
            sfParams["gamma"] ?: 2.0,
            sfParams["lam"] ?: 0.3
        )
    }

    private fun getMatches(perm: IntArray): Array<Array<IntArray>> {
        val restCount = numPlayers % (teamSize * 2)
        var playersForMatches = perm
        if (restCount != 0) {
            rest = perm.takeLast(restCount)
            playersForMatches = perm.dropLast(restCount).toIntArray()
        }
        return playersForMatches.asList().chunked(teamSize).chunked(2).map { 
            arrayOf(it[0].toIntArray(), it[1].toIntArray()) 
        }.toTypedArray()
    }

    private fun updatePartnerMatrix(matrix: Array<IntArray>, matches: Array<Array<IntArray>>): Array<IntArray> {
        matches.forEach { match ->
            val team1 = match[0]
            val team2 = match[1]

            for (i in team1.indices) {
                for (j in team1.indices) {
                    if (i != j) {
                        matrix[team1[i]][team1[j]]++
                    }
                }
            }
            for (i in team2.indices) {
                for (j in team2.indices) {
                    if (i != j) {
                        matrix[team2[i]][team2[j]]++
                    }
                }
            }
        }
        return matrix
    }

    private fun updateOpponentMatrix(matrix: Array<IntArray>, matches: Array<Array<IntArray>>): Array<IntArray> {
        matches.forEach { match ->
            val teamA = match[0]
            val teamB = match[1]
            for (p1 in teamA) {
                for (p2 in teamB) {
                    matrix[p1][p2]++
                    matrix[p2][p1]++
                }
            }
        }
        return matrix
    }
}

fun defaultScoringFunction(
    partnerMatrix: Array<IntArray>,
    opponentMatrix: Array<IntArray>,
    gamesPlayed: IntArray,
    alpha: Double = 1.5,
    beta: Double = 0.5,
    gamma: Double = 2.0,
    lambda: Double = 0.3
): Double {
    // Remove identity values before calculation
    val partnerScores = mutableListOf<Int>()
    val opponentScores = mutableListOf<Int>()
    for (i in partnerMatrix.indices) {
        for (j in partnerMatrix[i].indices) {
            if (i != j) {
                partnerScores.add(partnerMatrix[i][j])
                opponentScores.add(opponentMatrix[i][j])
            }
        }
    }

    val pStd = 1 + partnerScores.std()
    val oStd = 1 + opponentScores.std()
    val gStd = 1 + gamesPlayed.std()

    val pRange = (partnerScores.maxOrNull() ?: 0) - (partnerScores.minOrNull() ?: 0)
    val oRange = (opponentScores.maxOrNull() ?: 0) - (opponentScores.minOrNull() ?: 0)
    val gRange = (gamesPlayed.maxOrNull() ?: 0) - (gamesPlayed.minOrNull() ?: 0)

    val pExp = exp(lambda * pRange)
    val oExp = exp(lambda * oRange)
    val gExp = exp(2 * lambda * gRange)

    val partnerScore = pStd + pExp
    val opponentScore = oStd + oExp
    val gamesPlayedScore = gExp + gStd

    return alpha * partnerScore + beta * opponentScore + gamma * gamesPlayedScore
}

fun Array<IntArray>.deepCopy() = Array(size) { get(it).clone() }
fun Array<IntArray>.isAllSameValue(): Boolean {
    if (isEmpty() || this[0].isEmpty()) return true
    val first = this[0][0]
    return all { row -> row.all { it == first } }
}

fun Collection<Int>.std(): Double {
    if (this.isEmpty()) return 0.0
    val mean = this.average()
    return sqrt(this.map { (it - mean).pow(2) }.average())
}

fun IntArray.std(): Double {
    if (isEmpty()) return 0.0
    val mean = average()
    return sqrt(map { (it - mean).pow(2) }.average())
}

fun Array<IntArray>.maxOrNull(): Int? = this.flatMap { it.toList() }.maxOrNull()
fun Array<IntArray>.minOrNull(): Int? = this.flatMap { it.toList() }.minOrNull()
