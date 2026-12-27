package com.ariseos.app.data.model

enum class Pillar(
    val displayName: String,
    val shortCode: String,
    val subtitle: String,
    val sortIndex: Int
) {
    PHYSIQUE(
        displayName = "Physique",
        shortCode = "PHY",
        subtitle = "Training, protein, sleep",
        sortIndex = 0
    ),
    CAREER(
        displayName = "Career",
        shortCode = "CAR",
        subtitle = "Deep work, upskilling, certs",
        sortIndex = 1
    ),
    SOCIAL(
        displayName = "Social",
        shortCode = "SOC",
        subtitle = "Run clubs, wit reps, outings",
        sortIndex = 2
    ),
    CRAFT(
        displayName = "Craft",
        shortCode = "CRF",
        subtitle = "Hardware, side projects",
        sortIndex = 3
    ),
    FOUNDATION(
        displayName = "Foundation",
        shortCode = "FND",
        subtitle = "Solo flat, budget, grooming",
        sortIndex = 4
    );

    companion object {
        fun fromName(raw: String): Pillar =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FOUNDATION
    }
}
