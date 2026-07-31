package app.vidown.data.python

import android.content.Context
import java.io.File

object CookieHelper {
    fun saveNetscapeCookies(context: Context, siteName: String, cookieString: String) {
        val domain = when (siteName.lowercase()) {
            "youtube" -> ".youtube.com"
            "instagram" -> ".instagram.com"
            "twitter", "x" -> ".twitter.com"
            "tiktok" -> ".tiktok.com"
            else -> ""
        }
        if (domain.isEmpty() || cookieString.isBlank()) return

        val cookieFile = File(context.filesDir, "cookies_${siteName.lowercase()}.txt")
        val builder = StringBuilder()
        builder.append("# Netscape HTTP Cookie File\n")
        builder.append("# This file is generated automatically by Vidown\n\n")

        val pairs = cookieString.split(";")
        for (pair in pairs) {
            val parts = pair.split("=", limit = 2)
            if (parts.size == 2) {
                val name = parts[0].trim()
                val value = parts[1].trim()
                builder.append("$domain\tTRUE\t/\tTRUE\t2147483647\t$name\t$value\n")
            }
        }

        cookieFile.writeText(builder.toString())
        combineAllCookies(context)
    }

    fun deleteCookies(context: Context, siteName: String) {
        val cookieFile = File(context.filesDir, "cookies_${siteName.lowercase()}.txt")
        if (cookieFile.exists()) {
            cookieFile.delete()
        }
        combineAllCookies(context)
    }

    fun hasCookies(context: Context, siteName: String): Boolean {
        val cookieFile = File(context.filesDir, "cookies_${siteName.lowercase()}.txt")
        return cookieFile.exists() && cookieFile.length() > 50
    }

    fun combineAllCookies(context: Context) {
        val sites = listOf("youtube", "instagram", "twitter", "tiktok", "custom")
        val combinedFile = File(context.filesDir, "cookies.txt")
        val builder = StringBuilder()
        builder.append("# Netscape HTTP Cookie File\n\n")

        var hasAny = false
        for (site in sites) {
            val f = File(context.filesDir, "cookies_$site.txt")
            if (f.exists()) {
                val content = f.readText().lines()
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .joinToString("\n")
                if (content.isNotBlank()) {
                    builder.append("# --- Cookies for $site ---\n")
                    builder.append(content)
                    builder.append("\n\n")
                    hasAny = true
                }
            }
        }

        if (hasAny) {
            combinedFile.writeText(builder.toString())
        } else {
            if (combinedFile.exists()) {
                combinedFile.delete()
            }
        }
    }

    fun importCustomNetscapeCookies(context: Context, rawText: String): Int {
        val lines = rawText.lines()
        val validLines = mutableListOf<String>()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            if (trimmed.startsWith("#")) {
                validLines.add(line)
                continue
            }

            val parts = trimmed.split("\t")
            if (parts.size >= 6) {
                validLines.add(line)
            } else {
                val spaceParts = trimmed.split(Regex("\\s+"))
                if (spaceParts.size >= 6) {
                    validLines.add(spaceParts.joinToString("\t"))
                }
            }
        }

        val customFile = File(context.filesDir, "cookies_custom.txt")
        if (validLines.isEmpty()) {
            if (customFile.exists()) customFile.delete()
            combineAllCookies(context)
            return 0
        }

        val content = "# Netscape HTTP Cookie File\n" + validLines.joinToString("\n")
        customFile.writeText(content)
        combineAllCookies(context)

        return validLines.count { it.isNotBlank() && !it.trim().startsWith("#") }
    }

    fun getCustomCookieCount(context: Context): Int {
        val customFile = File(context.filesDir, "cookies_custom.txt")
        if (!customFile.exists()) return 0
        return customFile.readText().lines().count { it.isNotBlank() && !it.trim().startsWith("#") }
    }

    fun getTotalCookieCount(context: Context): Int {
        val combinedFile = File(context.filesDir, "cookies.txt")
        if (!combinedFile.exists()) return 0
        return combinedFile.readText().lines().count { it.isNotBlank() && !it.trim().startsWith("#") }
    }

    fun exportCookiesText(context: Context): String? {
        val combinedFile = File(context.filesDir, "cookies.txt")
        return if (combinedFile.exists() && combinedFile.length() > 10) {
            combinedFile.readText()
        } else {
            null
        }
    }

    fun clearAllCookies(context: Context) {
        val sites = listOf("youtube", "instagram", "twitter", "tiktok", "custom")
        for (site in sites) {
            val f = File(context.filesDir, "cookies_$site.txt")
            if (f.exists()) f.delete()
        }
        val combinedFile = File(context.filesDir, "cookies.txt")
        if (combinedFile.exists()) combinedFile.delete()
    }

    fun getCombinedCookiesPath(context: Context): String? {
        val combinedFile = File(context.filesDir, "cookies.txt")
        return if (combinedFile.exists() && combinedFile.length() > 20) {
            combinedFile.absolutePath
        } else {
            null
        }
    }
}
