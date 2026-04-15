package com.vtp.todoo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform