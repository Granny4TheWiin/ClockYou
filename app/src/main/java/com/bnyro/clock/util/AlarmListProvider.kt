package com.bnyro.clock.util

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.bnyro.clock.App
import kotlinx.coroutines.runBlocking

/**
 * Read-only list of alarms for apps holding [AlarmControl.PERMISSION],
 * so they can offer a picker of alarms to turn on or off.
 */
class AlarmListProvider : ContentProvider() {
    override fun onCreate() = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        if (uri.lastPathSegment != AlarmControl.PATH_ALARMS) return null
        val app = context?.applicationContext as? App ?: return null
        val alarms = runBlocking { app.container.alarmRepository.getAlarms() }.sortedBy { it.time }
        val cursor = MatrixCursor(
            arrayOf(
                AlarmControl.COLUMN_ID, AlarmControl.COLUMN_LABEL, AlarmControl.COLUMN_TIME,
                AlarmControl.COLUMN_ENABLED, AlarmControl.COLUMN_DAYS,
            ),
        )
        alarms.forEach {
            cursor.addRow(arrayOf<Any?>(it.id, it.label, it.time, if (it.enabled) 1 else 0, it.days.joinToString(",")))
        }
        return cursor
    }

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0
}
