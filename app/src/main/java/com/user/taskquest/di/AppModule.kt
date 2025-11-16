package com.user.taskquest.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.user.taskquest.data.db.*
import com.user.taskquest.security.CryptoManager
import com.user.taskquest.security.SqlCipherHelperFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // 1. Encryption & Prefs
    @Provides
    @Singleton
    fun provideCryptoManager(@ApplicationContext context: Context): CryptoManager =
        CryptoManager(context)

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(cryptoManager: CryptoManager): SharedPreferences =
        cryptoManager.prefs

    @Provides
    @Singleton
    fun provideDatabasePassphrase(cryptoManager: CryptoManager): ByteArray =
        cryptoManager.getOrCreateDatabasePassphrase()

    // 2. Database, DAOs, and Seeder
    @Provides
    @Singleton
    fun provideSeederCallback(): SeederCallback = SeederCallback()

    @Provides
    @Singleton
    fun provideTaskQuestDatabase(
        @ApplicationContext context: Context,
        passphrase: ByteArray,
        seederCallback: SeederCallback
    ): TaskQuestDatabase {
        return try {
            val factory = SqlCipherHelperFactory { passphrase }
            Room.databaseBuilder(context, TaskQuestDatabase::class.java, "TaskQuest.db")
                .openHelperFactory(factory)
                // This is the intentional strategy to handle a force-close during migration
                .fallbackToDestructiveMigration()
                .addCallback(seederCallback)
                .build()
        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize encrypted database.", e)
        }
    }

    @Provides
    @Singleton
    fun provideTaskDao(db: TaskQuestDatabase): TaskDao = db.taskDao()

    @Provides
    @Singleton
    fun provideProjectDao(db: TaskQuestDatabase): ProjectDao = db.projectDao()

    @Provides
    @Singleton
    fun provideGoalDao(db: TaskQuestDatabase): GoalDao = db.goalDao()

    @Provides
    @Singleton
    fun provideStatDefinitionDao(db: TaskQuestDatabase): StatDefinitionDao = db.statDefinitionDao()

    @Provides
    @Singleton
    fun provideUserStatValueDao(db: TaskQuestDatabase): UserStatValueDao = db.userStatValueDao()

    @Provides
    @Singleton
    fun provideUserProfileStatsDao(db: TaskQuestDatabase): UserProfileStatsDao = db.userProfileStatsDao()

    @Provides
    @Singleton
    fun provideRewardDao(db: TaskQuestDatabase): RewardDao = db.rewardDao()

    @Provides
    @Singleton
    fun provideAchievementDao(db: TaskQuestDatabase): AchievementDao = db.achievementDao()

    @Provides
    @Singleton
    fun provideUserUnlockedAchievementDao(db: TaskQuestDatabase): UserUnlockedAchievementDao =
        db.userUnlockedAchievementDao()

    @Provides
    @Singleton
    fun provideQuestDao(db: TaskQuestDatabase): QuestDao = db.questDao()

    @Provides
    @Singleton
    fun provideUserQuestDao(db: TaskQuestDatabase): UserQuestDao = db.userQuestDao()

    @Provides
    @Singleton
    fun provideThemeDao(db: TaskQuestDatabase): ThemeDao = db.themeDao()
}
