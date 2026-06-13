package com.studyminder.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studyminder.data.model.Rank
import com.studyminder.data.model.Schedule
import com.studyminder.data.model.ScheduleStatus
import com.studyminder.data.model.Subject
import com.studyminder.service.RankNotifier

class StudyRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        context.getSharedPreferences("studyminder_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_SUBJECTS = "subjects"
        private const val KEY_SCHEDULES = "schedules"
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_TOTAL_MARK_DONE = "total_mark_done"
        private const val KEY_LAST_NOTIFIED_RANK = "last_notified_rank_ordinal"

        @Volatile
        private var INSTANCE: StudyRepository? = null

        fun getInstance(context: Context): StudyRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: StudyRepository(context.applicationContext).also { INSTANCE = it }
            }
    }

    // --- User ---
    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""
    fun setUserName(name: String) = prefs.edit().putString(KEY_USER_NAME, name).apply()
    fun isOnboarded(): Boolean = prefs.getBoolean(KEY_ONBOARDED, false)
    fun setOnboarded() = prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()

    // --- Subjects ---
    fun getSubjects(): List<Subject> {
        val json = prefs.getString(KEY_SUBJECTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Subject>>() {}.type
        return try { gson.fromJson(json, type) } catch (e: Exception) { emptyList() }
    }

    fun saveSubject(subject: Subject) {
        val list = getSubjects().toMutableList()
        val index = list.indexOfFirst { it.id == subject.id }
        if (index >= 0) list[index] = subject else list.add(subject)
        prefs.edit().putString(KEY_SUBJECTS, gson.toJson(list)).apply()
    }

    fun deleteSubject(subjectId: String) {
        val list = getSubjects().toMutableList().filter { it.id != subjectId }
        prefs.edit().putString(KEY_SUBJECTS, gson.toJson(list)).apply()
    }

    fun getSubjectById(id: String): Subject? = getSubjects().find { it.id == id }

    // --- Schedules ---
    fun getSchedules(): List<Schedule> {
        val json = prefs.getString(KEY_SCHEDULES, null) ?: return emptyList()
        val type = object : TypeToken<List<Schedule>>() {}.type
        return try { gson.fromJson(json, type) } catch (e: Exception) { emptyList() }
    }

    fun saveSchedule(schedule: Schedule) {
        val list = getSchedules().toMutableList()
        val index = list.indexOfFirst { it.id == schedule.id }
        if (index >= 0) list[index] = schedule else list.add(schedule)
        prefs.edit().putString(KEY_SCHEDULES, gson.toJson(list)).apply()
    }

    fun deleteSchedule(scheduleId: String) {
        val list = getSchedules().filter { it.id != scheduleId }
        prefs.edit().putString(KEY_SCHEDULES, gson.toJson(list)).apply()
    }

    fun getScheduleById(id: String): Schedule? = getSchedules().find { it.id == id }

    fun markScheduleDone(scheduleId: String) {
        val schedule = getScheduleById(scheduleId) ?: return
        if (schedule.status != ScheduleStatus.DONE) {
            saveSchedule(schedule.copy(status = ScheduleStatus.DONE))
            awardMarkAsDonePoint()
        }
    }

    fun markScheduleMissed(scheduleId: String) {
        val schedule = getScheduleById(scheduleId) ?: return
        if (schedule.status == ScheduleStatus.UPCOMING) {
            saveSchedule(schedule.copy(status = ScheduleStatus.MISSED))
        }
    }

    fun acknowledgeSchedule(scheduleId: String) {
        val schedule = getScheduleById(scheduleId) ?: return
        saveSchedule(schedule.copy(isAcknowledged = true))
    }

    fun getUpcomingSchedules(): List<Schedule> {
        val now = System.currentTimeMillis()
        return getSchedules()
            .filter { it.status == ScheduleStatus.UPCOMING }
            .sortedBy { it.dateTimeMillis }
    }

    fun checkAndMarkMissed() {
        val now = System.currentTimeMillis()
        getSchedules()
            .filter { it.status == ScheduleStatus.UPCOMING && it.dateTimeMillis < now }
            .forEach { markScheduleMissed(it.id) }
    }

    // --- Rank / Mark As Done points ---

    /**
     * Total number of "Mark As Done" actions ever performed by the user.
     * This persists independently of the schedules list, so deleting a
     * completed schedule does NOT remove the earned point.
     */
    fun getTotalMarkAsDone(): Int = prefs.getInt(KEY_TOTAL_MARK_DONE, 0)

    private fun setTotalMarkAsDone(value: Int) {
        prefs.edit().putInt(KEY_TOTAL_MARK_DONE, value).apply()
    }

    private fun getLastNotifiedRankOrdinal(): Int = prefs.getInt(KEY_LAST_NOTIFIED_RANK, -1)

    private fun setLastNotifiedRankOrdinal(ordinal: Int) {
        prefs.edit().putInt(KEY_LAST_NOTIFIED_RANK, ordinal).apply()
    }

    /** Marks the currently displayed rank as "seen" so it won't trigger another notification. */
    fun acknowledgeCurrentRank() {
        val current = Rank.forPoints(getTotalMarkAsDone())
        setLastNotifiedRankOrdinal(current?.ordinal ?: -1)
    }

    /** Awards 1 permanent point for a "Mark As Done" action and fires a rank-up notification if applicable. */
    private fun awardMarkAsDonePoint() {
        val newTotal = getTotalMarkAsDone() + 1
        setTotalMarkAsDone(newTotal)

        val newRank = Rank.forPoints(newTotal)
        if (newRank != null && newRank.ordinal > getLastNotifiedRankOrdinal()) {
            setLastNotifiedRankOrdinal(newRank.ordinal)
            RankNotifier.showRankUpNotification(appContext, newRank)
        }
    }
}
