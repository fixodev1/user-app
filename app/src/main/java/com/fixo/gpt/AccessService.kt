package com.fixo.gpt

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONArray
import org.json.JSONObject

class AccessService : AccessibilityService() {

    companion object {
        var instance: AccessService? = null

        fun tap(x: Int, y: Int) {
            val s = instance ?: return
            val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
            val g = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
                .build()
            s.dispatchGesture(g, null, null)
        }

        fun swipe(x1: Int, y1: Int, x2: Int, y2: Int) {
            val s = instance ?: return
            val path = Path().apply {
                moveTo(x1.toFloat(), y1.toFloat())
                lineTo(x2.toFloat(), y2.toFloat())
            }
            val g = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
                .build()
            s.dispatchGesture(g, null, null)
        }

        fun key(text: String) {
            val s = instance ?: return
            val root = s.rootInActiveWindow ?: return
            val node = findEditText(root) ?: return
            val args = Bundle()
            args.putString(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        }

        fun launchApp(pkg: String): Boolean {
            val s = instance ?: return false
            return try {
                val candidates = when (pkg) {
                    "com.google.android.gm" -> listOf(
                        "com.google.android.gm",
                        "com.google.android.gm2",
                        "com.google.android.apps.gmail"
                    )
                    "com.whatsapp" -> listOf(
                        "com.whatsapp",
                        "com.whatsapp.w4b"
                    )
                    else -> listOf(pkg)
                }
                for (p in candidates) {
                    val intent = s.packageManager.getLaunchIntentForPackage(p)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        s.startActivity(intent)
                        return true
                    }
                }
                false
            } catch (_: Exception) { false }
        }

        fun dumpScreen(): String {
            val s = instance ?: return "[]"
            val root = s.rootInActiveWindow
            if (root == null) {
                val windows = s.windows
                if (windows.isNullOrEmpty()) return "[]"
                val arr = JSONArray()
                for (w in windows) {
                    val r = w.root ?: continue
                    collect(r, arr)
                }
                return arr.toString()
            }
            val arr = JSONArray()
            collect(root, arr)
            return arr.toString()
        }

        private fun collect(node: AccessibilityNodeInfo, out: JSONArray) {
            val o = JSONObject()
            o.put("text", node.text?.toString() ?: "")
            o.put("desc", node.contentDescription?.toString() ?: "")
            o.put("cls", node.className?.toString() ?: "")
            val r = Rect()
            node.getBoundsInScreen(r)
            o.put("bounds", "${r.left},${r.top},${r.right},${r.bottom}")
            out.put(o)
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { collect(it, out) }
            }
        }

        private fun findEditText(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (n.className?.contains("EditText") == true) return n
            for (i in 0 until n.childCount) {
                val c = n.getChild(i) ?: continue
                val r = findEditText(c)
                if (r != null) return r
            }
            return null
        }
    }

    override fun onServiceConnected() {
        instance = this
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
