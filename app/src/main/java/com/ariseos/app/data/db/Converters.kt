package com.ariseos.app.data.db

import androidx.room.TypeConverter
import com.ariseos.app.data.model.Pillar

class Converters {
    @TypeConverter
    fun fromPillar(pillar: Pillar): String = pillar.name

    @TypeConverter
    fun toPillar(raw: String): Pillar = Pillar.fromName(raw)
}
