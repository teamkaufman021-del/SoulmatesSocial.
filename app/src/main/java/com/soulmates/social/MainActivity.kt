package com.soulmates.social

import android.os.Bundle
import android.net.Uri
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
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

private data class DemoProfile(
    val name: String,
    val age: Int,
    val location: String,
    val about: String,
    val interests: String,
    val likesYou: Boolean
)

private val demoProfiles = listOf(
    DemoProfile("Taylor", 38, "Nearby", "Enjoys weekend adventures, good food, and meaningful conversations.", "Outdoors • Cooking • Music", true),
    DemoProfile("Jordan", 41, "Nearby", "Usually happiest exploring somewhere new or spending time with friends.", "Travel • Music • Community", false),
    DemoProfile("Casey", 36, "Nearby", "Looking for a genuine connection and someone to share life's little moments.", "Fishing • Outdoors • Family", true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoulmatesApp() }
    }
}

@Composable
private fun SoulmatesApp() {
    val context = LocalContext.current
    val preferenceStore = remember { context.getSharedPreferences("soulmates_preferences", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Discover") }
    var previewUnlocked by remember { mutableStateOf(false) }
    var selectedInterests by remember { mutableStateOf(preferenceStore.getStringSet("selected_interests", null)?.toSet() ?: preferenceStore.getString("selected_interest", null)?.let { setOf(it) } ?: emptySet()) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var profileIndex by remember { mutableIntStateOf(0) }
    var likedProfiles by remember { mutableStateOf(setOf<String>()) }
    var matchedProfiles by remember { mutableStateOf(setOf<String>()) }
    var matchNotice by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Coral, background = Cream)) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Discover", "Matches", "Groups", "Messages", "Profile").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item; selectedOption = null; matchNotice = null },
                            icon = { Text(when (item) { "Discover" -> "⌕"; "Matches" -> "♥"; "Groups" -> "◎"; "Messages" -> "✉"; else -> "●" }) },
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
                                Text("Browse profiles, like someone you're interested in, and find out when the interest is mutual.", color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Discover people", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Like or pass on each sample profile. A match appears when interest is mutual.", color = Color.Gray, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        if (profileIndex < demoProfiles.size) {
                            val profile = demoProfiles[profileIndex]
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                                    Box(Modifier.fillMaxWidth().height(125.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        Text("♡", color = Coral, fontSize = 64.sp)
                                    }
                                    Text("${profile.name}, ${profile.age}", color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                    Text(profile.location, color = Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    Text(profile.about, color = Navy)
                                    Spacer(Modifier.height(8.dp))
                                    Text(profile.interests, color = Color.DarkGray, fontSize = 13.sp)
                                    Spacer(Modifier.height(16.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { profileIndex++ },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Pass") }
                                        Button(
                                            onClick = {
                                                likedProfiles = likedProfiles + profile.name
                                                if (profile.likesYou) {
                                                    matchedProfiles = matchedProfiles + profile.name
                                                    matchNotice = "It's a match with ${profile.name}! You both liked each other."
                                                } else {
                                                    matchNotice = "You liked ${profile.name}. If they like you too, you'll match."
                                                }
                                                profileIndex++
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = Coral)
                                        ) { Text("♥ Like") }
                                    }
                                }
                            }
                        } else {
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("You've seen all sample profiles.", color = Navy, fontWeight = FontWeight.Bold)
                                    Text("Check Matches or reset the demo to browse again.", color = Color.Gray, fontSize = 13.sp)
                                    Button(onClick = { profileIndex = 0; matchNotice = null }, colors = ButtonDefaults.buttonColors(containerColor = Coral)) {
                                        Text("Browse again")
                                    }
                                }
                            }
                        }
                        matchNotice?.let {
                            Card(Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE6DF))) {
                                Text(it, Modifier.padding(14.dp), color = Navy, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Explore interests", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        listOf("🎣  Fishing & outdoors", "🍳  Food & cooking", "🎵  Music & events", "📍  Local community").forEach { interest ->
                            Card(
                                onClick = { selectedInterests = if (interest in selectedInterests) selectedInterests - interest else selectedInterests + interest; preferenceStore.edit().putStringSet("selected_interests", selectedInterests.toSet()).remove("selected_interest").apply() },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = if (interest in selectedInterests) Color(0xFFFFE6DF) else Color.White)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(interest, color = Navy)
                                    Text(if (interest in selectedInterests) "Selected ✓" else "Tap to select", color = Coral, fontSize = 12.sp)
                                }
                            }
                        }
                        if (selectedInterests.isNotEmpty()) {
                            Card(Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Your selected interests", color = Navy, fontWeight = FontWeight.Bold)
                                    selectedInterests.sorted().forEach { Text(it, color = Navy) }
                                    Text("Your selections are saved on this phone. Tap an item again to remove it.", color = Color.Gray, fontSize = 12.sp)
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
                        Text("Demo profiles only. Real member profiles, sign-in, and server-based matching still need backend integration.", Modifier.padding(top = 16.dp), color = Color.Gray, fontSize = 12.sp)
                    }
                    "Matches" -> {
                        Text("Your matches", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("When two members like each other, they'll appear here.", color = Color.Gray, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        if (matchedProfiles.isEmpty()) {
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Text("No matches yet. Visit Discover and like a profile to try the matching demo.", Modifier.padding(18.dp), color = Navy)
                            }
                        } else {
                            matchedProfiles.forEach { name ->
                                Card(Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("♥  $name", color = Navy, fontWeight = FontWeight.Bold)
                                        Text("It's a match!", color = Coral, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text("Messaging between real members will require the app's secure backend.", Modifier.padding(top = 12.dp), color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    "Groups" -> CommunityPicker()
                    "Messages" -> Placeholder("Messages", listOf("Your conversations will appear here.", "Connect with someone to start a conversation."), selectedOption, { selectedOption = it })
                    else -> ProfileEditor()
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



@Composable
private fun CommunityPicker() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("soulmates_preferences", android.content.Context.MODE_PRIVATE) }
    var selectedCommunity by remember { mutableStateOf(prefs.getString("selected_community", null)) }
    val communities = listOf("Fishing & Outdoors", "Food & Cooking", "Local Hangouts", "Music & Events")
    Text("Your communities", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("Choose a community to join. Your choice will stay saved on this phone.", color = Color.Gray, fontSize = 13.sp)
    communities.forEach { community ->
        Card(
            onClick = {
                selectedCommunity = community
                prefs.edit().putString("selected_community", community).apply()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedCommunity == community) Color(0xFFFFE6DF) else Color.White
            )
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(community, color = Navy, modifier = Modifier.weight(1f))
                Text(if (selectedCommunity == community) "Saved ✓" else "Join", color = Coral, fontSize = 12.sp)
            }
        }
    }
    selectedCommunity?.let {
        Card(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Text("Your community: $it", Modifier.padding(16.dp), color = Navy, fontWeight = FontWeight.Bold)
        }
    }
    Text(
        "This saves your selection on this device. Shared community membership across users requires the app's online backend.",
        Modifier.padding(top = 16.dp),
        color = Color.Gray, fontSize = 12.sp
    )
}


@Composable
private fun ProfileEditor() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("soulmates_profile", android.content.Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var age by remember { mutableStateOf(prefs.getString("age", "") ?: "") }
    var location by remember { mutableStateOf(prefs.getString("location", "") ?: "") }
    var about by remember { mutableStateOf(prefs.getString("about", "") ?: "") }
    var interests by remember { mutableStateOf(prefs.getString("interests", "") ?: "") }
    var photoUri by remember { mutableStateOf(prefs.getString("photo_uri", "") ?: "") }
    var message by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // The selected image can still be previewed for this session.
            }
            photoUri = uri.toString()
            prefs.edit().putString("photo_uri", photoUri).apply()
            message = "Photo selected. Tap Save Profile to finish."
        }
    }

    Text("Your profile", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    Text("Create a profile so other members can learn about you.", color = Color.Gray, fontSize = 13.sp)
    Spacer(Modifier.height(14.dp))

    if (photoUri.isNotBlank()) {
        AndroidView(
            factory = { viewContext -> ImageView(viewContext).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageURI(Uri.parse(photoUri))
            } },
            update = { it.setImageURI(Uri.parse(photoUri)) },
            modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp))
        )
    } else {
        Box(
            Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(18.dp)),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text("Add a profile photo", color = Color.Gray)
        }
    }
    OutlinedButton(
        onClick = { photoPicker.launch(arrayOf("image/*")) },
        modifier = Modifier.fillMaxWidth()
    ) { Text(if (photoUri.isBlank()) "Choose a photo" else "Change photo") }

    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = name, onValueChange = { name = it },
        label = { Text("Name") }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = age, onValueChange = { age = it.filter(Char::isDigit).take(3) },
        label = { Text("Age (18 or older)") }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = location, onValueChange = { location = it },
        label = { Text("City or area") }, singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = about, onValueChange = { about = it },
        label = { Text("About me") }, minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = interests, onValueChange = { interests = it },
        label = { Text("Interests (fishing, music, cooking...)") },
        minLines = 2, modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))
    Button(
        onClick = {
            val parsedAge = age.toIntOrNull()
            if (name.isBlank() || parsedAge == null || location.isBlank()) {
                message = "Please enter your name, age, and city or area."
            } else if (parsedAge < 18) {
                message = "Soulmates Social is for adults 18 and older."
            } else {
                prefs.edit()
                    .putString("name", name.trim())
                    .putString("age", age)
                    .putString("location", location.trim())
                    .putString("about", about.trim())
                    .putString("interests", interests.trim())
                    .putString("photo_uri", photoUri)
                    .apply()
                message = "Profile saved on this device."
            }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Coral)
    ) { Text("Save Profile") }
    if (message.isNotBlank()) {
        Text(message, modifier = Modifier.padding(top = 10.dp), color = Navy, fontWeight = FontWeight.Bold)
    }
    Text(
        "This prototype saves your profile on this phone. Online accounts, cloud photo storage, and showing profiles to other members still need secure backend services.",
        modifier = Modifier.padding(top = 16.dp),
        color = Color.Gray, fontSize = 12.sp
    )
}
