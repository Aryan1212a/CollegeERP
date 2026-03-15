package com.example.collegeerp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.collegeerp.data.model.*
import androidx.lifecycle.viewModelScope
import com.example.collegeerp.data.local.UserPrefs
import com.example.collegeerp.data.model.Attendance
import com.example.collegeerp.data.model.SubjectAttendance
import com.example.collegeerp.data.model.OverallAttendance
import com.example.collegeerp.data.model.TimetableEntry
import com.example.collegeerp.data.remote.LoginRequest
import com.example.collegeerp.data.remote.RetrofitClient
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AttendanceViewModel(
    private val prefs: UserPrefs
) : ViewModel() {
    private var subjectLoaded = false
    private var overallLoaded = false
    private var timetableLoaded = false

    private var erpId = ""
    private var password = ""

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _todayUpdated = MutableStateFlow<Long?>(null)
    val todayUpdated: StateFlow<Long?> = _todayUpdated

    private val _subjectUpdated = MutableStateFlow<Long?>(null)
    val subjectUpdated: StateFlow<Long?> = _subjectUpdated

    private val _overallUpdated = MutableStateFlow<Long?>(null)
    val overallUpdated: StateFlow<Long?> = _overallUpdated

    private val _timetableUpdated = MutableStateFlow<Long?>(null)
    val timetableUpdated: StateFlow<Long?> = _timetableUpdated

    private val _attendance = MutableStateFlow<List<Attendance>>(emptyList())
    val attendance: StateFlow<List<Attendance>> = _attendance

    private val _subjectAttendance =
        MutableStateFlow<List<SubjectAttendance>>(emptyList())
    val subjectAttendance: StateFlow<List<SubjectAttendance>> = _subjectAttendance

    private val _overallAttendance =
        MutableStateFlow<OverallAttendance?>(null)
    val overallAttendance: StateFlow<OverallAttendance?> = _overallAttendance

    private val _timetable =
        MutableStateFlow<List<TimetableEntry>>(emptyList())
    val timetable: StateFlow<List<TimetableEntry>> = _timetable

    init {
        viewModelScope.launch {
            prefs.loginState.collect { (id, pass, logged) ->
                if (logged && id != null && pass != null) {
                    erpId = id
                    password = pass
                    resetLoadedFlags()
                    preloadAttendanceData()
                }
            }
        }
    }

    fun login(id: String, pass: String, remember: Boolean) {
        erpId = id.trim()
        password = pass
        viewModelScope.launch {
            _error.value = null
            if (remember) prefs.saveLogin(erpId, pass) else prefs.clearLogin()
            resetLoadedFlags()
            preloadAttendanceData(force = true)
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefs.clearLogin()
            resetLoadedFlags()
            _attendance.value = emptyList()
            _subjectAttendance.value = emptyList()
            _overallAttendance.value = null
            _timetable.value = emptyList()
        }
    }

    private fun preloadAttendanceData(force: Boolean = false) {
        viewModelScope.launch {
            loadTodayInternal()
            delay(150)
            loadSubjectAttendanceInternal(force = force)
            delay(150)
            loadOverallAttendanceInternal(force = force)
            delay(150)
            loadTimetableInternal(force = force)
        }
    }

    fun refreshAllData() {
        preloadAttendanceData(force = true)
    }

    private fun resetLoadedFlags() {
        subjectLoaded = false
        overallLoaded = false
        timetableLoaded = false
    }

    private fun hasCredentials(): Boolean {
        return erpId.isNotBlank() && password.isNotBlank()
    }

    fun loadAttendance() = viewModelScope.launch {
        loadTodayInternal()
    }

    private suspend fun loadTodayInternal() {
        if (!hasCredentials()) return
        _loading.value = true
        val data = requestWithRetry {
            RetrofitClient.api.getTodayAttendance(
                LoginRequest(erpId, password)
            )
        }
        if (data != null) {
            _attendance.value = data
            _todayUpdated.value = System.currentTimeMillis()
            _error.value = null
        } else {
            _error.value = "Failed to load today attendance"
        }
        _loading.value = false
    }

    fun loadToday() = viewModelScope.launch { loadTodayInternal() }

    fun loadSubjectAttendance(force: Boolean = false) = viewModelScope.launch {
        loadSubjectAttendanceInternal(force)
    }

    private suspend fun loadSubjectAttendanceInternal(force: Boolean = false) {
        if (!hasCredentials()) return
        if (subjectLoaded && !force) return

        _loading.value = true
        val data = requestWithRetry {
            RetrofitClient.api.getSubjectAttendance(
                LoginRequest(erpId, password)
            )
        }
        if (data != null) {
            _subjectAttendance.value = data
            subjectLoaded = true
            _subjectUpdated.value = System.currentTimeMillis()
            _error.value = null
        } else {
            _error.value = "Failed to load subject attendance"
        }
        _loading.value = false
    }


    fun loadOverallAttendance(force: Boolean = false) = viewModelScope.launch {
        loadOverallAttendanceInternal(force)
    }

    private suspend fun loadOverallAttendanceInternal(force: Boolean = false) {
        if (!hasCredentials()) return
        if (overallLoaded && !force) return

        _loading.value = true
        val data = requestWithRetry {
            RetrofitClient.api.getOverallAttendance(
                LoginRequest(erpId, password)
            )
        }
        if (data != null) {
            _overallAttendance.value = data
            overallLoaded = true
            _overallUpdated.value = System.currentTimeMillis()
            _error.value = null
        } else {
            _error.value = "Failed to load overall attendance"
        }
        _loading.value = false
    }


    fun loadTimetable(force: Boolean = false) = viewModelScope.launch {
        loadTimetableInternal(force)
    }

    private suspend fun loadTimetableInternal(force: Boolean = false) {
        if (!hasCredentials()) return
        if (timetableLoaded && !force) return

        _loading.value = true
        val data = requestWithRetry {
            RetrofitClient.api.getTimetable(
                LoginRequest(erpId, password)
            )
        }
        if (data != null) {
            _timetable.value = data
            timetableLoaded = true
            _timetableUpdated.value = System.currentTimeMillis()
            _error.value = null
        } else {
            _error.value = "Failed to load timetable"
        }
        _loading.value = false
    }

    private suspend fun <T> requestWithRetry(
        attempts: Int = 5,
        initialDelayMs: Long = 600,
        maxDelayMs: Long = 2500,
        block: suspend () -> T
    ): T? {
        var delayMs = initialDelayMs
        repeat(attempts) { idx ->
            try {
                return block()
            } catch (e: Exception) {
                val retriable = when (e) {
                    is IOException -> true
                    is HttpException -> e.code() >= 500
                    else -> false
                }
                if (!retriable || idx == attempts - 1) return null
                delay(delayMs)
                delayMs = (delayMs * 2).coerceAtMost(maxDelayMs)
            }
        }
        return null
    }


}
