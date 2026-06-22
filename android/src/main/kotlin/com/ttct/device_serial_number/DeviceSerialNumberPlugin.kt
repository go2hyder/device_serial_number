package com.ttct.device_serial_number

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

/** DeviceSerialNumberPlugin */
class DeviceSerialNumberPlugin :
    FlutterPlugin,
    MethodCallHandler {
    private lateinit var channel: MethodChannel
    private val logTag = "DeviceSerial"

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "device_serial_number")
        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(
        call: MethodCall,
        result: Result
    ) {
        when (call.method) {
            "getSerialNumber" -> result.success(readSerialNumber())
            else -> result.notImplemented()
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }

    /// Returns the hardware serial number of the device.
    ///
    /// SUNMI terminals often report "unknown" for Build.SERIAL, so this also
    /// probes the SUNMI/standard system properties that hold the printed serial.
    /// Returns an empty string when no real serial can be found.
    private fun readSerialNumber(): String {
        val buildSerial = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    Build.getSerial()
                } catch (e: SecurityException) {
                    @Suppress("DEPRECATION")
                    Build.SERIAL
                }
            } else {
                @Suppress("DEPRECATION")
                Build.SERIAL
            }
        } catch (e: Exception) {
            null
        }
        Log.d(logTag, "Build serial = $buildSerial")
        if (isValidSerial(buildSerial)) return buildSerial!!.trim()

        val candidateKeys = listOf(
            "ro.sunmi.serial",
            "persist.sys.sunmi.serial",
            "ro.serialno",
            "ro.boot.serialno",
            "gsm.serial",
            "sys.serialno"
        )
        for (key in candidateKeys) {
            val value = systemProperty(key)
            Log.d(logTag, "prop $key = $value")
            if (isValidSerial(value)) return value.trim()
        }

        return ""
    }

    @SuppressLint("PrivateApi")
    private fun systemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val getMethod = clazz.getMethod("get", String::class.java)
            (getMethod.invoke(null, key) as? String) ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun isValidSerial(value: String?): Boolean {
        if (value.isNullOrBlank()) return false
        val v = value.trim()
        return !v.equals(Build.UNKNOWN, ignoreCase = true) &&
            !v.equals("unknown", ignoreCase = true) &&
            v != "0"
    }
}
