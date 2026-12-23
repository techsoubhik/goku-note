package com.goku.note

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NoteScreen()
                }
            }
        }
    }
}

private fun loadNotes(context: Context): List<String> {
    val prefs = context.getSharedPreferences("goku_notes", Context.MODE_PRIVATE)
    val raw = prefs.getString("notes", "") ?: ""
    return if (raw.isEmpty()) emptyList() else raw.split("\u0001")
}

private fun saveNotes(context: Context, notes: List<String>) {
    val prefs = context.getSharedPreferences("goku_notes", Context.MODE_PRIVATE)
    prefs.edit().putString("notes", notes.joinToString("\u0001")).apply()
}

@Composable
fun NoteScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val notes = remember { mutableStateListOf<String>().apply { addAll(loadNotes(context)) } }
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text("Goku Note", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Write a note") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (text.isNotBlank()) {
                    notes.add(0, text.trim())
                    saveNotes(context, notes)
                    text = ""
                }
            }) {
                Text("Add")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes.toList()) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(note, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            notes.remove(note)
                            saveNotes(context, notes)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}
