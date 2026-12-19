package com.anishad.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioScreen() }
    }
}

@Composable
fun StudioScreen() {
    var prompt by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf("Fast") }
    val bg = Brush.verticalGradient(listOf(Color(0xFF15122D), Color(0xFF090914)))
    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(
            modifier = Modifier.fillMaxSize().background(bg).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("AlishaD AI Studio", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Create your own anime world", color = Color(0xFFBDB7E8), fontSize = 15.sp)
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF211D3D)), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Describe your scene", color = Color.White, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.fillMaxWidth().height(130.dp),
                        placeholder = { Text("A magical anime city under the stars...") },
                        minLines = 4
                    )
                    Text("Video quality", color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Fast", "High").forEach { option ->
                            FilterChip(selected = quality == option, onClick = { quality = option }, label = { Text(option) })
                        }
                    }
                    Button(onClick = { }, modifier = Modifier.fillMaxWidth()) {
                        Text("Create video")
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF211D3D)), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your creations", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Your generated videos will appear here.", color = Color(0xFFBDB7E8))
                }
            }
            Spacer(Modifier.weight(1f))
            Text("Prototype preview • AI video generation is not connected yet", color = Color(0xFF9A95B8), fontSize = 11.sp)
        }
    }
}
