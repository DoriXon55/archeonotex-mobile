package com.app.archeonotex

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform