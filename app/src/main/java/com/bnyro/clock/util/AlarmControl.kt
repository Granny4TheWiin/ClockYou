package com.bnyro.clock.util

/** The public contract of the alarm control hook (receiver + alarm list provider). */
object AlarmControl {
    /** Signature permission: only apps signed with the same key as this build can use the hook. */
    const val PERMISSION = "com.bnyro.clock.permission.CONTROL_ALARMS"

    const val ACTION_SET_ENABLED = "com.bnyro.clock.action.SET_ALARM_ENABLED"
    const val EXTRA_ENABLED = "enabled"
    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_LABEL = "label"

    /** Provider path under "content://<applicationId>.alarmcontrol/". */
    const val PATH_ALARMS = "alarms"

    // Columns of the alarm list.
    const val COLUMN_ID = "_id"
    const val COLUMN_LABEL = "label"
    const val COLUMN_TIME = "time" // milliseconds after midnight
    const val COLUMN_ENABLED = "enabled" // 1 or 0
    const val COLUMN_DAYS = "days" // e.g. "1,2,3,4,5"; Sunday = 0
}
