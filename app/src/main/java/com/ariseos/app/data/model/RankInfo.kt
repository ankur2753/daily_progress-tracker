package com.ariseos.app.data.model

enum class RankTier(
    val label: String,
    val minXp: Int,
    val maxXpExclusive: Int?
) {
    E_RANK("E-RANK", 0, 500),
    D_RANK("D-RANK", 500, 1500),
    C_RANK("C-RANK", 1500, 3500),
    B_RANK("B-RANK", 3500, 6500),
    A_RANK("A-RANK", 6500, 10000),
    S_RANK("S-RANK", 10000, null);

    companion object {
        const val MAX_RANK_XP = 10000

        fun forXp(totalXp: Int): RankTier {
            val safe = totalXp.coerceAtLeast(0)
            return entries.lastOrNull { safe >= it.minXp } ?: E_RANK
        }
    }
}

data class PillarStat(
    val pillar: Pillar,
    val totalXp: Int,
    val level: Int,
    val xpIntoLevel: Int,
    val xpPerLevel: Int,
    val levelProgress: Float,
    val overallShare: Float,
    val completedCheckpoints: Int,
    val totalCheckpoints: Int,
    val completedTodayCount: Int,
    val totalDailyCount: Int
)

data class OverallStatus(
    val totalXp: Int,
    val rank: RankTier,
    val nextRank: RankTier?,
    val level: Int,
    val rankProgress: Float,
    val overallPercent: Int,
    val overallFraction: Float,
    val xpToNextRank: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val completedToday: Int,
    val totalQuestsToday: Int,
    val pillarStats: List<PillarStat>
)

data class HeatmapDay(
    val dateKey: String,
    val dayOfMonth: Int,
    val completedCount: Int,
    val xpEarned: Int,
    val intensityLevel: Int // 0..3
)

data class WeeklyPillarXp(
    val pillar: Pillar,
    val xp: Int
)
