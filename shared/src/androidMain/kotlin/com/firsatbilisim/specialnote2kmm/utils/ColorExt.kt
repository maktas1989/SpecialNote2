package com.firsatbilisim.specialnote2kmm.utils

import androidx.compose.ui.graphics.Color

fun Long.toComposeColor(): Color {
    return Color(this)
}