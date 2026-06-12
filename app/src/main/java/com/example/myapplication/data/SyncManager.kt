package com.example.myapplication.data

import android.content.Context
import androidx.work.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class SyncStatus {
    object Idle : SyncStatus()
    object Syncing : SyncStatus()
    object Success : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val database = AppDatabase.getDatabase(applicationContext)
        val syncTimestamp = System.currentTimeMillis()

        try {
            // Retrieve only unsynced changes (where lastSyncedAt == 0)
            val unsyncedProfiles = database.userProfileDao().getUnsyncedProfiles()
            val unsyncedMessages = database.chatMessageDao().getUnsyncedMessages()
            val unsyncedReminders = database.reminderDao().getUnsyncedReminders()

            // If there's nothing to sync, finish early
            if (unsyncedProfiles.isEmpty() && unsyncedMessages.isEmpty() && unsyncedReminders.isEmpty()) {
                return@withContext Result.success()
            }

            // Mock server synchronization delay
            kotlinx.coroutines.delay(2000)

            // Conflict Resolution: Local wins. We assume the local state is the absolute truth,
            // push local updates, and update local database rows to mark them as synced.
            
            // Mark Profiles as synced
            if (unsyncedProfiles.isNotEmpty()) {
                database.userProfileDao().markAllSynced(syncTimestamp)
            }

            // Mark Messages as synced
            if (unsyncedMessages.isNotEmpty()) {
                val messageIds = unsyncedMessages.map { it.id }
                database.chatMessageDao().markSynced(messageIds, syncTimestamp)
            }

            // Mark Reminders as synced
            if (unsyncedReminders.isNotEmpty()) {
                val reminderIds = unsyncedReminders.map { it.id }
                database.reminderDao().markSynced(reminderIds, syncTimestamp)
            }

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

class SyncManager(private val context: Context, private val scope: CoroutineScope) {

    private val workManager = WorkManager.getInstance(context)

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private var activeWorkId: UUID? = null

    init {
        observeSyncProgress()
    }

    fun startSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .addTag("db_sync_work")
            .build()

        activeWorkId = syncRequest.id
        workManager.enqueueUniqueWork(
            "UniqueDatabaseSync",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    private fun observeSyncProgress() {
        scope.launch(Dispatchers.Main) {
            workManager.getWorkInfosByTagFlow("db_sync_work").collect { workInfos ->
                val activeInfo = workInfos.firstOrNull { it.id == activeWorkId } ?: workInfos.firstOrNull()
                if (activeInfo != null) {
                    when (activeInfo.state) {
                        WorkInfo.State.RUNNING -> _syncStatus.value = SyncStatus.Syncing
                        WorkInfo.State.SUCCEEDED -> _syncStatus.value = SyncStatus.Success
                        WorkInfo.State.FAILED -> _syncStatus.value = SyncStatus.Error("Synchronization failed.")
                        WorkInfo.State.ENQUEUED -> {
                            // Enqueued means it is waiting for constraints (e.g. internet connection)
                            _syncStatus.value = SyncStatus.Syncing
                        }
                        else -> _syncStatus.value = SyncStatus.Idle
                    }
                } else {
                    _syncStatus.value = SyncStatus.Idle
                }
            }
        }
    }
}
