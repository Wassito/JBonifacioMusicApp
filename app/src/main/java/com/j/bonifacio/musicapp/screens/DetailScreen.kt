package com.j.bonifacio.musicapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@Composable
fun DetailScreen(albumId: String, onBack: () -> Unit) {
    var album by remember { mutableStateOf<Album?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    LaunchedEffect(albumId) {
        try {
            album = RetrofitInstance.api.getAlbumById(albumId)
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Purple)
        }
        return
    }

    if (error != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: $error", color = Color.Red)
        }
        return
    }

    album?.let { a ->
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp)) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(280.dp)) {
                        AsyncImage(
                            model = a.image,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color(0x887C4DFF), Color(0xCC7C4DFF))))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f))
                                    .clickable { onBack() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("←", color = Color.White, fontSize = 18.sp)
                            }
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("♡", color = Color.White, fontSize = 18.sp)
                            }
                        }
                        Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                            Text(a.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(a.artist, color = Color.LightGray, fontSize = 14.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Purple),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("▶", color = Color.White, fontSize = 18.sp)
                                }
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("⇄", color = Color.White, fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("About this album", color = Purple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(a.description, fontSize = 14.sp, color = Color.DarkGray)
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFFEDE7F6)).padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Artist: ${a.artist}", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                items(10) { index ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = a.image,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("${a.title} • Track ${index + 1}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(a.artist, color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            MiniPlayer(album = a, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}