package com.desafimc.addons

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray

class MainActivity : Activity() {
    private val ink = Color.rgb(25, 41, 32)
    private val muted = Color.rgb(99, 115, 104)
    private val green = Color.rgb(41, 112, 68)
    private val canvas = Color.rgb(245, 248, 244)
    private lateinit var list: LinearLayout
    private lateinit var search: EditText
    private var addons = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addons = JSONArray(assets.open("addons.json").bufferedReader().use { it.readText() })
        buildScreen()
        renderAddons()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(canvas)
            setPadding(dp(20), dp(24), dp(20), dp(12))
        }
        root.addView(label("ADDONS-MC", 13, green, true))
        root.addView(label("Descubre tu próximo mundo", 26, ink, true).apply {
            setPadding(0, dp(8), 0, dp(6))
        })
        root.addView(label("Addons de Minecraft, listos para explorar.", 15, muted, false))

        search = EditText(this).apply {
            hint = "Buscar addons"
            setSingleLine(true)
            textSize = 15f
            setTextColor(ink)
            setHintTextColor(muted)
            background = rounded(Color.WHITE, 14)
            setPadding(dp(14), 0, dp(14), 0)
        }
        root.addView(search, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
        ).apply { topMargin = dp(20); bottomMargin = dp(12) })
        search.addTextChangedListener(SimpleTextWatcher { renderAddons() })

        val scroll = ScrollView(this).apply { isFillViewport = true }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(0, 0, 1f))
        root.addView(label(
            "Descarga solo addons de fuentes en las que confíes.",
            12, muted, false
        ).apply { setPadding(0, dp(10), 0, dp(4)) })
        setContentView(root)
    }

    private fun renderAddons() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val query = search.text.toString().trim().lowercase()
        var matches = 0
        for (index in 0 until addons.length()) {
            val addon = addons.optJSONObject(index) ?: continue
            val title = addon.optString("title").trim()
            val description = addon.optString("description").trim()
            val category = addon.optString("category", "Addon").trim()
            val url = addon.optString("fileUrl").trim()
            if (title.isEmpty() || (query.isNotEmpty() &&
                    !"$title $description $category".lowercase().contains(query))) continue
            list.addView(addonCard(title, description, category, url))
            matches++
        }
        if (matches == 0) {
            val emptyTitle = if (query.isEmpty()) "El catálogo está empezando" else "Sin resultados"
            val emptyBody = if (query.isEmpty()) {
                "Pronto encontrarás addons aquí. El catálogo se actualiza desde el proyecto."
            } else {
                "Prueba con otro nombre o categoría."
            }
            list.addView(label(emptyTitle, 20, ink, true).apply {
                setPadding(0, dp(30), 0, dp(8))
            })
            list.addView(label(emptyBody, 14, muted, false))
        }
    }

    private fun addonCard(title: String, description: String, category: String, url: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.WHITE, 16)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        card.addView(label(category.uppercase(), 11, green, true))
        card.addView(label(title, 19, ink, true).apply {
            setPadding(0, dp(7), 0, dp(5))
        })
        card.addView(label(description, 14, muted, false))
        val download = Button(this).apply {
            text = "Descargar addon"
            isAllCaps = false
            setTextColor(Color.WHITE)
            textSize = 14f
            background = rounded(green, 10)
            setOnClickListener { downloadAddon(title, url) }
        }
        card.addView(download, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
        ).apply { topMargin = dp(14) })
        return card.also {
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = dp(12)
            it.layoutParams = params
        }
    }

    private fun downloadAddon(title: String, rawUrl: String) {
        val uri = Uri.parse(rawUrl)
        if (uri.scheme != "https" || uri.host.isNullOrBlank()) {
            Toast.makeText(this, "El enlace de descarga no es válido.", Toast.LENGTH_LONG).show()
            return
        }
        val request = DownloadManager.Request(uri)
            .setTitle(title)
            .setDescription("Descargando addon de Minecraft")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, downloadName(title, uri))
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
        Toast.makeText(this, "Descarga iniciada. Revisa Descargas.", Toast.LENGTH_LONG).show()
    }

    private fun downloadName(title: String, uri: Uri): String {
        val extension = uri.lastPathSegment?.substringAfterLast('.', "")
            ?.takeIf { it in setOf("mcaddon", "mcpack", "zip") } ?: "mcaddon"
        val safeTitle = title.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60)
        return "$safeTitle.$extension"
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.START
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

private class SimpleTextWatcher(private val onChange: () -> Unit) :
    android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = onChange()
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}
