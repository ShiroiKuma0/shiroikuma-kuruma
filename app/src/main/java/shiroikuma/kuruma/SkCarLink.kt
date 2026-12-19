package shiroikuma.kuruma

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import net.prototux.aare.aap.AapLog
import net.prototux.aare.aap.wireless.JoinResult
import net.prototux.aare.aap.wireless.WifiCredentials
import net.prototux.aare.aap.wireless.WppStatus
import net.prototux.aare.transport.wireless.WirelessException
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/**
 * The car link through 白い熊 考直 (白い熊, 2026-12-19: “Let’s build 2.2. on both sides.”).
 *
 * Inside a VPN that lets no app use another network, Android refuses 白い熊 車 the socket on the
 * car's Wi-Fi (EPERM, upstream's `WirelessVpnBlockedException`). Leaving the VPN would put
 * everything 白い熊 車 sends outside the tunnel. So 白い熊 車 stays inside, and 考直 — whose own uid
 * is outside its VPN — joins the car's Wi-Fi and carries the Android Auto connection:
 *
 * 1. **Control** — `call()` on 考直's provider [AUTHORITY]: `status`, `join`, `release`. Every
 *    answer is a Bundle with `ok`, `error` (a short code) and `message` (plain text for the log).
 * 2. **Data** — a TCP connection to `127.0.0.1:<relay_port>`; one line `<session> <ip> <port>\n`,
 *    answered by `OK\n` or `ERR <code> <text>\n`; after `OK` the bytes are the car's, untouched.
 *    The stream is TLS between 白い熊 車 and the car, so 考直 carries ciphertext.
 * 3. **End** — `release`, the relayed connection closing, the car's network going away, or 考直's
 *    VPN stopping. 白い熊 車 learns of a lost network as the relayed connection closing.
 *
 * Used only while all of this holds, and otherwise 白い熊 車 connects by itself, as upstream does:
 * the switch of the UI page is on, 白い熊 車's default network is a VPN, the provider belongs to the
 * genuine 考直 ([PACKAGE], signing certificate [PIN] — the car's Wi-Fi password goes to no one
 * else), and 考直 says its tunnel is up with 白い熊 車 inside it.
 *
 * The password is never logged. The contract is version 1; the other side is
 * `KojikiCarLink` in `~/git/shiroikuma-kojiki`.
 */
object SkCarLink {
    const val PACKAGE = "shiroikuma.kojiki"
    const val AUTHORITY = "shiroikuma.kojiki.carlink"
    /** `apksigner verify --print-certs` on 考直's signed APK, SHA-256, lower case. */
    private const val PIN = "38a12d67736803ef350f39ca6e9092b60a45f83de3bbf60cb4aa2461c23f0997"
    private const val RELAY_HOST = "127.0.0.1"
    private const val RELAY_CONNECT_MS = 3_000
    private const val REPLY_MAX = 256

    /** What [join] answers: the car's answer, and the session when 考直 joined. */
    class Via(val result: JoinResult, val session: Session?)

    /** A `join` is waiting for 考直's answer: a release then has to reach it without a session. */
    private val joining = AtomicBoolean(false)

    /**
     * Joins the car's Wi-Fi through 考直. Null: not our case (see the class text), connect as
     * upstream does. Blocks up to [timeoutMs]; never on the main thread.
     */
    fun join(context: Context, c: WifiCredentials, matchBssid: Boolean, timeoutMs: Long, log: AapLog): Via? {
        SkUi.init(context)
        if (!SkUi.carLink || !insideVpn(context)) return null
        genuine(context)?.let { log.i("car link: not through 考直 ($it)"); return null }
        val status = call(context, "status", null)
        if (status?.getBoolean("ok") != true || !status.getBoolean("tunnel_up") || !status.getBoolean("caller_in_vpn")) {
            log.i("car link: not through 考直 (${status?.let { it.getString("message") ?: it.getString("error") ?: "its tunnel is not ours" } ?: "no answer"})")
            return null
        }
        log.i("car link: 考直 joins the car's Wi-Fi (${c.security}); Android may ask to approve it for 考直")
        val extras = Bundle().apply {
            putString("ssid", c.ssid)
            putString("password", c.password)
            c.bssid?.let { putString("bssid", it) }
            putString("security", c.security.name)
            putBoolean("match_bssid", matchBssid)
            putInt("timeout_ms", timeoutMs.toInt())
        }
        joining.set(true)
        val answer = try { call(context, "join", extras) } finally { joining.set(false) }
        val error = answer?.getString("error")
        val message = answer?.getString("message") ?: error ?: "no answer"
        if (answer?.getBoolean("ok") == true) {
            val id = answer.getString("session")
            val port = answer.getInt("relay_port")
            if (id.isNullOrEmpty() || answer.getString("relay_host") != RELAY_HOST || port !in 1..65535) {
                log.w("car link: 考直's answer is unusable, connecting directly")
                release(context, null, id)
                return null
            }
            log.i("car link: joined through 考直, $message")
            return Via(JoinResult.Joined(answer.getString("local_address"), answer.getString("gateway")), Session(context, id, port, log))
        }
        log.w("car link: 考直 could not join the car's Wi-Fi: $message")
        return when (error) {
            // 考直 is not in the way after all (or not there): upstream's own way, which says why if it fails.
            null, "not-running", "refused" -> null
            "wifi-off" -> Via(JoinResult.Failed(WppStatus.PHONE_WIFI_DISABLED, message), null)
            "bad-credentials" -> Via(JoinResult.Failed(WppStatus.WIFI_INCORRECT_CREDENTIALS, message), null)
            else -> Via(JoinResult.Failed(WppStatus.WIFI_NETWORK_UNAVAILABLE, message), null)
        }
    }

    /** Ends [session]; without one, a join that is still waiting. Idempotent, and returns at once. */
    fun release(context: Context, session: Session?, id: String? = session?.id) {
        if (session != null) { session.release(); return }
        if (id == null && !joining.get()) return
        val app = context.applicationContext
        thread(name = "sk-car-link-release", isDaemon = true) {
            call(app, "release", Bundle().apply { id?.let { putString("session", it) } })
        }
    }

    /** One joined car network at 考直; [connect] opens the relayed connection to the car. */
    class Session internal constructor(context: Context, internal val id: String, private val relayPort: Int, private val log: AapLog) {
        private val context = context.applicationContext
        private val released = AtomicBoolean(false)

        /**
         * The connection to the car's Android Auto server at [ip]:[port], through 考直. Like
         * upstream's `connectTcp`: [attempts] tries a second apart (the car's server may come up a
         * moment after its Wi-Fi), [check] before each step, every socket handed to [publish] so
         * that an abort can close it.
         */
        fun connect(ip: String, port: Int, attempts: Int, timeoutMs: Int, check: () -> Unit, publish: (Socket) -> Unit): Socket {
            if (!LITERAL_V4.matches(ip)) throw WirelessException("the head unit's address \"$ip\" is not one 考直 can carry")
            var last: IOException? = null
            for (attempt in 1..attempts) {
                check()
                val socket = Socket()
                publish(socket)
                try {
                    check()
                    socket.connect(InetSocketAddress(InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1)), relayPort), RELAY_CONNECT_MS)
                    socket.tcpNoDelay = true
                    socket.getOutputStream().apply { write("$id $ip $port\n".toByteArray(Charsets.US_ASCII)); flush() }
                    // 考直 gives the car timeoutMs; its answer comes a little after that at the latest.
                    socket.soTimeout = timeoutMs + 5_000
                    val reply = readLine(socket)
                    if (reply != "OK") throw IOException("考直: ${reply.ifEmpty { "closed the connection" }}")
                    socket.soTimeout = 0
                    return socket
                } catch (e: IOException) {
                    last = e
                    runCatching { socket.close() }
                    check()
                    log.w("car link: attempt $attempt/$attempts to $ip:$port through 考直 failed: ${e.message}")
                    if (attempt < attempts) Thread.sleep(1_000)
                }
            }
            throw WirelessException("cannot connect to the head unit's Android Auto server at $ip:$port through 考直", last)
        }

        /** One byte at a time: nothing after the line may be taken from the car's stream. */
        private fun readLine(socket: Socket): String {
            val input = socket.getInputStream()
            val line = StringBuilder()
            while (line.length < REPLY_MAX) {
                val b = input.read()
                if (b < 0 || b == '\n'.code) break
                line.append(b.toChar())
            }
            return line.toString().trim()
        }

        fun release() {
            if (!released.compareAndSet(false, true)) return
            thread(name = "sk-car-link-release", isDaemon = true) {
                call(context, "release", Bundle().apply { putString("session", id) })
            }
        }
    }

    private val LITERAL_V4 = Regex("""\d{1,3}(\.\d{1,3}){3}""")

    /** Whether what 白い熊 車 sends goes into a VPN: its default network is one. */
    private fun insideVpn(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    }.getOrDefault(false)

    /** Null when [AUTHORITY] is served by the genuine 考直; else what is wrong. */
    private fun genuine(context: Context): String? {
        val pm = context.packageManager
        // An authority belongs to whoever declares it first: without 考直, or with an older one, that could be anyone.
        val owner = runCatching { pm.resolveContentProvider(AUTHORITY, 0)?.packageName }.getOrNull()
            ?: return "考直 has no car link"
        if (owner != PACKAGE) return "the car link belongs to $owner"
        val found = signingSha256(pm) ?: return "考直's signature is unreadable"
        return if (MessageDigest.isEqual(found.toByteArray(), PIN.toByteArray())) null else "考直's signature does not match"
    }

    /** As `AutomationCallers.signingSha256`: the one certificate in force, or null. */
    private fun signingSha256(pm: PackageManager): String? = runCatching {
        val certs: Array<out android.content.pm.Signature>? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(PACKAGE, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION") pm.getPackageInfo(PACKAGE, PackageManager.GET_SIGNATURES).signatures
            }
        val only = certs?.singleOrNull() ?: return null
        MessageDigest.getInstance("SHA-256").digest(only.toByteArray()).joinToString("") { "%02x".format(it) }
    }.getOrNull()

    /** One call on 考直's provider. Unstable, so that 考直 dying does not take 白い熊 車 with it. */
    private fun call(context: Context, method: String, extras: Bundle?): Bundle? = runCatching {
        val client = context.contentResolver.acquireUnstableContentProviderClient(Uri.parse("content://$AUTHORITY")) ?: return null
        try {
            client.call(method, null, extras)
        } finally {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) client.close() else @Suppress("DEPRECATION") client.release()
        }
    }.getOrNull()
}
