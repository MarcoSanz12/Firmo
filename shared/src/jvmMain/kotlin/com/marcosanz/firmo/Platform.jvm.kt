package com.marcosanz.firmo

private class JvmPlatform : Platform {
    override val name: String = "escritorio (${System.getProperty("os.name")})"
}

actual fun getPlatform(): Platform = JvmPlatform()
