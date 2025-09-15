package com.firsatbilisim.specialnote2kmm.design

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

val FabButtonColor = Color(0xFFFF6F00)

const val NoteRedOrangeHex = 0xffffab91L
const val NoteRedPinkHex = 0xfff48fb1L
const val NoteBabyBlueHex = 0xff81deeaL
const val NoteVioletHex = 0xffcf94daL
const val NoteLightGreenHex = 0xffe7ed9bL

val NoteColors = listOf(
    NoteRedOrangeHex,
    NoteRedPinkHex,
    NoteBabyBlueHex,
    NoteVioletHex,
    NoteLightGreenHex
)

fun generateRandomNoteColorHex(): Long {
    return NoteColors[Random.nextInt(NoteColors.size)]
}

val LightColorScheme = lightColorScheme(
    primary = FabButtonColor,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black
)

val DarkColorScheme = darkColorScheme(
    primary = FabButtonColor,
    onPrimary = Color.White,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White
)