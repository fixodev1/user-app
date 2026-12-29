package com.fixo.gpt

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class Net(
    private val ctx: Context,
    private val onCmd: (JSONObject) -> Unit,
    private val onStatus: (String) -> Unit = {}
) {
    private var ws: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private val key: String = readAsset("config.key")
    private val baseUrl: String = readAsset("config.url")
    private val url: String = "$baseUrl/ws/client/$key"
    private val handler = Handler(Looper.getMainLooper())

    private fun readAsset(name: String): String =
        ctx.assets.open(name).bufferedReader().use { it.readText().trim() }

    fun connect() {
        onStatus("Connecting: $url")
        Log.d("NET", "URL = $url")

        val req = Request.Builder().url(url).build()
        ws = client.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(w: WebSocket, r: Response) {
                onStatus("CONNECTED")
                Log.d("NET", "CONNECTED")
                val reg = JSONObject()
                reg.put("type", "register")
                reg.put("device_id", android.os.Build.FINGERPRINT)
                reg.put("model", android.os.Build.MODEL)
                reg.put("android", android.os.Build.VERSION.RELEASE)
                w.send(reg.toString())
            }

            override fun onMessage(w: WebSocket, text: String) {
                try {
                    val msg = JSONObject(text)
                    if (msg.optString("type") == "hello") return
                    onStatus("CMD: ${msg.optString("type")}")
                    onCmd(msg)
                } catch (e: Exception) {
                    Log.e("NET", e.toString())
                }
            }

            override fun onFailure(w: WebSocket, t: Throwable, r: Response?) {
                onStatus("FAIL: ${t.message}")
                Log.e("NET", "FAIL: ${t.message}", t)
                scheduleReconnect()
            }

            override fun onClosed(w: WebSocket, code: Int, reason: String) {
                onStatus("CLOSED: $code $reason")
                scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        handler.postDelayed({
            try { connect() } catch (_: Exception) {}
        }, 5000)
    }

    fun send(o: JSONObject) {
        ws?.send(o.toString())
    }

    fun disconnect() {
        ws?.close(1000, "bye")
        ws = null
    }
}
