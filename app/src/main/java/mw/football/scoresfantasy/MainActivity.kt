package mw.football.scoresfantasy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val pitch = Color(0xFF071D18)
private val panel = Color(0xFF102B24)
private val lime = Color(0xFFB8F36B)
private val muted = Color(0xFF9CB5AA)

data class Match(val home: String, val away: String, val score: String, val status: String, val live: Boolean)
data class Player(val name: String, val club: String, val position: String, val price: Double, val points: Int)

private val fixtures = listOf(
    Match("FOMO FC", "Silver Strikers", "1 - 1", "67′", true),
    Match("Nyasa Big Bullets", "Mighty Wanderers", "2 - 0", "Full time", false),
    Match("Karonga United", "Moyale Barracks", "— : —", "Today · 15:00", false),
    Match("Civil Service United", "Creck Sporting", "— : —", "Tomorrow · 14:30", false)
)
private val standings = listOf("Silver Strikers", "Nyasa Big Bullets", "Mighty Wanderers", "Civil Service United", "Karonga United", "Moyale Barracks")
private val players = listOf(
    Player("Peter Banda", "Nyasa Big Bullets", "MID", 9.0, 8),
    Player("Gabadinho Mhango", "Nyasa Big Bullets", "FWD", 10.5, 12),
    Player("Yamikani Chester", "Mighty Wanderers", "FWD", 9.5, 9),
    Player("Chimwemwe Idana", "Silver Strikers", "MID", 8.0, 7),
    Player("Charles Thom", "Silver Strikers", "DEF", 6.5, 6),
    Player("William Thole", "Civil Service United", "GK", 5.0, 5),
    Player("Isaac Kaliati", "Mighty Wanderers", "MID", 7.5, 6),
    Player("Hastings Banda", "Karonga United", "DEF", 5.5, 4)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FootballApp() }
    }
}

@Composable
fun FootballApp() {
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = lime, onPrimary = pitch, background = pitch, surface = panel, onSurface = Color.White, secondary = lime)) {
        Scaffold(containerColor = pitch, bottomBar = {
            NavigationBar(containerColor = panel) {
                val labels = listOf("Scores", "Fantasy", "Table", "Profile")
                val icons = listOf(Icons.Default.SportsSoccer, Icons.Default.EmojiEvents, Icons.Default.Leaderboard, Icons.Default.Home)
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icons[i], label) }, label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = lime, selectedTextColor = lime, indicatorColor = Color(0xFF254438), unselectedIconColor = muted, unselectedTextColor = muted))
                }
            }
        }) { padding ->
            Box(Modifier.padding(padding)) {
                when (tab) { 0 -> ScoresScreen(); 1 -> FantasyScreen(); 2 -> TableScreen(); else -> ProfileScreen() }
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text("MALAWI FOOTBALL", color = lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = muted, fontSize = 13.sp)
    }
}

@Composable
fun ScoresScreen() {
    var filter by remember { mutableStateOf("All") }
    Column(Modifier.fillMaxSize()) {
        Header("Match centre", "Follow the action across Malawi")
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("All", "Live", "Fixtures", "Results").forEach { f ->
                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = lime, selectedLabelColor = pitch))
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("TNM SUPER LEAGUE", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
            items(fixtures.filter { when (filter) { "Live" -> it.live; "Fixtures" -> it.score.contains("—"); "Results" -> it.status == "Full time"; else -> true } }) { MatchCard(it) }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("More competitions coming", color = lime, fontWeight = FontWeight.Bold)
                        Text("Additional Malawian competitions will be added as verified fixtures and match data become available.", color = muted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MatchCard(match: Match) {
    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TNM SUPER LEAGUE", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(if (match.live) "● LIVE · ${match.status}" else match.status, color = if (match.live) lime else muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(match.home, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(match.score, color = lime, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(match.away, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }
            if (match.live) Text("Match events and statistics will appear here", color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
fun FantasyScreen() {
    val selected = remember { mutableStateListOf<Player>() }
    var captain by remember { mutableStateOf("") }
    val budget = 100.0
    val spent = selected.sumOf { it.price }
    val points = selected.sumOf { it.points } + (selected.firstOrNull { it.name == captain }?.points ?: 0)
    Column(Modifier.fillMaxSize()) {
        Header("Fantasy manager", "Build your Malawi Super League squad")
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox("BUDGET LEFT", "£${"%.1f".format(budget - spent)}", Modifier.weight(1f))
            StatBox("SQUAD", "${selected.size}/11", Modifier.weight(1f))
            StatBox("POINTS", "$points", Modifier.weight(1f))
        }
        Text("PLAYER MARKET", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(20.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(players) { p ->
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${p.club} · ${p.position} · ${p.points} pts", color = muted, fontSize = 11.sp)
                        }
                        Text("£${p.price}", color = lime, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 6.dp))
                        if (selected.contains(p)) Text("REMOVE", color = lime, fontSize = 11.sp, modifier = Modifier.clickable { selected.remove(p); if (captain == p.name) captain = "" }.padding(8.dp))
                        else TextButton(onClick = { if (selected.size < 11 && spent + p.price <= budget) selected.add(p) }) { Text("ADD") }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = panel), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("CAPTAIN PICK", color = lime, fontWeight = FontWeight.Bold)
                        Text("Choose a captain from your selected players.", color = muted, fontSize = 12.sp)
                        selected.forEach { p -> TextButton(onClick = { captain = p.name }) { Text(if (captain == p.name) "★ ${p.name} (Captain)" else p.name) } }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = lime, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
    }
}

@Composable
fun TableScreen() {
    Column(Modifier.fillMaxSize()) {
        Header("League table", "TNM Super League · Sample standings")
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("POS", color = muted, modifier = Modifier.width(42.dp), fontSize = 11.sp)
            Text("CLUB", color = muted, modifier = Modifier.weight(1f), fontSize = 11.sp)
            Text("PTS", color = muted, fontSize = 11.sp)
        }
        standings.forEachIndexed { index, club ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp).background(panel, RoundedCornerShape(10.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${index + 1}", color = lime, modifier = Modifier.width(26.dp), fontWeight = FontWeight.Bold)
                Text(club, color = Color.White, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("${42 - index * 3}", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Text("Illustrative data only — connect an official data source before publishing.", color = muted, fontSize = 11.sp, modifier = Modifier.padding(20.dp))
    }
}

@Composable
fun ProfileScreen() {
    Column(Modifier.fillMaxSize()) {
        Header("Your account", "Football Scores & Fantasy")
        Card(Modifier.padding(16.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = panel)) {
            Column(Modifier.padding(20.dp)) {
                Box(Modifier.size(58.dp).background(lime, CircleShape), contentAlignment = Alignment.Center) { Text("⚽", fontSize = 28.sp) }
                Spacer(Modifier.height(12.dp))
                Text("Welcome, manager", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Sign-in, saved teams and private leagues will be enabled when the backend is connected.", color = muted, fontSize = 13.sp)
            }
        }
    }
}
