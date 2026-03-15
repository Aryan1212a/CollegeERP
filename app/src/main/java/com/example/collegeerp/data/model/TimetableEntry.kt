package com.example.collegeerp.data.model

import com.google.gson.annotations.SerializedName

data class TimetableEntry(
    val Day: String,
    val Subject: String,
    val TImeSlot: String,
    val FacultyName: String,
    val ShortName: String
)
