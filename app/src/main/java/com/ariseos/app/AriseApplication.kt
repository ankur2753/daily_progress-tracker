package com.ariseos.app

import android.app.Application
import com.ariseos.app.data.db.AriseDatabase
import com.ariseos.app.data.repository.AriseRepository

class AriseApplication : Application() {
    val database: AriseDatabase by lazy { AriseDatabase.getInstance(this) }
    val repository: AriseRepository by lazy { AriseRepository(this, database) }
}
