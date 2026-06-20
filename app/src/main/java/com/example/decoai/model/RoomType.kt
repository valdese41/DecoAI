package com.example.decoai.model

data class RoomType(

    val id: Int,

    val name: String
)

val roomTypes = listOf(

    RoomType(
        1,
        "Sala de estar"
    ),

    RoomType(
        2,
        "Dormitorio"
    ),

    RoomType(
        3,
        "Cocina"
    ),

    RoomType(
        4,
        "Baño"
    ),

    RoomType(
        5,
        "Comedor"
    )
)