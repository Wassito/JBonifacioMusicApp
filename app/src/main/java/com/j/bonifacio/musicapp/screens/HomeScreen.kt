package com.j.bonifacio.musicapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.j.bonifacio.musicapp.data.Album
import com.j.bonifacio.musicapp.data.RetrofitInstance

val Purple = Color(0xFF7C4DFF)
val DarkBg = Color(0xFF1A1A2E)

@Composable
fun HomeScreen(onAlbumClick: (String) -> Unit) {
    var albums by remember { mutableStateOf<List<Album>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var currentAlbum by remember { mutableStateOf<Album?>(null) }

    LaunchedEffect(Unit) {
        try {
            albums = RetrofitInstance.api.getAlbums()
            currentAlbum = albums.firstOrNull()
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(bottom = 80.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Purple, Color(0xFFF5F5F5))))
                        .padding(24.dp)
                ) {
                    Column {
                        Text("Good Morning!", color = Color.White, fontSize = 14.sp)
                        Text("Abraham Moreno", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text("Albums", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
                if (isLoading) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Purple)
                    }
                } else if (error != null) {
                    Text("Error: $error", color = Color.Red, modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(albums) { album ->
                            AlbumCard(album = album, onClick = { onAlbumClick(album.id) })
                        }
                    }
                }
            }

            item {
                Text("Recently Played", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
            }

            items(albums) { album ->
                RecentlyPlayedItem(album = album, onClick = { onAlbumClick(album.id) })
            }
        }

        currentAlbum?.let {
            MiniPlayer(album = it, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
fun AlbumCard(album: Album, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(180.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = album.cover,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))))
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
            Text(album.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(album.artist, color = Color.LightGray, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                .size(36.dp).clip(CircleShape).background(Purple),
            contentAlignment = Alignment.Center
        ) {
            Text("▶", color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun RecentlyPlayedItem(album: Album, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = album.cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(album.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${album.artist} • Popular Song", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun MiniPlayer(album: Album, modifier: Modifier = Modifier) {
    var isPlaying by remember { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBg)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = album.cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(album.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(album.artist, color = Color.LightGray, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isPlaying) "⏸" else "▶", fontSize = 16.sp)
            }
        }
    }
}