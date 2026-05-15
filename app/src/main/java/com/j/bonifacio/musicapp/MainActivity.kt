package com.j.bonifacio.musicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.LocalImageLoader
import com.j.bonifacio.musicapp.data.buildImageLoader
import com.j.bonifacio.musicapp.screens.DetailScreen
import com.j.bonifacio.musicapp.screens.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(
                LocalImageLoader provides buildImageLoader(applicationContext)
            ) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(onAlbumClick = { id ->
                            navController.navigate("detail/$id")
                        })
                    }
                    composable("detail/{id}") { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id") ?: ""
                        DetailScreen(albumId = id, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}