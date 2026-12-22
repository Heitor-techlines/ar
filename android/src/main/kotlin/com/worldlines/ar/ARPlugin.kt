package com.worldlines.ar

import android.Manifest
import com.getcapacitor.JSObject
import com.getcapacitor.PermissionState
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import com.google.ar.core.ArCoreApk
import org.json.JSONObject

@CapacitorPlugin(
    name = "AR",
    permissions = [Permission(strings = [Manifest.permission.CAMERA], alias = "camera")]
)
class ARPlugin : Plugin() {

    private var implementation: AR? = null

    @PluginMethod
    fun isSupported(call: PluginCall) {
        ArCoreApk.getInstance().checkAvailabilityAsync(context) { availability ->
            call.resolve(JSObject().put("supported", availability.isSupported))
        }
    }

    @PluginMethod
    fun start(call: PluginCall) {
        if (getPermissionState("camera") != PermissionState.GRANTED) {
            requestPermissionForAlias("camera", call, "cameraResult")
            return
        }
        open(call)
    }

    @PermissionCallback
    private fun cameraResult(call: PluginCall) {
        if (getPermissionState("camera") == PermissionState.GRANTED) {
            open(call)
        } else {
            call.reject("Camera permission denied.")
        }
    }

    private fun open(call: PluginCall) {
        activity.runOnUiThread {
            implementation?.stop()
            val ar = AR(activity, bridge.webView) { plane -> notifyListeners("planeDetected", plane) }
            implementation = ar
            ar.start(call.getString("planes") ?: "horizontal") { error ->
                if (error == null) call.resolve() else call.reject(error)
            }
        }
    }

    @PluginMethod
    fun hitTest(call: PluginCall) {
        val x = call.getFloat("x")
        val y = call.getFloat("y")
        if (x == null || y == null) {
            call.reject("x and y are required.")
            return
        }
        withSession(call) { ar ->
            call.resolve(JSObject().put("position", ar.hitTest(x, y) ?: JSONObject.NULL))
        }
    }

    @PluginMethod
    fun placeModel(call: PluginCall) {
        val url = call.getString("url")
        val position = call.getObject("position")
        if (url == null || position == null) {
            call.reject("url and position are required.")
            return
        }
        withSession(call) { ar ->
            ar.placeModel(
                url,
                position.getDouble("x").toFloat(),
                position.getDouble("y").toFloat(),
                position.getDouble("z").toFloat()
            )
            call.resolve()
        }
    }

    @PluginMethod
    fun stop(call: PluginCall) {
        activity.runOnUiThread {
            implementation?.stop()
            implementation = null
            call.resolve()
        }
    }

    override fun handleOnDestroy() {
        implementation?.stop()
        implementation = null
    }

    private fun withSession(call: PluginCall, block: (AR) -> Unit) {
        activity.runOnUiThread {
            val ar = implementation
            if (ar == null) {
                call.reject("Call start() first.")
                return@runOnUiThread
            }
            try {
                block(ar)
            } catch (e: Exception) {
                call.reject(e.message ?: "AR error", e)
            }
        }
    }
}
