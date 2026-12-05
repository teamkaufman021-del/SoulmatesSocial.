package com.soulmates.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF18243A)
private val Coral = Color(0xFFE87968)
private val Cream = Color(0xFFFFF9F4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoulmatesApp() }
    }
}

@Composable
private fun SoulmatesApp() {
    var tab by remember { mutableStateOf("Discover") }
    var previewUnlocked by remember { mutableStateOf(false) }
    var selectedInterest by remember { mutableStateOf<String?>(null) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Coral, background = Cream)) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Discover", "Groups", "Messages", "Profile").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item; selectedOption = null },
                            icon = { Text(when (item) { "Discover" -> "⌕"; "Groups" -> "◎"; "Messages" -> "✉"; else -> "●" }) },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { insets ->
            Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text("SOULMATES SOCIAL", color = Coral, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("Find your people.", color = Navy, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Teamwork Makes the Dream Work!", color = Navy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Image(
                    painter = painterResource(id = R.drawable.couple_homepage),
                    contentDescription = "A happy couple enjoying an outdoor sunset together",
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(12.dp))
                Text("Connecting people. Building community.", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                when (tab) {
                    "Discover" -> {
                        Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(20.dp)) {
                                Text("REAL CONNECTIONS START HERE", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Meet people who enjoy the things you do.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Discover profiles, join interest groups, and build your community.", color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Explore interests", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        listOf("🎣  Fishing & outdoors", "🍳  Food & cooking", "🎵  Music & events", "📍  Local community").forEach { interest ->
                            Card(
                                onClick = { selectedInterest = interest },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = if (selectedInterest == interest) Color(0xFFFFE6DF) else Color.White)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(interest, color = Navy)
                                    Text(if (selectedInterest == interest) "Selected ✓" else "Tap to select", color = Coral, fontSize = 12.sp)
                                }
                            }
                        }
                        selectedInterest?.let {
                            Card(Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Interest selected", color = Navy, fontWeight = FontWeight.Bold)
                                    Text(it, color = Navy)
                                    Text("Interest selection is saved for this screen preview only.", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        if (!previewUnlocked) {
                            Button(onClick = { previewUnlocked = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Coral)) {
                                Text("Preview one-time $10 unlock")
                            }
                            Text("Demo only — no payment is collected.", color = Color.Gray, fontSize = 12.sp)
                        } else {
                            Text("Premium preview enabled", color = Navy, fontWeight = FontWeight.Bold)
                        }
                    }
                    "Groups" -> Placeholder("Your communities", listOf("Fishing & Outdoors", "Food & Cooking", "Local Hangouts", "Music & Events"), selectedOption, { selectedOption = it })
                    "Messages" -> Placeholder("Messages", listOf("Your conversations will appear here.", "Connect with someone to start a conversation."), selectedOption, { selectedOption = it })
                    else -> Placeholder("Your profile", listOf("Create your profile", "Add a photo", "Share your interests", "Manage account settings"), selectedOption, { selectedOption = it })
                }
            }
        }
    }
}

@Composable
private fun Placeholder(title: String, rows: List<String>, selectedOption: String?, onRowClick: (String) -> Unit) {
    Text(title, color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    rows.forEach { row ->
        Card(
            onClick = { onRowClick(row) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = CardDefaults.cardColors(containerColor = if (selectedOption == row) Color(0xFFFFE6DF) else Color.White)
        ) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(row, color = Navy, modifier = Modifier.weight(1f))
                Text(if (selectedOption == row) "Selected ✓" else "Tap", color = Coral, fontSize = 12.sp)
            }
        }
    }
    selectedOption?.let {
        Text("Selected: $it", Modifier.padding(top = 12.dp), color = Navy, fontWeight = FontWeight.Bold)
    }
    Text("These are interactive prototype selections. Accounts, photo storage, live messaging, moderation, and payment services still need backend integration.", Modifier.padding(top = 16.dp), color = Color.Gray, fontSize = 12.sp)
}
