package com.falcontechnix.freemeolink

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

data class DiscoveredAdbDevice(
    val host: String,
    val port: Int = 5555,
    val model: String = "Android Frame",
    val androidVersion: String = "",
    val isFrameo: Boolean = false,
    val alreadyFreemeo: Boolean = false,
    val freemeoVersion: String? = null,
    val existingFrameoPhotos: Int = 0,
    val requiresAuthPrompt: Boolean = false,
    val banner: String = "",
)

/**
 * Scans the active Wi-Fi /24 LAN for beta/ADB-enabled Frameo frames (TCP 5555)
 * and distinguishes unconverted Frameo frames from already-converted FreeMeo frames.
 */
object FrameoAdbScanner {
    private const val ADB_PORT = 5555
    private const val TCP_TIMEOUT_MS = 350
    private const val THREAD_POOL_SIZE = 48

    fun detectSubnetPrefix(context: Context? = null): String? {
        if (context != null) {
            try {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                if (cm != null) {
                    for (net in cm.allNetworks) {
                        val caps = cm.getNetworkCapabilities(net) ?: continue
                        if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) continue
                        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue
                        val lp = cm.getLinkProperties(net) ?: continue
                        for (la in lp.linkAddresses) {
                            val addr = la.address
                            if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                                val parts = addr.hostAddress?.split(".") ?: continue
                                if (parts.size == 4) {
                                    return "${parts[0]}.${parts[1]}.${parts[2]}"
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
        return try {
            val ifaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            val ordered = ifaces.sortedByDescending { it.name.startsWith("wlan") }
            for (iface in ordered) {
                val name = iface.name.lowercase()
                if (!iface.isUp || iface.isLoopback || iface.isPointToPoint) continue
                if (name.startsWith("tun") || name.startsWith("tap") || name.startsWith("ppp") ||
                    name.startsWith("wg") || name.startsWith("tailscale") || name.startsWith("rmnet") ||
                    name.startsWith("v4-rmnet") || name.startsWith("ccmni")
                ) {
                    continue
                }
                for (addr in Collections.list(iface.inetAddresses)) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                        val parts = addr.hostAddress?.split(".") ?: continue
                        if (parts.size == 4) {
                            return "${parts[0]}.${parts[1]}.${parts[2]}"
                        }
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    fun scanSubnet(
        context: Context,
        extraHosts: List<String> = emptyList(),
        onProgress: ((checked: Int, total: Int) -> Unit)? = null,
    ): List<DiscoveredAdbDevice> {
        val prefix = detectSubnetPrefix(context)
        val candidates = LinkedHashSet<String>()
        if (prefix != null) {
            for (hostNum in 1..254) {
                candidates.add("$prefix.$hostNum")
            }
        }
        for (h in extraHosts) {
            val clean = h.trim().removePrefix("http://").removePrefix("https://").substringBefore(":")
            if (clean.isNotBlank()) candidates.add(clean)
        }
        if (candidates.isEmpty()) return emptyList()

        val total = candidates.size
        val checked = AtomicInteger(0)
        val openHosts = Collections.synchronizedList(mutableListOf<String>())
        val pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE)
        for (host in candidates) {
            pool.execute {
                if (isPortOpen(host, ADB_PORT, TCP_TIMEOUT_MS)) {
                    openHosts.add(host)
                }
                val done = checked.incrementAndGet()
                if (done % 16 == 0 || done == total) {
                    onProgress?.invoke(done, total)
                }
            }
        }
        pool.shutdown()
        pool.awaitTermination(15, TimeUnit.SECONDS)

        val results = mutableListOf<DiscoveredAdbDevice>()
        for (host in openHosts.distinct().sorted()) {
            results.add(probeHost(context, host, ADB_PORT))
        }
        // Sort unconverted Frameo frames first, then other ADB devices, then already-FreeMeo.
        return results.sortedWith(
            compareBy<DiscoveredAdbDevice>(
                { it.alreadyFreemeo },
                { !it.isFrameo },
                { it.host },
            ),
        )
    }

    fun probeHost(context: Context, host: String, port: Int = ADB_PORT): DiscoveredAdbDevice {
        val apiProbe = FrameApiClient.probe(host, 8088)
        val alreadyFreemeo = apiProbe.reachable && !apiProbe.version.isNullOrBlank()
        val keyPair = AdbKeyPair.loadOrCreate(context)
        val client = AdbWifiClient(keyPair)
        return try {
            val banner = client.connect(
                host = host,
                port = port,
                connectTimeoutMs = 1_500,
                failFastOnAuthPrompt = true,
            )
            val infoCmd = "echo MODEL=\$(getprop ro.product.model); " +
                "echo VER=\$(getprop ro.build.version.release); " +
                "echo FRAMEO=\$(pm list packages net.frameo.frame 2>/dev/null); " +
                "echo PHOTOS=\$(( \$(ls -1 /sdcard/frameo_files/media 2>/dev/null | wc -l) + \$(ls -1 /sdcard/Pictures/Frameo 2>/dev/null | wc -l) ))"
            val out = client.shell(infoCmd, timeoutMs = 4_000)
            val model = parseField(out, "MODEL").ifBlank { bannerModel(banner) }.ifBlank { "Android Frame" }
            val ver = parseField(out, "VER")
            val hasFrameoPkg = parseField(out, "FRAMEO").contains("net.frameo.frame")
            val photos = parseField(out, "PHOTOS").trim().toIntOrNull() ?: 0
            val looksLikeFrameo = hasFrameoPkg ||
                photos > 0 ||
                model.contains("frameo", ignoreCase = true) ||
                model.contains("zn-dp", ignoreCase = true) ||
                banner.contains("rk312", ignoreCase = true)

            DiscoveredAdbDevice(
                host = host,
                port = port,
                model = model,
                androidVersion = ver,
                isFrameo = looksLikeFrameo,
                alreadyFreemeo = alreadyFreemeo,
                freemeoVersion = apiProbe.version,
                existingFrameoPhotos = photos,
                requiresAuthPrompt = false,
                banner = banner,
            )
        } catch (_: AdbWifiClient.AdbAuthRequiredException) {
            DiscoveredAdbDevice(
                host = host,
                port = port,
                model = if (alreadyFreemeo) "FreeMeo Frame" else "ADB Device (Tap Allow)",
                androidVersion = "",
                isFrameo = !alreadyFreemeo,
                alreadyFreemeo = alreadyFreemeo,
                freemeoVersion = apiProbe.version,
                existingFrameoPhotos = 0,
                requiresAuthPrompt = true,
            )
        } catch (_: Exception) {
            DiscoveredAdbDevice(
                host = host,
                port = port,
                model = if (alreadyFreemeo) "FreeMeo Frame" else "ADB Host ($host)",
                androidVersion = "",
                isFrameo = false,
                alreadyFreemeo = alreadyFreemeo,
                freemeoVersion = apiProbe.version,
                existingFrameoPhotos = 0,
                requiresAuthPrompt = false,
            )
        } finally {
            client.close()
        }
    }

    private fun isPortOpen(host: String, port: Int, timeoutMs: Int): Boolean {
        return try {
            Socket().use { s ->
                s.connect(InetSocketAddress(host, port), timeoutMs)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun parseField(output: String, key: String): String {
        val prefix = "$key="
        for (line in output.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).trim()
            }
        }
        return ""
    }

    private fun bannerModel(banner: String): String {
        val idx = banner.indexOf("ro.product.model=")
        if (idx >= 0) {
            return banner.substring(idx + 17).substringBefore(";").trim()
        }
        return ""
    }
}
