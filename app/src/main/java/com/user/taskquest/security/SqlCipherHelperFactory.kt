package com.user.taskquest.security

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SQLiteDatabaseHook
import net.sqlcipher.database.SQLiteOpenHelper

class SqlCipherHelperFactory(
    private val passphrase: () -> ByteArray
) : SupportSQLiteOpenHelper.Factory {

    override fun create(configuration: SupportSQLiteOpenHelper.Configuration): SupportSQLiteOpenHelper {
        return object : SupportSQLiteOpenHelper {
            private var delegate: SQLiteOpenHelper? = null

            override val databaseName: String?
                get() = configuration.name

            override val writableDatabase: SupportSQLiteDatabase
                get() {
                    if (delegate == null) {
                        delegate = createDelegate()
                    }
                    val db = delegate!!.getWritableDatabase(passphrase())
                    return WrappedDatabase(db)
                }

            override fun setWriteAheadLoggingEnabled(enabled: Boolean) {
                if (delegate != null) {
                    delegate!!.setWriteAheadLoggingEnabled(enabled)
                }
            }

            override fun close() {
                delegate?.close()
            }

            private fun createDelegate(): SQLiteOpenHelper {
                return object : SQLiteOpenHelper(
                    configuration.context,
                    configuration.name,
                    null,
                    configuration.callback.version,
                    object : SQLiteDatabaseHook {
                        override fun preKey(database: SQLiteDatabase?) {}
                        override fun postKey(database: SQLiteDatabase?) {}
                    }
                ) {
                    override fun onCreate(db: SQLiteDatabase) {
                        val wrappedDb = WrappedDatabase(db)
                        configuration.callback.onCreate(wrappedDb)
                    }

                    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
                        val wrappedDb = WrappedDatabase(db)
                        configuration.callback.onUpgrade(wrappedDb, oldVersion, newVersion)
                    }

                    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
                        val wrappedDb = WrappedDatabase(db)
                        configuration.callback.onDowngrade(wrappedDb, oldVersion, newVersion)
                    }

                    override fun onOpen(db: SQLiteDatabase) {
                        val wrappedDb = WrappedDatabase(db)
                        configuration.callback.onOpen(wrappedDb)
                    }
                }
            }
        }
    }

    private class WrappedDatabase(private val delegate: SQLiteDatabase) : SupportSQLiteDatabase {
        override fun compileStatement(sql: String) = throw UnsupportedOperationException()
        override fun beginTransaction() = delegate.beginTransaction()
        override fun beginTransactionNonExclusive() = delegate.beginTransactionNonExclusive()
        override fun beginTransactionWithListener(transactionListener: android.database.sqlite.SQLiteTransactionListener) =
            throw UnsupportedOperationException()
        override fun beginTransactionWithListenerNonExclusive(transactionListener: android.database.sqlite.SQLiteTransactionListener) =
            throw UnsupportedOperationException()
        override fun endTransaction() = delegate.endTransaction()
        override fun setTransactionSuccessful() = delegate.setTransactionSuccessful()
        override fun inTransaction() = delegate.inTransaction()
        override fun getVersion() = delegate.version
        override fun setVersion(version: Int) { delegate.version = version }
        override fun getMaximumSize() = delegate.maximumSize
        override fun setMaximumSize(numBytes: Long) = delegate.setMaximumSize(numBytes)
        override fun getPageSize() = delegate.pageSize
        override fun setPageSize(numBytes: Long) { delegate.pageSize = numBytes }
        override fun query(query: String) = delegate.rawQuery(query, null)
        override fun query(query: String, bindArgs: Array<out Any?>) = delegate.rawQuery(query, bindArgs.map { it?.toString() }.toTypedArray())
        override fun query(query: androidx.sqlite.db.SupportSQLiteQuery) = throw UnsupportedOperationException()
        override fun query(query: androidx.sqlite.db.SupportSQLiteQuery, cancellationSignal: android.os.CancellationSignal?) =
            throw UnsupportedOperationException()
        override fun insert(table: String, conflictAlgorithm: Int, values: android.content.ContentValues) =
            delegate.insertWithOnConflict(table, null, values, conflictAlgorithm)
        override fun delete(table: String, whereClause: String?, whereArgs: Array<out Any?>?) =
            delegate.delete(table, whereClause, whereArgs?.map { it?.toString() }?.toTypedArray())
        override fun update(table: String, conflictAlgorithm: Int, values: android.content.ContentValues, whereClause: String?, whereArgs: Array<out Any?>?) =
            delegate.updateWithOnConflict(table, values, whereClause, whereArgs?.map { it?.toString() }?.toTypedArray(), conflictAlgorithm)
        override fun execSQL(sql: String) = delegate.execSQL(sql)
        override fun execSQL(sql: String, bindArgs: Array<out Any?>) = delegate.execSQL(sql, bindArgs)
        override fun isDbLockedByCurrentThread() = delegate.isDbLockedByCurrentThread
        override fun yieldIfContendedSafely() = delegate.yieldIfContendedSafely()
        override fun yieldIfContendedSafely(sleepAfterYieldDelay: Long) = delegate.yieldIfContendedSafely(sleepAfterYieldDelay)
        override fun isOpen() = delegate.isOpen
        override fun needUpgrade(newVersion: Int) = delegate.needUpgrade(newVersion)
        override fun getPath() = delegate.path
        override fun setLocale(locale: java.util.Locale?) { if (locale != null) delegate.setLocale(locale) }
        override fun setMaxSqlCacheSize(cacheSize: Int) { delegate.maxSqlCacheSize = cacheSize }
        override fun setForeignKeyConstraintsEnabled(enable: Boolean) { delegate.setForeignKeyConstraintsEnabled(enable) }
        override fun enableWriteAheadLogging() = delegate.enableWriteAheadLogging()
        override fun disableWriteAheadLogging() { delegate.disableWriteAheadLogging() }
        override fun isWriteAheadLoggingEnabled() = delegate.isWriteAheadLoggingEnabled
        override fun getAttachedDbs() = delegate.attachedDbs
        override fun isDatabaseIntegrityOk() = delegate.isDatabaseIntegrityOk
        override fun close() = delegate.close()
    }
}
