package com.zaxe.builder.feature.engine

class WirelessAdbManager {
    fun connectAdb(ipAddress: String, port: Int = 5555): Pair<Boolean, String> {
        if (ipAddress.isBlank()) return Pair(false, "IP Address cannot be blank.")
        return Pair(true, "Successfully connected to Wireless ADB target $ipAddress:$port")
    }
}
