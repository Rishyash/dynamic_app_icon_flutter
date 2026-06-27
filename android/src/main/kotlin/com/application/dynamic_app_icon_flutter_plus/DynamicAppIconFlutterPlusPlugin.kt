package com.application.dynamic_app_icon_flutter_plus

import android.content.Context
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodChannel

class DynamicAppIconFlutterPlusPlugin : FlutterPlugin {
  private var channel: MethodChannel? = null
  
  override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    setupChannel(binding.binaryMessenger, binding.applicationContext)
    // Recovery: if a swap was queued but the process was killed before the deferred service or the
    // lifecycle-pause flush could run it, apply it now on the next launch so the persisted pending
    // state never permanently diverges from the launcher's actual icon.
    try {
      IconSwapper.applyPendingIfAny(binding.applicationContext)
    } catch (e: Exception) {
      // Best-effort; a failed recovery must not block plugin attach.
    }
  }
  
  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    teardownChannel()
  }
  
  private fun setupChannel(messenger: BinaryMessenger, context: Context) {
    channel = MethodChannel(messenger, CHANNEL_NAME)
    val handler = MethodCallHandlerImpl(context)
    channel?.setMethodCallHandler(handler)
  }
  
  private fun teardownChannel() {
    channel?.setMethodCallHandler(null)
    channel = null
  }
  
  companion object {
    private const val CHANNEL_NAME = "flutter_dynamic_icon"
  }
}


