package com.xeno.temproot

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private val bg = Color.parseColor("#030612")
    private val card = Color.parseColor("#0A1428")
    private val neon = Color.parseColor("#00D4FF")
    private val blue = Color.parseColor("#1E90FF")
    private val gold = Color.parseColor("#FFC828")
    private val txt = Color.parseColor("#E8F4FF")
    private val mut = Color.parseColor("#8AA8C8")
    private val green = Color.parseColor("#2EE66B")
    private val red = Color.parseColor("#FF5470")
    private lateinit var content: LinearLayout
    private var rootVerified = false
    private var rootMethod = "None detected"
    private var lastReport = ""

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        // Header
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(8)) }
        header.addView(ImageView(this).apply { setImageResource(R.drawable.xeno_logo); layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)) })
        val ht = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        ht.addView(tv("XENO TEMPORARY ROOT", 17f, neon, true))
        ht.addView(tv("& KERNEL MANAGER • ULTIMATE", 11f, gold, true))
        ht.addView(tv("Scan → Analyze → Verify → Manage", 11f, mut, false))
        header.addView(ht)
        root.addView(header)
        // Nav
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(8), dp(4), dp(8), dp(4)) }
        listOf("⚡ Scan", "🔬 Analyze", "🛡 Kernel", "📋 Profiles").forEachIndexed { i, label ->
            nav.addView(Button(this).apply {
                text = label; textSize = 12f; setTextColor(txt); isAllCaps = false
                background = grad(card, neon)
                layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(3), 0, dp(3), 0) }
                setOnClickListener { show(i) }
            })
        }
        root.addView(nav)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(8), dp(14), dp(24)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        show(0)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun tv(t: String, size: Float, c: Int, bold: Boolean) = TextView(this).apply {
        text = t; textSize = size; setTextColor(c); if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(2), 0, dp(2))
    }
    private fun grad(fill: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(14).toFloat(); setStroke(dp(1), stroke)
    }
    private fun cardView(title: String): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = grad(card, Color.parseColor("#14365E"))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(6), 0, dp(6)) }
        }
        c.addView(tv(title, 15f, neon, true)); content.addView(c); return c
    }
    private fun row(c: LinearLayout, k: String, v: String, vc: Int = txt) {
        val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        r.addView(tv(k, 13f, mut, false).apply { layoutParams = LinearLayout.LayoutParams(dp(150), -2) })
        r.addView(tv(v, 13f, vc, true).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        c.addView(r)
    }
    private fun btn(c: LinearLayout, label: String, fill: Int = blue, action: () -> Unit) {
        c.addView(Button(this).apply {
            text = label; textSize = 14f; setTextColor(Color.WHITE); isAllCaps = false; background = grad(fill, neon)
            layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { setMargins(0, dp(6), 0, dp(2)) }
            setOnClickListener { action() }
        })
    }
    private fun prop(k: String): String = try {
        val p = ProcessBuilder("getprop", k).redirectErrorStream(true).start()
        p.inputStream.bufferedReader().readText().trim().also { p.waitFor(3, TimeUnit.SECONDS) }
    } catch (e: Exception) { "" }
    private fun sh(cmd: String, timeout: Long = 5): String = try {
        val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText().trim()
        if (!p.waitFor(timeout, TimeUnit.SECONDS)) { p.destroyForcibly(); out + "\n(timeout)" } else out
    } catch (e: Exception) { "Error: ${e.message}" }
    private fun kernel(): String = try { File("/proc/version").readText().trim() } catch (e: Exception) { System.getProperty("os.version") ?: "Unknown" }
    private fun kernelVer(): String = Regex("Linux version ([0-9]+\\.[0-9]+\\.[0-9]+[^ ]*)").find(kernel())?.groupValues?.get(1) ?: (System.getProperty("os.version") ?: "Unknown")
    private fun pkgInstalled(p: String): Boolean = try { packageManager.getPackageInfo(p, 0); true } catch (e: Exception) { false }
    private fun suPaths(): List<String> = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/data/adb/magisk/su", "/data/adb/ksu/bin/su", "/data/adb/ap/bin/su").filter { File(it).exists() }
    private fun detectMethod(): String = when {
        pkgInstalled("me.weishu.kernelsu") || File("/data/adb/ksu").exists() -> "KernelSU"
        pkgInstalled("com.topjohnwu.magisk") || File("/data/adb/magisk").exists() -> "Magisk"
        pkgInstalled("me.bmax.apatch") || File("/data/adb/ap").exists() -> "APatch"
        suPaths().isNotEmpty() -> "su binary (unknown manager)"
        else -> "None detected"
    }
    private fun verifyRoot(cb: (Boolean, String) -> Unit) {
        Thread {
            val out = sh("su -c id", 60)
            val ok = out.contains("uid=0")
            rootVerified = ok; if (ok) rootMethod = detectMethod()
            runOnUiThread { cb(ok, out.ifBlank { "(no output — denied or no su)" }) }
        }.start()
    }

    private fun show(tab: Int) {
        content.removeAllViews()
        when (tab) { 0 -> scanTab(); 1 -> analyzeTab(); 2 -> kernelTab(); else -> profilesTab() }
    }

    // ---------- MODULE 1: SCAN ----------
    private fun scanTab() {
        val c = cardView("⚡ MODULE 1 — DEVICE SCANNER")
        row(c, "Manufacturer", Build.MANUFACTURER)
        row(c, "Brand / Model", "${Build.BRAND} ${Build.MODEL}")
        row(c, "Device", Build.DEVICE)
        row(c, "Android", "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        row(c, "Security patch", Build.VERSION.SECURITY_PATCH ?: "Unknown")
        row(c, "Kernel", kernelVer())
        row(c, "Architecture", Build.SUPPORTED_ABIS.joinToString(", "))
        row(c, "SELinux", sh("getenforce").ifBlank { "Unknown" })
        row(c, "Verified boot", prop("ro.boot.verifiedbootstate").ifBlank { "Unknown" })
        row(c, "Flash locked", prop("ro.boot.flash.locked").ifBlank { "Unknown" })
        row(c, "Fingerprint", Build.FINGERPRINT)
        val r = cardView("👑 EXISTING ROOT STATUS")
        rootMethod = detectMethod()
        row(r, "Manager detected", rootMethod, if (rootMethod == "None detected") red else green)
        row(r, "su binary", suPaths().joinToString(", ").ifBlank { "Not found in common paths" })
        row(r, "Root verified", if (rootVerified) "YES — uid=0 confirmed" else "Not verified yet", if (rootVerified) green else gold)
        val status = tv("", 13f, mut, false); r.addView(status)
        btn(r, "👑 Verify Root (su -c id)") {
            status.text = "Requesting root… Allow the popup if it appears."
            verifyRoot { ok, out ->
                status.text = if (ok) "✅ Real root confirmed:\n$out" else "❌ No root obtained:\n$out"
                status.setTextColor(if (ok) green else red)
                if (ok) Toast.makeText(this, "Root verified — open 🛡 Kernel tab", Toast.LENGTH_LONG).show()
            }
        }
        btn(r, "🔬 Analyze Compatibility →", Color.parseColor("#0B3D66")) { show(1) }
        val w = cardView("⚠️ HONEST NOTE")
        w.addView(tv("This app scans and verifies only. It contains NO exploit and never fakes root. Temporary root is NOT available on every device — see Analyze tab for your real options.", 13f, gold, false))
    }

    // ---------- MODULE 1: ANALYZE ----------
    private fun analyzeTab() {
        val kv = kernelVer(); val patch = Build.VERSION.SECURITY_PATCH ?: ""
        val major = kv.substringBefore(".").toIntOrNull() ?: 0
        val minor = kv.split(".").getOrNull(1)?.toIntOrNull() ?: 0
        val gki = major > 5 || (major == 5 && minor >= 10)
        val c = cardView("🔬 ROOT COMPATIBILITY ANALYSIS")
        row(c, "Kernel", kv)
        row(c, "GKI kernel (5.10+)", if (gki) "Likely YES" else "No / older kernel", if (gki) green else gold)
        row(c, "Security patch", patch.ifBlank { "Unknown" })
        row(c, "Bootloader", when (prop("ro.boot.flash.locked")) { "1" -> "Locked"; "0" -> "Unlocked"; else -> "Unknown" })
        row(c, "Current root", if (rootVerified) "Verified ($rootMethod)" else rootMethod)
        val m = cardView("⚡ TEMPORARY ROOT ASSESSMENT")
        m.addView(tv("Supported temporary-root routes (real, device-specific):", 13f, txt, true))
        m.addView(tv("• KernelSU LKM / jailbreak mode — only on kernels with a matching KernelSU LKM build for your exact kernel version. Root lasts until reboot.\n• APatch — kernel patching on supported GKI kernels.\n• Magisk — permanent (boot image patch), NOT temporary; needs unlocked bootloader on most devices.\n\nThere is no universal temporary-root button. If no method matches your exact device + kernel, this device is UNSUPPORTED for temporary root — anyone claiming otherwise is faking it.", 13f, mut, false))
        row(m, "Your assessment", when {
            rootVerified -> "Root already active ($rootMethod)"
            gki -> "GKI kernel — KernelSU/APatch may support this device; check official lists"
            else -> "Older kernel — temporary root unlikely; Magisk (permanent) is the usual route"
        }, gold)
        val d = cardView("🕳 DirtyFrag — INFORMATION ONLY")
        d.addView(tv("DirtyFrag is a reported Linux kernel vulnerability class. This app does NOT contain, download, or attempt any exploit.\n\nKernel: $kv\nSecurity patch: ${patch.ifBlank { "Unknown" }}\n\nExploitability cannot be confirmed from version numbers alone — vendor backports and config options matter. Keep your security patch updated; a recent patch level is the real protection. Do not run random 'temporary root' scripts from videos — they can brick the phone or steal data.", 13f, mut, false))
        val s = cardView("🧭 RECOMMENDED NEXT STEP")
        s.addView(tv(when {
            rootVerified -> "Root is verified. Open the 🛡 Kernel tab to manage modules and superuser access."
            rootMethod != "None detected" -> "$rootMethod appears installed. Tap Verify Root on the Scan tab and Allow the popup."
            gki -> "Check the official KernelSU / APatch device & kernel support lists for ${Build.MODEL} (kernel $kv) before attempting anything. Back up first."
            else -> "No supported temporary method identified for this kernel. Research Magisk for ${Build.MODEL} on official sources, or stay unrooted — that is the safe option."
        }, 13f, txt, false))
        btn(s, "🛡 Open Kernel Manager →") { show(2) }
    }

    // ---------- MODULE 2: KERNEL MANAGER ----------
    private fun kernelTab() {
        val c = cardView("🛡 MODULE 2 — KERNEL DASHBOARD")
        row(c, "Kernel release", kernelVer())
        row(c, "Full version", kernel().take(140))
        row(c, "Architecture", Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown")
        row(c, "SELinux", sh("getenforce").ifBlank { "Unknown" })
        row(c, "Root status", if (rootVerified) "ACTIVE — $rootMethod" else "Not verified ($rootMethod)", if (rootVerified) green else gold)
        val comp = cardView("🧩 ROOT MANAGER COMPATIBILITY")
        row(comp, "KernelSU", if (pkgInstalled("me.weishu.kernelsu") || File("/data/adb/ksu").exists()) "Detected" else "Not detected — GKI 5.10+ / LKM builds")
        row(comp, "Magisk", if (pkgInstalled("com.topjohnwu.magisk") || File("/data/adb/magisk").exists()) "Detected" else "Not detected — most devices, unlocked bootloader")
        row(comp, "APatch", if (pkgInstalled("me.bmax.apatch") || File("/data/adb/ap").exists()) "Detected" else "Not detected — supported GKI kernels")
        val out = tv("", 12f, mut, false).apply { typeface = Typeface.MONOSPACE }
        val mgr = cardView("👑 SUPERUSER & MODULES")
        mgr.addView(tv("Lists are read live via root shell / ksud where supported. Grant this app root first (Scan tab).", 12f, mut, false))
        btn(mgr, "📜 List Modules (ksud / /data/adb/modules)") {
            out.text = "Reading modules…"
            Thread {
                val r = sh("su -c 'ls /data/adb/modules 2>/dev/null; echo ---; for d in /data/adb/modules/*/; do grep -E \"^(name|version|author)=\" \$d/module.prop 2>/dev/null; echo; done'", 30)
                runOnUiThread { out.text = if (r.isBlank() || r == "---") "No modules found (or root not granted)." else r }
            }.start()
        }
        btn(mgr, "👥 Superuser Grants (allowlist, best-effort)", Color.parseColor("#0B3D66")) {
            out.text = "Reading allowlist…"
            Thread {
                val r = sh("su -c 'strings /data/adb/ksu/.allowlist 2>/dev/null | grep -E \"^[a-z][a-z0-9_]*(\\.[a-z0-9_]+)+$\" | sort -u'", 30)
                runOnUiThread { out.text = if (r.isBlank()) "No readable allowlist (KernelSU format/device dependent). Manage grants in the official KernelSU Manager." else "Granted packages:\n$r" }
            }.start()
        }
        btn(mgr, "🩺 Run Diagnostics", Color.parseColor("#0B3D66")) {
            out.text = "Running diagnostics…"
            Thread {
                val r = sh("echo == kernel ==; uname -a; echo == selinux ==; getenforce; echo == uptime ==; uptime; echo == storage ==; df -h /data | tail -1; echo == root ==; su -c id 2>&1", 30)
                lastReport = "XENO TEMP ROOT diagnostics\n${Build.MANUFACTURER} ${Build.MODEL} Android ${Build.VERSION.RELEASE} patch ${Build.VERSION.SECURITY_PATCH}\n$r"
                runOnUiThread { out.text = r }
            }.start()
        }
        mgr.addView(out)
        btn(mgr, "📋 Copy Diagnostics Report", Color.parseColor("#123A2A")) {
            if (lastReport.isBlank()) { Toast.makeText(this, "Run diagnostics first", Toast.LENGTH_SHORT).show(); return@btn }
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("xeno", lastReport))
            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
        }
        val links = cardView("🔗 OFFICIAL SOURCES")
        btn(links, "KernelSU — github.com/tiann/KernelSU", Color.parseColor("#0B3D66")) { open("https://github.com/tiann/KernelSU") }
        btn(links, "Magisk — github.com/topjohnwu/Magisk", Color.parseColor("#0B3D66")) { open("https://github.com/topjohnwu/Magisk") }
        btn(links, "APatch — github.com/bmax121/APatch", Color.parseColor("#0B3D66")) { open("https://github.com/bmax121/APatch") }
    }
    private fun open(u: String) { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))) } catch (e: Exception) { Toast.makeText(this, u, Toast.LENGTH_LONG).show() } }

    // ---------- PROFILES ----------
    private fun profilesTab() {
        val mine = Build.MANUFACTURER.lowercase()
        val profiles = listOf(
            Triple("Samsung", "Knox trips on unlock (warranty/banking impact). Temporary KernelSU LKM builds exist for some models/kernels; otherwise Magisk after unlock. Some carrier models: UNSUPPORTED.", "samsung"),
            Triple("Xiaomi / Redmi / POCO", "Bootloader unlock via official Mi Unlock (waiting period). Magisk/KernelSU widely supported after unlock.", "xiaomi"),
            Triple("Realme / Oppo / OnePlus", "OnePlus: unlockable, good KernelSU/Magisk support. Realme/Oppo: unlock limited by region/model; some UNSUPPORTED.", "oneplus"),
            Triple("Vivo", "Bootloader generally locked with no official unlock — most models UNSUPPORTED for root.", "vivo"),
            Triple("Google Pixel", "Official unlock, excellent Magisk/KernelSU support. Best-case root devices.", "google"),
            Triple("Motorola", "Official unlock codes for many models; Magisk supported. Carrier variants may be UNSUPPORTED.", "motorola"),
            Triple("Other manufacturers", "Check official KernelSU/Magisk/APatch support lists for your exact model + kernel before attempting anything.", "")
        )
        profiles.forEach { (name, desc, key) ->
            val c = cardView((if (key.isNotEmpty() && mine.contains(key)) "⭐ " else "") + name)
            c.addView(tv(desc, 13f, mut, false))
        }
        val w = cardView("🛟 SAFETY & RECOVERY")
        w.addView(tv("• Back up before any root attempt.\n• Temporary root disappears on reboot — that is normal, not a bug.\n• Never flash boot images from random videos; use official sources only.\n• If bootlooping: safe mode / reflash stock boot image with official firmware tools.\n• This app never modifies boot partitions and contains no exploit.", 13f, gold, false))
    }
}
