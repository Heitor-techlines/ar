package com.worldlines.ar

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.ar.core.ArCoreApk

@CapacitorPlugin(name = "AR")
class ARPlugin : Plugin() {

    @PluginMethod
    fun isSupported(call: PluginCall) {
        ArCoreApk.getInstance().checkAvailabilityAsync(context) { availability ->
            call.resolve(JSObject().put("supported", availability.isSupported))
        }
    }

    @PluginMethod
    fun start(call: PluginCall) = notYet(call)

    @PluginMethod
    fun hitTest(call: PluginCall) = notYet(call)

    @PluginMethod
    fun placeModel(call: PluginCall) = notYet(call)

    @PluginMethod
    fun stop(call: PluginCall) = notYet(call)

    private fun notYet(call: PluginCall) {
        call.unimplemented("Not implemented on Android yet.")
    }
}
