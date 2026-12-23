package com.smartutilityhub.app

import android.app.Application
import com.smartutilityhub.app.data.local.AppDatabase
import com.smartutilityhub.app.data.preferences.UserPreferencesRepository
import com.smartutilityhub.app.data.repository.HubRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmartUtilityHubApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set
    lateinit var preferencesRepository: UserPreferencesRepository
        private set
    lateinit var repository: HubRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        repository = HubRepository(
            noteDao = database.noteDao(),
            todoDao = database.todoDao(),
            preferencesRepository = preferencesRepository
        )
        applicationScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }
}
