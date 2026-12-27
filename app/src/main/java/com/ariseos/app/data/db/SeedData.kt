package com.ariseos.app.data.db

import com.ariseos.app.data.model.CheckpointEntity
import com.ariseos.app.data.model.DailyQuestEntity
import com.ariseos.app.data.model.GymRoutineEntity
import com.ariseos.app.data.model.GymRoutineExerciseEntity
import com.ariseos.app.data.model.Pillar
import java.time.LocalDate

/**
 * Editable starter data populated once on first launch.
 * All seeded quests and checkpoints can also be edited or deleted directly in the app.
 */
object SeedData {

    fun initialDailyQuests(today: String = LocalDate.now().toString()): List<DailyQuestEntity> = listOf(
        DailyQuestEntity(
            title = "Strength session and 120g protein",
            pillar = Pillar.PHYSIQUE,
            xpReward = 30,
            note = "Lift or conditioning plus daily protein target and 7h+ sleep",
            createdDate = today
        ),
        DailyQuestEntity(
            title = "90-min deep work and upskilling",
            pillar = Pillar.CAREER,
            xpReward = 35,
            note = "Phone away, one focused career-switch block",
            createdDate = today
        ),
        DailyQuestEntity(
            title = "One social rep or real conversation",
            pillar = Pillar.SOCIAL,
            xpReward = 25,
            note = "Initiate a chat, attend a meetup, or practice concise wit",
            createdDate = today
        ),
        DailyQuestEntity(
            title = "45-min hardware or side-project build",
            pillar = Pillar.CRAFT,
            xpReward = 25,
            note = "Tinker, prototype, solder, or ship one small increment",
            createdDate = today
        ),
        DailyQuestEntity(
            title = "Flat reset, expense log and grooming",
            pillar = Pillar.FOUNDATION,
            xpReward = 20,
            note = "10-minute solo flat reset before sleeping",
            createdDate = today
        )
    )

    fun initialCheckpoints(): List<CheckpointEntity> = listOf(
        // Physique
        CheckpointEntity(
            title = "Lock gym membership and baseline metrics",
            pillar = Pillar.PHYSIQUE,
            xpReward = 100,
            sortOrder = 0,
            note = "Pick a gym within 10 minutes of the flat and log starting weight and lifts"
        ),
        CheckpointEntity(
            title = "Complete 12 gym sessions in first 30 days",
            pillar = Pillar.PHYSIQUE,
            xpReward = 150,
            sortOrder = 1,
            note = "Consistent 3-4 sessions per week without skipping two days in a row"
        ),
        CheckpointEntity(
            title = "Dial in high-protein solo meal staples",
            pillar = Pillar.PHYSIQUE,
            xpReward = 150,
            sortOrder = 2,
            note = "Lock 4 fast repeatable meals for the Bengaluru flat kitchen"
        ),
        CheckpointEntity(
            title = "Finish 90-day strength and sleep block",
            pillar = Pillar.PHYSIQUE,
            xpReward = 250,
            sortOrder = 3,
            note = "Sustained progressive overload and consistent sleep schedule"
        ),

        // Career
        CheckpointEntity(
            title = "Finalize target role and 90-day skill roadmap",
            pillar = Pillar.CAREER,
            xpReward = 100,
            sortOrder = 0,
            note = "Audit job descriptions and narrow weekly study priorities"
        ),
        CheckpointEntity(
            title = "Complete core certification or course track",
            pillar = Pillar.CAREER,
            xpReward = 175,
            sortOrder = 1,
            note = "Finish structured theory and hands-on lab milestones"
        ),
        CheckpointEntity(
            title = "Ship 2 portfolio-grade proof projects",
            pillar = Pillar.CAREER,
            xpReward = 200,
            sortOrder = 2,
            note = "Clean READMEs, working demos, and measurable outcomes"
        ),
        CheckpointEntity(
            title = "Complete 10 mock interviews and applications",
            pillar = Pillar.CAREER,
            xpReward = 250,
            sortOrder = 3,
            note = "Run realistic technical and behavioral loops with feedback notes"
        ),

        // Social
        CheckpointEntity(
            title = "Join a Bengaluru run club or weekend group",
            pillar = Pillar.SOCIAL,
            xpReward = 100,
            sortOrder = 0,
            note = "Show up to at least two consecutive weekend sessions"
        ),
        CheckpointEntity(
            title = "Log 4 improv, meetup, or speaking reps",
            pillar = Pillar.SOCIAL,
            xpReward = 150,
            sortOrder = 1,
            note = "Build comfort thinking on your feet in unfamiliar rooms"
        ),
        CheckpointEntity(
            title = "Build a repeatable weekend social cadence",
            pillar = Pillar.SOCIAL,
            xpReward = 200,
            sortOrder = 2,
            note = "At least one planned hangout or new event every week for a month"
        ),

        // Craft
        CheckpointEntity(
            title = "Set up compact hardware tinkering bench",
            pillar = Pillar.CRAFT,
            xpReward = 100,
            sortOrder = 0,
            note = "Dedicated organizer, soldering basics, multimeter, and spare parts"
        ),
        CheckpointEntity(
            title = "Build and test first microcontroller prototype",
            pillar = Pillar.CRAFT,
            xpReward = 175,
            sortOrder = 1,
            note = "Take a practical flat or desk utility idea from breadboard to working unit"
        ),
        CheckpointEntity(
            title = "Document and publish one finished side project",
            pillar = Pillar.CRAFT,
            xpReward = 225,
            sortOrder = 2,
            note = "Write up build notes, schematics, or repo and share with builders"
        ),

        // Foundation
        CheckpointEntity(
            title = "Move into solo flat in Bengaluru",
            pillar = Pillar.FOUNDATION,
            xpReward = 150,
            sortOrder = 0,
            note = "Complete lease, utilities, internet, and core move-in essentials"
        ),
        CheckpointEntity(
            title = "Set up desk workstation and cooking base",
            pillar = Pillar.FOUNDATION,
            xpReward = 125,
            sortOrder = 1,
            note = "Clean workspace lighting, chair ergonomics, and functional kitchen"
        ),
        CheckpointEntity(
            title = "Maintain 30-day tracked budget and flat reset",
            pillar = Pillar.FOUNDATION,
            xpReward = 200,
            sortOrder = 2,
            note = "Track every major expense category and keep living space sharp"
        )
    )

    data class StarterRoutine(
        val routine: GymRoutineEntity,
        val exercises: List<GymRoutineExerciseEntity>
    )

    fun initialGymRoutines(): List<StarterRoutine> = listOf(
        StarterRoutine(
            routine = GymRoutineEntity(
                name = "Push",
                defaultDurationMinutes = 55,
                notes = "Chest, shoulders, triceps",
                sortOrder = 0
            ),
            exercises = listOf(
                GymRoutineExerciseEntity(routineId = 0, name = "Barbell Bench Press", sets = 3, reps = 8, sortOrder = 0),
                GymRoutineExerciseEntity(routineId = 0, name = "Overhead Press", sets = 3, reps = 10, sortOrder = 1),
                GymRoutineExerciseEntity(routineId = 0, name = "Incline Dumbbell Press", sets = 3, reps = 10, sortOrder = 2),
                GymRoutineExerciseEntity(routineId = 0, name = "Push-Ups", sets = 3, reps = 15, sortOrder = 3),
                GymRoutineExerciseEntity(routineId = 0, name = "Tricep Pushdowns", sets = 3, reps = 12, sortOrder = 4)
            )
        ),
        StarterRoutine(
            routine = GymRoutineEntity(
                name = "Pull",
                defaultDurationMinutes = 55,
                notes = "Back, rear delts, biceps",
                sortOrder = 1
            ),
            exercises = listOf(
                GymRoutineExerciseEntity(routineId = 0, name = "Lat Pulldown / Pull-Ups", sets = 3, reps = 10, sortOrder = 0),
                GymRoutineExerciseEntity(routineId = 0, name = "Seated Cable Row", sets = 3, reps = 10, sortOrder = 1),
                GymRoutineExerciseEntity(routineId = 0, name = "Face Pulls", sets = 3, reps = 15, sortOrder = 2),
                GymRoutineExerciseEntity(routineId = 0, name = "Dumbbell Curls", sets = 3, reps = 12, sortOrder = 3)
            )
        ),
        StarterRoutine(
            routine = GymRoutineEntity(
                name = "Legs & Core",
                defaultDurationMinutes = 55,
                notes = "Lower body and abs",
                sortOrder = 2
            ),
            exercises = listOf(
                GymRoutineExerciseEntity(routineId = 0, name = "Barbell Squat", sets = 3, reps = 8, sortOrder = 0),
                GymRoutineExerciseEntity(routineId = 0, name = "Romanian Deadlift", sets = 3, reps = 10, sortOrder = 1),
                GymRoutineExerciseEntity(routineId = 0, name = "Walking Lunges", sets = 3, reps = 12, sortOrder = 2),
                GymRoutineExerciseEntity(routineId = 0, name = "Crunches", sets = 3, reps = 20, sortOrder = 3)
            )
        )
    )
}
