package com.ariseos.app.data.progression

import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymSessionEntity
import com.ariseos.app.data.model.HeatmapDay
import com.ariseos.app.data.model.MealLogEntity
import com.ariseos.app.data.model.OverallStatus
import com.ariseos.app.data.model.Pillar
import com.ariseos.app.data.model.PillarStat
import com.ariseos.app.data.model.QuestLogEntity
import com.ariseos.app.data.model.RankTier
import com.ariseos.app.data.model.WeeklyPillarXp
import java.time.LocalDate
import kotlin.math.roundToInt

object ProgressionCalculator {
    const val XP_PER_OVERALL_LEVEL = 200
    const val XP_PER_PILLAR_LEVEL = 150
    const val DEFAULT_GYM_SESSION_XP = 30
    const val PROTEIN_TARGET_BONUS_XP = 20
    const val DEFAULT_PROTEIN_TARGET_G = 120

    fun proteinBonusDates(
        meals: List<MealLogEntity>,
        proteinTargetG: Int
    ): Set<String> {
        if (proteinTargetG <= 0) return emptySet()
        return meals
            .groupBy { it.dateKey }
            .filterValues { list -> list.sumOf { it.approxProteinG ?: 0 } >= proteinTargetG }
            .keys
    }

    fun computeStatus(
        quests: List<DailyQuestEntity>,
        logs: List<QuestLogEntity>,
        checkpoints: List<CheckpointEntity>,
        gymSessions: List<GymSessionEntity> = emptyList(),
        meals: List<MealLogEntity> = emptyList(),
        proteinTargetG: Int = DEFAULT_PROTEIN_TARGET_G,
        today: LocalDate = LocalDate.now()
    ): OverallStatus {
        val todayKey = today.toString()

        val xpByPillar = Pillar.entries.associateWith { 0 }.toMutableMap()
        logs.forEach { log ->
            xpByPillar[log.pillar] = (xpByPillar[log.pillar] ?: 0) + log.xpEarned
        }
        checkpoints.filter { it.isCompleted }.forEach { cp ->
            xpByPillar[cp.pillar] = (xpByPillar[cp.pillar] ?: 0) + cp.xpReward
        }
        gymSessions.forEach { session ->
            xpByPillar[Pillar.PHYSIQUE] = (xpByPillar[Pillar.PHYSIQUE] ?: 0) + session.xpAwarded
        }
        val bonusDates = proteinBonusDates(meals, proteinTargetG)
        if (bonusDates.isNotEmpty()) {
            xpByPillar[Pillar.PHYSIQUE] = (xpByPillar[Pillar.PHYSIQUE] ?: 0) + (bonusDates.size * PROTEIN_TARGET_BONUS_XP)
        }

        val totalXp = xpByPillar.values.sum()
        val rank = RankTier.forXp(totalXp)
        val nextRank = RankTier.entries.getOrNull(rank.ordinal + 1)
        val rankProgress = if (nextRank == null) {
            1f
        } else {
            val span = (nextRank.minXp - rank.minXp).coerceAtLeast(1)
            ((totalXp - rank.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        val xpToNext = if (nextRank == null) 0 else (nextRank.minXp - totalXp).coerceAtLeast(0)
        val overallFraction = (totalXp.toFloat() / RankTier.MAX_RANK_XP.toFloat()).coerceIn(0f, 1f)
        val overallPercent = (overallFraction * 100f).roundToInt().coerceIn(0, 100)
        val level = (totalXp / XP_PER_OVERALL_LEVEL) + 1

        val todayCompletedQuestIds = logs.asSequence()
            .filter { it.dateKey == todayKey }
            .map { it.questId }
            .toSet()

        val activeDailyIds = quests.asSequence().map { it.id }.toSet()
        val completedToday = todayCompletedQuestIds.count { it in activeDailyIds }
        val totalQuestsToday = quests.size

        val activityDates = buildSet {
            logs.forEach { add(it.dateKey) }
            gymSessions.forEach { add(it.dateKey) }
            meals.forEach { add(it.dateKey) }
        }
        val (currentStreak, bestStreak) = computeStreaksFromDateKeys(activityDates, today)

        val maxPillarXp = (xpByPillar.values.maxOrNull() ?: 0).coerceAtLeast(1)
        val pillarStats = Pillar.entries.sortedBy { it.sortIndex }.map { pillar ->
            val pXp = xpByPillar[pillar] ?: 0
            val pLevel = (pXp / XP_PER_PILLAR_LEVEL) + 1
            val xpIntoLevel = pXp % XP_PER_PILLAR_LEVEL
            val levelProgress = (xpIntoLevel.toFloat() / XP_PER_PILLAR_LEVEL.toFloat()).coerceIn(0f, 1f)
            val pillarCheckpoints = checkpoints.filter { it.pillar == pillar }
            val pillarDailies = quests.filter { it.pillar == pillar }
            val completedDailyToday = pillarDailies.count { it.id in todayCompletedQuestIds }

            PillarStat(
                pillar = pillar,
                totalXp = pXp,
                level = pLevel,
                xpIntoLevel = xpIntoLevel,
                xpPerLevel = XP_PER_PILLAR_LEVEL,
                levelProgress = levelProgress,
                overallShare = if (pXp == 0) 0f else (pXp.toFloat() / maxPillarXp.toFloat()).coerceIn(0f, 1f),
                completedCheckpoints = pillarCheckpoints.count { it.isCompleted },
                totalCheckpoints = pillarCheckpoints.size,
                completedTodayCount = completedDailyToday,
                totalDailyCount = pillarDailies.size
            )
        }

        return OverallStatus(
            totalXp = totalXp,
            rank = rank,
            nextRank = nextRank,
            level = level,
            rankProgress = rankProgress,
            overallPercent = overallPercent,
            overallFraction = overallFraction,
            xpToNextRank = xpToNext,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            completedToday = completedToday,
            totalQuestsToday = totalQuestsToday,
            pillarStats = pillarStats
        )
    }

    private fun computeStreaksFromDateKeys(
        dateKeys: Set<String>,
        today: LocalDate
    ): Pair<Int, Int> {
        val activeDates = dateKeys.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSortedSet()
        if (activeDates.isEmpty()) return 0 to 0

        var cursor = when {
            activeDates.contains(today) -> today
            activeDates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> null
        }
        var current = 0
        while (cursor != null && activeDates.contains(cursor)) {
            current++
            cursor = cursor.minusDays(1)
        }

        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (date in activeDates) {
            run = if (prev != null && prev.plusDays(1) == date) run + 1 else 1
            if (run > best) best = run
            prev = date
        }

        return current to best
    }

    fun computeHeatmap30Days(
        logs: List<QuestLogEntity>,
        checkpoints: List<CheckpointEntity>,
        gymSessions: List<GymSessionEntity>,
        meals: List<MealLogEntity>,
        proteinTargetG: Int,
        totalActiveDailies: Int,
        today: LocalDate = LocalDate.now()
    ): List<HeatmapDay> {
        val logsByDate = logs.groupBy { it.dateKey }
        val checkpointXpByDate = checkpoints
            .filter { it.isCompleted && it.completedDate != null }
            .groupBy { it.completedDate!! }
            .mapValues { (_, list) -> list.sumOf { it.xpReward } }
        val gymXpByDate = gymSessions
            .groupBy { it.dateKey }
            .mapValues { (_, list) -> list.sumOf { it.xpAwarded } }
        val gymCountByDate = gymSessions.groupBy { it.dateKey }.mapValues { it.value.size }
        val mealCountByDate = meals.groupBy { it.dateKey }.mapValues { it.value.size }
        val bonusDates = proteinBonusDates(meals, proteinTargetG)

        val denom = totalActiveDailies.coerceAtLeast(1).toFloat()

        return (29 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val key = date.toString()
            val dayLogs = logsByDate[key].orEmpty()
            val count = dayLogs.size + (gymCountByDate[key] ?: 0) + (if ((mealCountByDate[key] ?: 0) > 0) 1 else 0)
            val xp = dayLogs.sumOf { it.xpEarned } +
                (checkpointXpByDate[key] ?: 0) +
                (gymXpByDate[key] ?: 0) +
                (if (key in bonusDates) PROTEIN_TARGET_BONUS_XP else 0)
            val ratio = dayLogs.size.toFloat() / denom
            val intensity = when {
                xp <= 0 && count == 0 -> 0
                ratio >= 0.8f || xp >= 120 -> 3
                ratio >= 0.4f || xp >= 60 -> 2
                else -> 1
            }
            HeatmapDay(
                dateKey = key,
                dayOfMonth = date.dayOfMonth,
                completedCount = count,
                xpEarned = xp,
                intensityLevel = intensity
            )
        }
    }

    fun computeWeeklyPillarXp(
        logs: List<QuestLogEntity>,
        checkpoints: List<CheckpointEntity>,
        gymSessions: List<GymSessionEntity>,
        meals: List<MealLogEntity>,
        proteinTargetG: Int,
        today: LocalDate = LocalDate.now()
    ): List<WeeklyPillarXp> {
        val startDate = today.minusDays(6)
        val totals = Pillar.entries.associateWith { 0 }.toMutableMap()

        fun isWithinWeek(dateKey: String?): Boolean {
            val date = dateKey?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return false
            return !date.isBefore(startDate) && !date.isAfter(today)
        }

        logs.forEach { log ->
            if (isWithinWeek(log.dateKey)) {
                totals[log.pillar] = (totals[log.pillar] ?: 0) + log.xpEarned
            }
        }
        checkpoints.forEach { cp ->
            if (cp.isCompleted && isWithinWeek(cp.completedDate)) {
                totals[cp.pillar] = (totals[cp.pillar] ?: 0) + cp.xpReward
            }
        }
        gymSessions.forEach { session ->
            if (isWithinWeek(session.dateKey)) {
                totals[Pillar.PHYSIQUE] = (totals[Pillar.PHYSIQUE] ?: 0) + session.xpAwarded
            }
        }
        proteinBonusDates(meals, proteinTargetG).forEach { dateKey ->
            if (isWithinWeek(dateKey)) {
                totals[Pillar.PHYSIQUE] = (totals[Pillar.PHYSIQUE] ?: 0) + PROTEIN_TARGET_BONUS_XP
            }
        }

        return Pillar.entries.sortedBy { it.sortIndex }.map { pillar ->
            WeeklyPillarXp(pillar = pillar, xp = totals[pillar] ?: 0)
        }
    }
}
