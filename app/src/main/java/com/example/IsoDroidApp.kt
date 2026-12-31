package com.example

import android.app.Application
import com.example.data.db.IsoDroidDatabase
import com.example.data.engine.VirtualFsManager
import com.example.data.repository.VirtualRepo

class AppContainer(application: Application) {
    val database: IsoDroidDatabase by lazy { IsoDroidDatabase.getInstance(application) }
    val fsManager: VirtualFsManager by lazy { VirtualFsManager(application) }
    val repository: VirtualRepo by lazy {
        VirtualRepo(
            context = application.applicationContext,
            dao = database.dao(),
            fsManager = fsManager
        )
    }
}

class IsoDroidApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
