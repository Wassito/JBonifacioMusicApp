package com.j.bonifacio.musicapp.data

import java.io.Serializable

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val cover: String,
    val description: String
) : Serializable