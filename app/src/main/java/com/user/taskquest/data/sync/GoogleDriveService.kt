package com.user.taskquest.data.sync

import com.user.taskquest.data.models.SyncData

/**
 * Interface for Google Drive sync operations.
 */
interface GoogleDriveService {
    suspend fun uploadBackup(data: SyncData): Result<String>
    suspend fun downloadBackup(): Result<SyncData>
    suspend fun signIn(): Result<String> // Returns email
    suspend fun signOut()
    fun isSignedIn(): Boolean
    fun getAccountEmail(): String?
}
