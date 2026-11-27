package com.ludonight.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private var server: LudoServer? = null

    /** Tiny local WebSocket server: the host phone runs the game, guests connect over Wi-Fi/hotspot. No internet. */
    inner class LudoServer(port: Int) : WebSocketServer(InetSocketAddress(port)) {
        val conns = ConcurrentHashMap<String, WebSocket>()
        override fun onStart() { connectionLostTimeout = 15; js("", "ready", localIps()) }
        override fun onOpen(conn: WebSocket, handshake: ClientHandshake) {
            val id = UUID.randomUUID().toString().take(8)
            conn.setAttachment(id); conns[id] = conn; js(id, "open", "")
        }
        override fun onClose(conn: WebSocket, code: Int, reason: String?, remote: Boolean) {
            val id = conn.getAttachment<String>() ?: return
            conns.remove(id); js(id, "close", "")
        }
        override fun onMessage(conn: WebSocket, message: String) {
            val id = conn.getAttachment<String>() ?: return
            js(id, "msg", message)
        }
        override fun onError(conn: WebSocket?, ex: Exception?) { js("", "error", ex?.message ?: "Local server error") }
    }

    private fun js(id: String, ev: String, msg: String) = runOnUiThread {
        web.evaluateJavascript(
            "window.onNet&&window.onNet(${JSONObject.quote(id)},${JSONObject.quote(ev)},${JSONObject.quote(msg)})", null)
    }

    /**
     * Return one usable private IPv4 address for the room invite.
     * Returning every interface as a comma-separated string made the Join
     * field unusable on phones with Wi-Fi, hotspot and VPN interfaces active.
     */
    private fun localIps(): String = try {
        val addresses = NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }
            .filterIsInstance<Inet4Address>()
            .filter { it.isSiteLocalAddress && !it.isLinkLocalAddress }
        addresses.sortedBy { address ->
            val ip = address.hostAddress ?: ""
            when {
                ip.startsWith("192.168.") -> 0
                ip.startsWith("10.") -> 1
                ip.matches(Regex("^172\\.(1[6-9]|2[0-9]|3[01])\\..*")) -> 2
                else -> 3
            }
        }.firstOrNull()?.hostAddress ?: ""
    } catch (e: Exception) { "" }

    inner class Bridge {
        @JavascriptInterface fun host(): String {
            if (server == null) server = LudoServer(8765).also { it.isReuseAddr = true; it.start() }
            return localIps()
        }
        @JavascriptInterface fun broadcast(s: String) { server?.broadcast(s) }
        @JavascriptInterface fun sendTo(id: String, s: String) { server?.conns?.get(id)?.send(s) }
        @JavascriptInterface fun kick(id: String) { server?.conns?.get(id)?.close() }
        @JavascriptInterface fun stop() { stopServer() }
        @JavascriptInterface fun vib(ms: Int) {
            try {
                val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
                v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
            } catch (e: Exception) {}
        }
    }

    private fun stopServer() {
        val s = server ?: return
        server = null
        Thread { try { s.stop(200) } catch (e: Exception) {} }.start()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#080F1D"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true   // saves names, bot level, saved game
            settings.allowFileAccess = true
            settings.mediaPlaybackRequiresUserGesture = true
            keepScreenOn = true                 // host phone must not sleep mid-game
            addJavascriptInterface(Bridge(), "Android")
        }
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")

        // Back button: let the game close dialogs / ask "Leave game?" first.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web.evaluateJavascript("window.onAndroidBack ? window.onAndroidBack() : false") { r ->
                    if (r != "true") finish()
                }
            }
        })
    }

    override fun onDestroy() { stopServer(); super.onDestroy() }
    override fun onPause() { super.onPause(); web.onPause() }
    override fun onResume() { super.onResume(); web.onResume() }
}
