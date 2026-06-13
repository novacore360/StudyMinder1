package com.studyminder.data.model

import com.studyminder.R

/**
 * The StudyMinder Arcane Rank System.
 *
 * Every "Mark As Done" on a schedule grants 1 point. Points accumulate
 * permanently (even if the schedule itself is later deleted) and unlock
 * ranks in a Fibonacci-style progression.
 *
 * [threshold] is the cumulative number of points required to REACH this rank.
 * [isLegendary] marks the final five ranks (Sovereign -> Finalform) which get
 * the special oversized / animated badge treatment.
 */
enum class Rank(
    val title: String,
    val tier: String,
    val threshold: Int,
    val quote: String,
    val drawableRes: Int,
    val glowColor: Int,
    val glowColorAccent: Int,
    val isLegendary: Boolean = false
) {
    ACOLYTE(
        "Acolyte", "⭐⭐⭐", 5,
        "Takes the first step into the pursuit of knowledge.",
        R.drawable.acolyte, 0xFF7ED957.toInt(), 0xFFD9B45A.toInt()
    ),
    RUNECASTER(
        "Runecaster", "⭐⭐⭐⭐", 10,
        "Learns to wield the fundamental runes of wisdom.",
        R.drawable.runecaster, 0xFF7ED957.toInt(), 0xFFD9B45A.toInt()
    ),
    SHADOWSAGE(
        "Shadowsage", "⭐⭐⭐⭐⭐", 15,
        "Discovers hidden truths beyond ordinary learning.",
        R.drawable.shadowsage, 0xFF8E8E9A.toInt(), 0xFF5B5B66.toInt()
    ),
    VOIDWALKER(
        "Voidwalker", "🌟 I", 25,
        "Ventures into the unknown realms of knowledge.",
        R.drawable.voidwalker, 0xFF6E8BFF.toInt(), 0xFF3A4A99.toInt()
    ),
    NIGHTWARDEN(
        "Nightwarden", "🌟 II", 40,
        "Guards discipline and consistency against distraction.",
        R.drawable.nightwarden, 0xFF6E8BFF.toInt(), 0xFF3A4A99.toInt()
    ),
    SOULKEEPER(
        "Soulkeeper", "🌟 III", 65,
        "Preserves wisdom through dedication and effort.",
        R.drawable.soulkeeper, 0xFF6E8BFF.toInt(), 0xFF3A4A99.toInt()
    ),
    RIFTBINDER(
        "Riftbinder", "🌟 IV", 105,
        "Bridges fragments of knowledge into mastery.",
        R.drawable.riftbinder, 0xFF6E8BFF.toInt(), 0xFF3A4A99.toInt()
    ),
    DREADSCRIBE(
        "Dreadscribe", "🌟 V", 170,
        "Records achievements within the forbidden archives.",
        R.drawable.dreadscribe, 0xFF6E8BFF.toInt(), 0xFF3A4A99.toInt()
    ),
    ABYSSLORD(
        "Abysslord", "💎 I", 275,
        "Commands profound understanding beyond most students.",
        R.drawable.abysslord, 0xFF4DD0E1.toInt(), 0xFF1A6E78.toInt()
    ),
    STARCALLER(
        "Starcaller", "💎 II", 445,
        "Draws insight from distant horizons of learning.",
        R.drawable.starcaller, 0xFF4DD0E1.toInt(), 0xFF1A6E78.toInt()
    ),
    CHRONOMANCER(
        "Chronomancer", "💎 III", 720,
        "Masters time management and long-term discipline.",
        R.drawable.chronomancer, 0xFF4DD0E1.toInt(), 0xFF1A6E78.toInt()
    ),
    ARCHON(
        "Archon", "💎 IV", 1165,
        "Leads through exceptional academic excellence.",
        R.drawable.archon, 0xFF4DD0E1.toInt(), 0xFF1A6E78.toInt()
    ),
    SOVEREIGN(
        "Sovereign", "💎 V", 1885,
        "Reigns over vast domains of accumulated knowledge.",
        R.drawable.sovereign, 0xFF9FD8FF.toInt(), 0xFFFFD86B.toInt(),
        isLegendary = true
    ),
    ETERNAL(
        "Eternal", "👑", 3050,
        "Achieves legendary status among all scholars.",
        R.drawable.eternal, 0xFFC9A8FF.toInt(), 0xFFFFD700.toInt(),
        isLegendary = true
    ),
    TRANSCENDENT(
        "Transcendent", "🔱", 4935,
        "Surpasses conventional limits of learning.",
        R.drawable.transcendent, 0xFF8A5CFF.toInt(), 0xFF3FD0FF.toInt(),
        isLegendary = true
    ),
    UNENDING(
        "The Unending", "♾️", 7985,
        "Continues growing beyond what was thought possible.",
        R.drawable.unending, 0xFFC13BFF.toInt(), 0xFF5B2EFF.toInt(),
        isLegendary = true
    ),
    FINALFORM(
        "Finalform", "🌌", 12920,
        "The ultimate embodiment of knowledge, discipline, and perseverance. Few will ever reach this rank.",
        R.drawable.finalform, 0xFF5B6CFF.toInt(), 0xFFFF5FD1.toInt(),
        isLegendary = true
    );

    companion object {
        /** Returns the highest rank achieved for the given total points, or null if below Acolyte. */
        fun forPoints(points: Int): Rank? =
            entries.lastOrNull { points >= it.threshold }

        /** Returns the next rank to achieve for the given total points, or null if max rank reached. */
        fun nextForPoints(points: Int): Rank? =
            entries.firstOrNull { points < it.threshold }

        /** Points required to start the current rank (0 if below Acolyte). */
        fun floorForPoints(points: Int): Int =
            forPoints(points)?.threshold ?: 0
    }
}
