package com.marcosanz.firmo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
