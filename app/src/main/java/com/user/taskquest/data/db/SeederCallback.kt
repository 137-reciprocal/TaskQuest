package com.user.taskquest.data.db

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

class SeederCallback @Inject constructor() : RoomDatabase.Callback() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        // Seed default stat definitions
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (1, 'Strength', 'Increases XP from physical/labor tasks. (e.g., ''Clean garage'')', 'fitness_center', 1, 0)")
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (2, 'Dexterity', 'Increases XP from skill/creative tasks. (e.g., ''Practice guitar'')', 'palette', 1, 0)")
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (3, 'Constitution', 'Increases XP from health/endurance tasks. (e.g., ''Go for a run'')', 'favorite', 1, 0)")
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (4, 'Intelligence', 'Increases XP from learning/study tasks. (e.g., ''Read book'')', 'school', 1, 0)")
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (5, 'Wisdom', 'Increases XP from insight/planning tasks. (e.g., ''Budget for month'')', 'psychology', 1, 0)")
        db.execSQL("INSERT INTO stat_definitions (id, name, description, iconName, isEnabled, isCustom) VALUES (6, 'Charisma', 'Increases XP from social/communication tasks. (e.g., ''Call mom'')', 'people', 1, 0)")

        // Seed default user profile stats
        db.execSQL("INSERT INTO user_profile_stats (id, level, currentXp, xpToNextLevel, unspentStatPoints, streakShields) VALUES (1, 1, 0, 100, 0, 1)")

        // Seed default user stat values
        for (i in 1..6) {
            db.execSQL("INSERT INTO user_stat_values (statDefinitionId, value) VALUES ($i, 10)")
        }

        // Seed default rewards
        val rewards = listOf(
            // SMALL
            "('15 min break', '', 'SMALL', 0)",
            "('Coffee/Tea', '', 'SMALL', 0)",
            "('Listen to music', '', 'SMALL', 0)",
            "('Short walk', '', 'SMALL', 0)",
            "('Scroll social media', '', 'SMALL', 0)",
            "('Eat a snack', '', 'SMALL', 0)",
            "('Pet a dog/cat', '', 'SMALL', 0)",
            "('Water plants', '', 'SMALL', 0)",
            "('Doodle', '', 'SMALL', 0)",
            "('5 min meditation', '', 'SMALL', 0)",
            // MEDIUM
            "('Watch one TV episode', '', 'MEDIUM', 0)",
            "('Order takeout', '', 'MEDIUM', 0)",
            "('Have a dessert', '', 'MEDIUM', 0)",
            "('Glass of wine/beer', '', 'MEDIUM', 0)",
            "('Play video games 1hr', '', 'MEDIUM', 0)",
            "('Take a bath', '', 'MEDIUM', 0)",
            "('Read for pleasure 30m', '', 'MEDIUM', 0)",
            "('Call a friend', '', 'MEDIUM', 0)",
            "('Small purchase ($5)', '', 'MEDIUM', 0)",
            "('Listen to a podcast', '', 'MEDIUM', 0)",
            // LARGE
            "('Buy a new book', '', 'LARGE', 0)",
            "('Movie night', '', 'LARGE', 0)",
            "('New Video Game', '', 'LARGE', 0)",
            "('Take a nap', '', 'LARGE', 0)",
            "('Sleep in', '', 'LARGE', 0)",
            "('Go to a restaurant', '', 'LARGE', 0)",
            "('Weekend trip', '', 'LARGE', 0)",
            "('Spa day', '', 'LARGE', 0)",
            "('Big purchase ($20)', '', 'LARGE', 0)",
            "('No chores for a day', '', 'LARGE', 0)",
            // SPECIAL
            "('Streak Shield', 'Protect your streak for one missed day', 'SPECIAL', 0)"
        )

        rewards.forEach { reward ->
            db.execSQL("INSERT INTO rewards (name, description, weight, isCustom) VALUES $reward")
        }

        // Seed default achievements
        // Task completion achievements
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('FIRST_QUEST', 'First Quest', 'Complete your first task', 'emoji_events', 'ON_TASK_COMPLETE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('TASK_10', 'Getting Started', 'Complete 10 tasks', 'emoji_events', 'ON_TASK_COMPLETE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('TASK_50', 'Productive', 'Complete 50 tasks', 'star', 'ON_TASK_COMPLETE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('TASK_100', 'Centurion', 'Complete 100 tasks', 'stars', 'ON_TASK_COMPLETE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('TASK_500', 'Workhorse', 'Complete 500 tasks', 'workspace_premium', 'ON_TASK_COMPLETE')")

        // Streak achievements
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('STREAK_7', 'On Fire!', 'Complete a task 7 days in a row', 'local_fire_department', 'ON_STREAK_UPDATE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('STREAK_30', 'Unstoppable', 'Complete a task 30 days in a row', 'local_fire_department', 'ON_STREAK_UPDATE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('STREAK_100', 'Legendary', 'Complete a task 100 days in a row', 'military_tech', 'ON_STREAK_UPDATE')")

        // Level achievements
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('LEVEL_5', 'Apprentice', 'Reach level 5', 'trending_up', 'ON_LEVEL_UP')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('LEVEL_10', 'Journeyman', 'Reach level 10', 'trending_up', 'ON_LEVEL_UP')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('LEVEL_25', 'Expert', 'Reach level 25', 'trending_up', 'ON_LEVEL_UP')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('LEVEL_50', 'Master', 'Reach level 50', 'emoji_events', 'ON_LEVEL_UP')")

        // Balance and rest achievements
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('BALANCED_DIET', 'Balanced', 'Gain a Balanced XP bonus', 'balance', 'ON_BALANCE_BONUS')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('TAKE_A_BREAK', 'Well-Rested', 'Log a Rest Day for a full week', 'hotel', 'ON_REST_DAY')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('STAT_MASTER', 'Stat Master', 'Max out any stat to 50', 'psychology_alt', 'ON_STAT_BALANCE')")

        // Difficulty achievements
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('EPIC_HERO', 'Epic Hero', 'Complete 10 EPIC difficulty tasks', 'castle', 'ON_TASK_COMPLETE')")
        db.execSQL("INSERT INTO achievements (id, name, description, iconName, trigger) VALUES ('DRAGON_SLAYER', 'Dragon Slayer', 'Complete 5 EPIC tasks in one week', 'castle', 'ON_QUEST_COMPLETE')")

        // Seed default quests
        // Stat-specific quests
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('strength_training', 'Strength Training', 'Complete 5 Strength tasks', 'COMPLETE_X_STAT_TASKS', 5, 1)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('dexterity_challenge', 'Dexterity Challenge', 'Complete 5 Dexterity tasks', 'COMPLETE_X_STAT_TASKS', 5, 2)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('constitution_boost', 'Constitution Boost', 'Complete 5 Constitution tasks', 'COMPLETE_X_STAT_TASKS', 5, 3)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('study_session', 'Study Session', 'Complete 5 Intelligence tasks', 'COMPLETE_X_STAT_TASKS', 5, 4)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('wisdom_quest', 'Wisdom Quest', 'Complete 5 Wisdom tasks', 'COMPLETE_X_STAT_TASKS', 5, 5)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue, statDefinitionId) VALUES ('charisma_builder', 'Charisma Builder', 'Complete 5 Charisma tasks', 'COMPLETE_X_STAT_TASKS', 5, 6)")

        // XP and progression quests
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('weekly_earner', 'Weekly Earner', 'Earn 500 XP this week', 'EARN_X_XP', 500)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('xp_master', 'XP Master', 'Earn 1000 XP this week', 'EARN_X_XP', 1000)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('daily_grind', 'Daily Grind', 'Complete 3 tasks today', 'COMPLETE_X_TASKS', 3)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('overachiever', 'Overachiever', 'Complete 10 tasks this week', 'COMPLETE_X_TASKS', 10)")

        // Balance and variety quests
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('well_rounded', 'Well-Rounded', 'Use 4 different stats this week', 'USE_X_DIFFERENT_STATS', 4)")
        db.execSQL("INSERT INTO quests (id, name, description, criteriaType, targetValue) VALUES ('jack_of_all_trades', 'Jack of All Trades', 'Use all 6 stats this week', 'USE_X_DIFFERENT_STATS', 6)")

        // Seed default themes
        db.execSQL("INSERT INTO themes (id, name, isUnlocked, unlockLevel) VALUES ('DEFAULT', 'Default', 1, 0)")
        db.execSQL("INSERT INTO themes (id, name, isUnlocked, unlockLevel) VALUES ('HOGWARTS', 'Hogwarts', 0, 10)")
        db.execSQL("INSERT INTO themes (id, name, isUnlocked, unlockLevel) VALUES ('CYBERPUNK', 'Cyberpunk', 0, 20)")
        db.execSQL("INSERT INTO themes (id, name, isUnlocked, unlockLevel) VALUES ('IRON_MAN', 'Iron Man', 0, 30)")
        db.execSQL("INSERT INTO themes (id, name, isUnlocked, unlockLevel) VALUES ('DND_SHEET', 'D&D Character Sheet', 0, 40)")
    }
}
