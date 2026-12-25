package com.anishad.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
        setContent {
            NexusScreen()
        }
    }
}

@Composable
fun NexusScreen() {
    val violet = Color(0xFFB18CFF)
    val background = Brush.verticalGradient(
        listOf(Color(0xFF17112E), Color(0xFF090914))
    )

    var command by remember { mutableStateOf("") }
    var response by remember { mutableStateOf<BrainResponse?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = violet,
            secondary = Color(0xFF8D70E8)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "ALISHA NEXUS",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "AUTONOMOUS CENTRAL INTELLIGENCE",
                color = violet,
                fontSize = 11.sp
            )

            Box(
                modifier = Modifier
                    .size(165.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFB18CFF),
                                Color(0xFF6942B8),
                                Color(0xFF21143F)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "NEXUS",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "Your Central Intelligence",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF211B38)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "CENTRAL BRAIN",
                        color = violet,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "NEXUS Brain v1 Connected",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text(
                        "Local command routing is active.",
                        color = Color(0xFFBDB7D8),
                        fontSize = 12.sp
                    )
                }
            }

            CameraEyes()

            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Give ALISHA a command") },
                placeholder = { Text("Example: Check weather") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp)
            )

            Button(
                onClick = {
                    if (command.isNotBlank()) {
                        response = NexusBrain.process(command)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("SEND COMMAND TO NEXUS")
            }

            response?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF302448)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "BRAIN RESPONSE",
                            color = violet,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Department: ${result.department}",
                            color = Color.White
                        )
                        Text(
                            "Capability ID: ${result.capabilityId ?: "N/A"}",
                            color = Color(0xFF80DEEA)
                        )
                        Text(
                            "Capability: ${result.capabilityName ?: "Universal fallback"}",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Command: ${result.understoodCommand}",
                            color = Color.White
                        )
                        Text(
                            "Plan: ${result.actionPlan}",
                            color = Color(0xFFDDD5F0)
                        )
                        Text(
                            if (result.requiresPermission)
                                "Permission required before accessing device features."
                            else
                                "No device permission required for this plan.",
                            color = if (result.requiresPermission)
                                Color(0xFFFFD180)
                            else
                                Color(0xFF9FE3B0),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Text(
                "INTELLIGENCE DEPARTMENTS",
                color = violet,
                fontWeight = FontWeight.Bold
            )

            val departments = listOf(
                "01  Knowledge Intelligence",
                "02  Cyber Security",
                "03  Education Assistant",
                "04  Movie & Anime Studio",
                "05  Weather Intelligence",
                "06  Device Management",
                "07  Research & Innovation",
                "08  Memory & Backup"
            )

            departments.forEach { department ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF211B38)
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        department,
                        color = Color.White,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
            }

            Text(
                "ONE INTELLIGENCE. INFINITE CAPABILITIES.",
                color = Color(0xFF9D8BC4),
                fontSize = 10.sp
            )

            Text(
                "Prototype • Central Brain v1",
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
    }
}
