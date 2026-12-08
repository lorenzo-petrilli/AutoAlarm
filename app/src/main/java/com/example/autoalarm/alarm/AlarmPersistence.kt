package com.example.AutoAlarm.alarm

import android.content.Context

class AlarmPersistence(context: Context) {
    private val prefs = context.getSharedPreferences("alarms", Context.MODE_PRIVATE)

    fun saveAlarm(alarmId: Int, time: Long) {
        prefs.edit().putLong("alarm_$alarmId", time).apply()
    }

    fun getAlarmIds(): List<Int> {
        return prefs.all.keys
            .filter { it.startsWith("alarm_") }
            .mapNotNull { it.removePrefix("alarm_").toIntOrNull() }
    }
    
    fun getAlarmTime(alarmId: Int): Long {
        return prefs.getLong("alarm_$alarmId", 0)
    }
    
    fun deleteAlarm(alarmId: Int) {
        prefs.edit().remove("alarm_$alarmId").apply()
    }
    
    fun clearAllAlarms() {
        prefs.edit().clear().apply()
    }

    // Sequenza di sveglie in sospeso: orari assoluti in millis e indice
    // della prossima da inviare. Le chiavi non iniziano con "alarm_",
    // quindi non interferiscono con getAlarmIds().
    fun savePendingAlarms(times: List<Long>, currentIndex: Int) {
        prefs.edit()
            .putString("pending_times", times.joinToString(","))
            .putInt("pending_index", currentIndex)
            .apply()
    }

    fun getPendingAlarms(): List<Long> {
        val raw = prefs.getString("pending_times", null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").mapNotNull { it.toLongOrNull() }
    }

    fun getPendingIndex(): Int {
        return prefs.getInt("pending_index", 0)
    }

    fun clearPendingAlarms() {
        prefs.edit()
            .remove("pending_times")
            .remove("pending_index")
            .apply()
    }
} 