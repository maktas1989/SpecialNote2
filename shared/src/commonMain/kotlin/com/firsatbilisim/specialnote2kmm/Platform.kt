package com.firsatbilisim.specialnote2kmm

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform