package com.example.collegeerp.data.remote

import com.example.collegeerp.data.model.Attendance
import com.example.collegeerp.data.remote.LoginRequest
import com.example.collegeerp.data.model.SubjectAttendance
import com.example.collegeerp.data.model.OverallAttendance
import com.example.collegeerp.data.model.TimetableEntry
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("today-attendance")
    suspend fun getTodayAttendance(@Body req: LoginRequest): List<Attendance>

    @POST("subject-attendance")
    suspend fun getSubjectAttendance(@Body req: LoginRequest): List<SubjectAttendance>

    @POST("overall-attendance")
    suspend fun getOverallAttendance(@Body req: LoginRequest): OverallAttendance

    @POST("timetable")
    suspend fun getTimetable(@Body req: LoginRequest): List<TimetableEntry>

}
