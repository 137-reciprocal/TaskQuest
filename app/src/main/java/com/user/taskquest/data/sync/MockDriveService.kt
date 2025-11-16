package com.user.taskquest.data.sync

import com.user.taskquest.data.models.SyncData
import kotlinx.coroutines.delay

/**
 * Mock implementation of GoogleDriveService for testing/debugging.
 */
class MockDriveService : GoogleDriveService {

    private var isSignedInState = false
    private var mockEmail: String? = null
    private var lastBackup: SyncData? = null

    override suspend fun uploadBackup(data: SyncData): Result<String> {
        // Simulate network delay
        delay(1500)

        return if (isSignedInState) {
            lastBackup = data
            Result.success("Backup successful (mock)")
        } else {
            Result.failure(Exception("Not signed in"))
        }
    }

    override suspend fun downloadBackup(): Result<SyncData> {
        // Simulate network delay
        delay(1500)

        return if (isSignedInState && lastBackup != null) {
            Result.success(lastBackup!!)
        } else if (!isSignedInState) {
            Result.failure(Exception("Not signed in"))
        } else {
            Result.failure(Exception("No backup found"))
        }
    }

    override suspend fun signIn(): Result<String> {
        delay(1000)
        isSignedInState = true
        mockEmail = "test@example.com"
        return Result.success(mockEmail!!)
    }

    override suspend fun signOut() {
        isSignedInState = false
        mockEmail = null
    }

    override fun isSignedIn(): Boolean = isSignedInState

    override fun getAccountEmail(): String? = mockEmail
}
