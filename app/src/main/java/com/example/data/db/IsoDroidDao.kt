package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface IsoDroidDao {

    // Instances
    @Query("SELECT * FROM virtual_instances ORDER BY createdAt ASC")
    fun observeInstances(): Flow<List<VirtualInstance>>

    @Query("SELECT * FROM virtual_instances WHERE id = :id LIMIT 1")
    suspend fun getInstance(id: String): VirtualInstance?

    @Query("SELECT COUNT(*) FROM virtual_instances")
    suspend fun countInstances(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstance(instance: VirtualInstance)

    @Update
    suspend fun updateInstance(instance: VirtualInstance)

    @Query("DELETE FROM virtual_instances WHERE id = :id")
    suspend fun deleteInstance(id: String)

    // Installed Apps
    @Query("SELECT * FROM installed_apps WHERE instanceId = :instanceId ORDER BY isSystemApp DESC, appName ASC")
    fun observeApps(instanceId: String): Flow<List<InstalledApp>>

    @Query("SELECT * FROM installed_apps WHERE instanceId = :instanceId")
    suspend fun getAppsSync(instanceId: String): List<InstalledApp>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: InstalledApp)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<InstalledApp>)

    @Query("DELETE FROM installed_apps WHERE instanceId = :instanceId AND packageName = :packageName")
    suspend fun uninstallApp(instanceId: String, packageName: String)

    @Query("DELETE FROM installed_apps WHERE instanceId = :instanceId")
    suspend fun deleteAllAppsForInstance(instanceId: String)

    // Inspected APKs
    @Query("SELECT * FROM inspected_apks WHERE instanceId = :instanceId ORDER BY importedAt DESC")
    fun observeInspectedApks(instanceId: String): Flow<List<InspectedApk>>

    @Query("SELECT * FROM inspected_apks WHERE id = :id LIMIT 1")
    suspend fun getInspectedApkById(id: String): InspectedApk?

    @Query("SELECT * FROM inspected_apks ORDER BY importedAt DESC")
    fun observeAllInspectedApks(): Flow<List<InspectedApk>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspectedApk(apk: InspectedApk)

    @Query("DELETE FROM inspected_apks WHERE id = :id")
    suspend fun deleteInspectedApk(id: String)

    @Query("DELETE FROM inspected_apks WHERE instanceId = :instanceId")
    suspend fun deleteAllApksForInstance(instanceId: String)

    // Notifications
    @Query("SELECT * FROM virtual_notifications WHERE instanceId = :instanceId ORDER BY timestamp DESC")
    fun observeNotifications(instanceId: String): Flow<List<VirtualNotification>>

    @Insert
    suspend fun insertNotification(notification: VirtualNotification)

    @Query("DELETE FROM virtual_notifications WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    @Query("DELETE FROM virtual_notifications WHERE instanceId = :instanceId")
    suspend fun clearNotifications(instanceId: String)

    // Notes
    @Query("SELECT * FROM virtual_notes WHERE instanceId = :instanceId ORDER BY updatedAt DESC")
    fun observeNotes(instanceId: String): Flow<List<VirtualNote>>

    @Query("SELECT * FROM virtual_notes WHERE instanceId = :instanceId")
    suspend fun getNotesSync(instanceId: String): List<VirtualNote>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: VirtualNote)

    @Query("DELETE FROM virtual_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM virtual_notes WHERE instanceId = :instanceId")
    suspend fun deleteAllNotesForInstance(instanceId: String)

    // Bookmarks
    @Query("SELECT * FROM virtual_bookmarks WHERE instanceId = :instanceId ORDER BY id ASC")
    fun observeBookmarks(instanceId: String): Flow<List<VirtualBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: VirtualBookmark)

    @Query("DELETE FROM virtual_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    @Query("DELETE FROM virtual_bookmarks WHERE instanceId = :instanceId")
    suspend fun deleteAllBookmarksForInstance(instanceId: String)

    // Tasks
    @Query("SELECT * FROM virtual_tasks WHERE instanceId = :instanceId ORDER BY isDone ASC, createdAt DESC")
    fun observeTasks(instanceId: String): Flow<List<VirtualTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: VirtualTask)

    @Query("DELETE FROM virtual_tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM virtual_tasks WHERE instanceId = :instanceId")
    suspend fun deleteAllTasksForInstance(instanceId: String)

    // Habits
    @Query("SELECT * FROM virtual_habits WHERE instanceId = :instanceId ORDER BY id ASC")
    fun observeHabits(instanceId: String): Flow<List<VirtualHabit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: VirtualHabit)

    @Query("DELETE FROM virtual_habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("DELETE FROM virtual_habits WHERE instanceId = :instanceId")
    suspend fun deleteAllHabitsForInstance(instanceId: String)

    // Snapshots
    @Query("SELECT * FROM vm_snapshots WHERE instanceId = :instanceId ORDER BY createdAt DESC")
    fun observeSnapshots(instanceId: String): Flow<List<VmSnapshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: VmSnapshot)

    @Query("DELETE FROM vm_snapshots WHERE id = :id")
    suspend fun deleteSnapshot(id: String)

    @Query("DELETE FROM vm_snapshots WHERE instanceId = :instanceId")
    suspend fun deleteAllSnapshotsForInstance(instanceId: String)

    // Logs
    @Query("SELECT * FROM vm_logs WHERE instanceId = :instanceId ORDER BY id DESC LIMIT 200")
    fun observeLogs(instanceId: String): Flow<List<LogEntry>>

    @Insert
    suspend fun insertLog(entry: LogEntry)

    @Query("DELETE FROM vm_logs WHERE instanceId = :instanceId")
    suspend fun clearLogs(instanceId: String)
}
