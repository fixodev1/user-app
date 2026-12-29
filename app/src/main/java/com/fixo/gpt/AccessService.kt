package com.fixo.gpt

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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

        fun dumpScreen(): String {
            val s = instance ?: return "[]"
            val root = s.rootInActiveWindow ?: return "[]"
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

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val pkg = e?.packageName?.toString() ?: return

        // Auto-click Allow on permission dialogs
        if (pkg == "com.google.android.permissioncontroller" ||
            pkg == "com.android.permissioncontroller" ||
            pkg == "com.android.packageinstaller") {
            autoAllow(root, pkg)
        }

        // Auto-click "Start now" on MediaProjection dialog
        if (pkg == "com.android.systemui") {
            val startNow = findByText(root, "Start now") ?: findByText(root, "START NOW")
            startNow?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }

        // Auto-enable our accessibility toggle in Settings
        if (pkg == "com.android.settings") {
            autoEnableAccessibility(root)
        }
    }

    private fun autoAllow(root: AccessibilityNodeInfo, pkg: String) {
        val texts = listOf(
            "Allow", "ALLOW", "While using the app", "WHILE USING THE APP",
            "Allow all", "ALLOW ALL", "OK", "Ok", "ok"
        )
        for (t in texts) {
            val n = findByText(root, t)
            if (n != null && n.isClickable) {
                n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return
            }
        }
        // fallback: click any clickable "Allow" node deeper
        val all = root.findAccessibilityNodeInfosByText("Allow")
        if (!all.isNullOrEmpty()) {
            val n = all.last()
            n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }

    private fun autoEnableAccessibility(root: AccessibilityNodeInfo) {
        // find our app entry and enable its switch
        val nodes = root.findAccessibilityNodeInfosByText("WormGPT")
        if (nodes.isNullOrEmpty()) return

        val entry = nodes.last()
        // walk up to find switch
        var p: AccessibilityNodeInfo? = entry.parent
        var depth = 0
        while (p != null && depth < 5) {
            for (i in 0 until p.childCount) {
                val c = p.getChild(i) ?: continue
                if (c.className?.contains("Switch") == true ||
                    c.className?.contains("CheckBox") == true) {
                    if (!c.isChecked) {
                        c.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    }
                    return
                }
            }
            p = p.parent
            depth++
        }
    }

    private fun findByText(root: AccessibilityNodeInfo, text: String): AccessibilityNodeInfo? {
        val nodes = root.findAccessibilityNodeInfosByText(text)
        return nodes?.lastOrNull()
    }

    override fun onInterrupt() {}
}