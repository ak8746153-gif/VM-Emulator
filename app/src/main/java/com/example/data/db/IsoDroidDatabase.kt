package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.InspectedApk
import com.example.data.model.InstalledApp
import com.example.data.model.LogEntry
import com.example.data.model.VirtualBookmark
import com.example.data.model.VirtualHabit
import com.example.data.model.VirtualInstance
import com.example.data.model.VirtualNote
import com.example.data.model.VirtualNotification
import com.example.data.model.VirtualTask
import com.example.data.model.VmSnapshot

@Database(
    entities = [
        VirtualInstance::class,
        InstalledApp::class,
        InspectedApk::class,
        VirtualNotification::class,
        VirtualNote::class,
        VirtualBookmark::class,
        VirtualTask::class,
        VirtualHabit::class,
        VmSnapshot::class,
        LogEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class IsoDroidDatabase : RoomDatabase() {
    abstract fun dao(): IsoDroidDao

    companion object {
        @Volatile
        private var INSTANCE: IsoDroidDatabase? = null

        fun getInstance(context: Context): IsoDroidDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IsoDroidDatabase::class.java,
                    "isodroid_containers.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
