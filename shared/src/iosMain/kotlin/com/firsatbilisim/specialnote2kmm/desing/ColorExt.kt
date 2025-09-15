package com.firsatbilisim.specialnote2kmm.desing

import platform.UIKit.UIColor

fun Long.toUIColor(): UIColor {
    val red = ((this shr 16) and 0xFF).toDouble() / 255.0
    val green = ((this shr 8) and 0xFF).toDouble() / 255.0
    val blue = (this and 0xFF).toDouble() / 255.0
    val alpha = ((this shr 24) and 0xFF).toDouble() / 255.0

    return UIColor(
        red = red,
        green = green,
        blue = blue,
        alpha = alpha
    )
}