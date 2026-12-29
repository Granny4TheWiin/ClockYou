package com.bnyro.clock.util.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bnyro.clock.App
import com.bnyro.clock.domain.usecase.CreateUpdateDeleteAlarmUseCase
import com.bnyro.clock.util.AlarmControl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Lets an allowed app (one holding [AlarmControl.PERMISSION]) turn existing alarms on or off.
 *
 * Send an explicit broadcast with action [AlarmControl.ACTION_SET_ENABLED] and:
 * - [AlarmControl.EXTRA_ENABLED] (Boolean, required)
 * - [AlarmControl.EXTRA_ALARM_ID] (Long) to target one alarm, or
 * - [AlarmControl.EXTRA_LABEL] (String) to target every alarm with that label.
 *
 * It goes through the same update path as the switch in the alarm list, so the
 * alarm is (re)scheduled or cancelled exactly as if toggled by hand.
 */
class AlarmControlReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmControl.ACTION_SET_ENABLED) return
        if (!intent.hasExtra(AlarmControl.EXTRA_ENABLED)) return
        val enabled = intent.getBooleanExtra(AlarmControl.EXTRA_ENABLED, false)
        val id = intent.getLongExtra(AlarmControl.EXTRA_ALARM_ID, -1L)
        val label = intent.getStringExtra(AlarmControl.EXTRA_LABEL)
        if (id == -1L && label == null) return

        val repository = (context.applicationContext as App).container.alarmRepository
        val useCase = CreateUpdateDeleteAlarmUseCase(context, repository)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val targets = if (id != -1L) listOfNotNull(repository.getAlarmById(id))
                else repository.getAlarms().filter { it.label == label }
                targets.filter { it.enabled != enabled }.forEach {
                    useCase.updateAlarm(it.copy(enabled = enabled))
                }
            } finally {
                pending.finish()
            }
        }
    }
}
