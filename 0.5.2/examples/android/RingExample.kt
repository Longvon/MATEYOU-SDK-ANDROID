package com.v19.example

import android.content.Context
import com.v19.ring.RingConfig
import com.v19.ring.RingSdk

// Host Activity requests runtime BLUETOOTH_SCAN/CONNECT (API31+) or FINE_LOCATION first.
// Keep this object while using the ring. All callbacks are on Android main looper.
class RingExample(context: Context) {
    val sdk = RingSdk(context, RingConfig.fromJson(context.assets.open("ring-config.json").bufferedReader().use { it.readText() }))
    fun scan() {
        sdk.onDevice = { deviceId, name, rssi -> println("$name $deviceId $rssi") }
        sdk.onPacket = { packet -> println("${packet.kind}: ${packet.values}") }
        sdk.onError = { error -> println(error) }
        sdk.open { error -> if (error.isEmpty()) sdk.scan { println(it) } else println(error) }
    }
    fun connect(deviceId: String) {
        sdk.connect(deviceId) { error ->
            if (error.isEmpty()) sdk.request(sdk.commands.getBattery()) { packets, failure ->
                if (failure == null) println(packets!!.first().values["percent"]) else println(failure)
            }
        }
    }
    fun close() { sdk.dispose() }
}
