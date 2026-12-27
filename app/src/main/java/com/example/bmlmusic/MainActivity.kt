package com.example.bmlmusic

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

val BgBlack = Color(0xFF121212)
val CardDark = Color(0xFF212121)
val SpotifyGreen = Color(0xFF1DB954)
val TextPrimary = Color.White
val TextSecondary = Color(0xFFB3B3B3)

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
    val streamUrl: String
)

data class Playlist(
    val name: String,
    val songs: MutableList<Song> = mutableListOf()
)

class MainActivity : ComponentActivity() {
    private lateinit var exoPlayer: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exoPlayer = ExoPlayer.Builder(this).build()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgBlack,
                    primary = SpotifyGreen
                )
            ) {
                BmlMusicApp(exoPlayer = exoPlayer)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer.release()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmlMusicApp(exoPlayer: ExoPlayer) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val allSongs = remember {
        listOf(
            Song("1", "Sample Track 1", "BML Music", "3:45", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
            Song("2", "Sample Track 2", "BML Music", "4:12", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
            Song("3", "Sample Track 3", "BML Music", "3:20", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
        )
    }

    val playlists = remember { mutableStateListOf(Playlist("My Favorites")) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    var sleepTimerMinutes by remember { mutableStateOf<Int?>(null) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    LaunchedEffect(sleepTimerMinutes, isPlaying) {
        val mins = sleepTimerMinutes
        if (mins != null && mins > 0 && isPlaying) {
            delay(mins * 60_000L)
            exoPlayer.pause()
            isPlaying = false
            sleepTimerMinutes = null
            Toast.makeText(context, "Sleep timer finished - Music paused", Toast.LENGTH_SHORT).show()
        }
    }

    fun playSong(song: Song) {
        currentSong = song
        val item = MediaItem.fromUri(song.streamUrl)
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        exoPlayer.play()
        isPlaying = true
    }

    fun togglePlayPause() {
        if (isPlaying) {
            exoPlayer.pause()
            isPlaying = false
        } else if (currentSong != null) {
            exoPlayer.play()
            isPlaying = true
        }
    }

    Scaffold(
        containerColor = BgBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (selectedTab) {
                            0 -> "BML Music"
                            1 -> "Search YouTube"
                            else -> "Your Library"
                        },
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                actions = {
                    IconButton(onClick = { showTimerDialog = true }) {
                        Icon(
                            Icons.Default.Bedtime,
                            contentDescription = "Sleep Timer",
                            tint = if (sleepTimerMinutes != null) SpotifyGreen else TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgBlack)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.background(Color(0xFF000000))) {
                currentSong?.let { song ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CardDark)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = SpotifyGreen)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                buildString {
                                    append(song.artist)
                                    sleepTimerMinutes?.let { append(" • Timer: ${it}m") }
                                },
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { togglePlayPause() }) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = TextPrimary
                            )
                        }
                    }
                }

                NavigationBar(containerColor = BgBlack) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SpotifyGreen, selectedTextColor = SpotifyGreen)
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        label = { Text("Search") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SpotifyGreen, selectedTextColor = SpotifyGreen)
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Library") },
                        label = { Text("Library") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = SpotifyGreen, selectedTextColor = SpotifyGreen)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    Text("Recommended", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(allSongs) { song ->
                            SongRow(
                                song = song,
                                onPlay = { playSong(song) },
                                onAddToPlaylist = {
                                    playlists.firstOrNull()?.songs?.add(song)
                                    Toast.makeText(context, "Added to ${playlists.first().name}", Toast.LENGTH_SHORT).show()
                                },
                                onDownload = {
                                    Toast.makeText(context, "Connect youtubedl-android for offline MP3 downloads", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
                1 -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search songs, artists...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    val filtered = allSongs.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                                it.artist.contains(searchQuery, ignoreCase = true)
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered) { song ->
                            SongRow(
                                song = song,
                                onPlay = { playSong(song) },
                                onAddToPlaylist = {
                                    playlists.firstOrNull()?.songs?.add(song)
                                    Toast.makeText(context, "Added to ${playlists.first().name}", Toast.LENGTH_SHORT).show()
                                },
                                onDownload = {
                                    Toast.makeText(context, "Connect youtubedl-android for offline MP3 downloads", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
                2 -> {
                    Button(
                        onClick = { showNewPlaylistDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text("Create New Playlist", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(playlists) { pl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CardDark)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.QueueMusic, contentDescription = null, tint = SpotifyGreen)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(pl.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("${pl.songs.size} songs", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimerDialog) {
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            title = { Text("Sleep Timer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 15, 30, 60).forEach { mins ->
                        TextButton(
                            onClick = {
                                sleepTimerMinutes = mins
                                showTimerDialog = false
                                Toast.makeText(context, "Music will stop in $mins minutes", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$mins minutes", color = TextPrimary)
                        }
                    }
                    if (sleepTimerMinutes != null) {
                        TextButton(
                            onClick = {
                                sleepTimerMinutes = null
                                showTimerDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Turn off timer", color = Color(0xFFFF5555))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimerDialog = false }) { Text("Close") }
            }
        )
    }

    if (showNewPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            title = { Text("New Playlist") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPlaylistName.isNotBlank()) {
                        playlists.add(Playlist(newPlaylistName.trim()))
                        newPlaylistName = ""
                    }
                    showNewPlaylistDialog = false
                }) { Text("Create", color = SpotifyGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SongRow(
    song: Song,
    onPlay: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDownload: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardDark)
            .clickable { onPlay() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF333333)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = SpotifyGreen)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("${song.artist} • ${song.duration}", color = TextSecondary, fontSize = 12.sp)
        }
        IconButton(onClick = onAddToPlaylist) {
            Icon(Icons.Default.PlaylistAdd, contentDescription = "Add to playlist", tint = TextSecondary)
        }
        IconButton(onClick = onDownload) {
            Icon(Icons.Default.Download, contentDescription = "Download", tint = TextSecondary)
        }
    }
}
