package com.example.collegeerp.ui.screens.login

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var id by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        TextField(id, { id = it }, label = { Text("ERP ID") })
        TextField(pw, { pw = it }, label = { Text("Password") })
        Button(onClick = onLoginSuccess) {
            Text("Login")
        }
    }
}
