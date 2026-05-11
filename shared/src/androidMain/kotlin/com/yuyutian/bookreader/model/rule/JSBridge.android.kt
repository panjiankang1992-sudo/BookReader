package com.yuyutian.bookreader.model.rule

/**
 * Android JSBridge implementation
 */
actual class JSBridge {
    actual fun eval(script: String, bindings: Map<String, Any?>): Any? {
        // Stub implementation - JS evaluation not supported on Android without Rhino
        return null
    }
}
