package com.presencestudio.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import org.json.JSONObject

class MainActivity : Activity() {
    private val bg = 0xff151722.toInt()
    private val surface = 0xff242738.toInt()
    private val muted = 0xffb8bbcf.toInt()
    private lateinit var root: LinearLayout
    private lateinit var fields: List<EditText>
    private lateinit var preview: TextView
    private fun dp(n: Int) = (n * resources.displayMetrics.density + 0.5f).toInt()
    private fun box(c: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(12).toFloat() }
    private fun label(s: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
    }
    private fun add(v: View, margin: Int = 12) {
        root.addView(v, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(margin) })
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20),dp(24),dp(20),dp(24)) }
        scroll.addView(root); setContentView(scroll)
        add(label("Presence Studio", 28f))
        add(label("Activity editor · Local preview", 14f, muted), 4)
        preview = label("", 18f).apply { background = box(surface); setPadding(dp(16),dp(16),dp(16),dp(16)) }
        add(preview, 24)
        fields = listOf("Activity name", "Details", "State").mapIndexed { i, title ->
            add(label(title, 14f, muted))
            EditText(this).apply {
                setText(listOf("My Activity", "Exploring", "Online")[i]); setSingleLine(true)
                setTextColor(Color.WHITE); background = box(surface)
                setPadding(dp(14),dp(12),dp(14),dp(12)); add(this, 6)
            }
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh() }
            override fun afterTextChanged(s: Editable?) {}
        }
        fields.forEach { it.addTextChangedListener(watcher) }; refresh()
        fun button(title: String, fn: () -> Unit) {
            add(Button(this).apply { text = title; setOnClickListener { fn() } })
        }
        button("Save preset") { save() }; button("Load preset") { load() }
        add(label("Preview only. Discord connection is not enabled.", 13f, muted))
    }
    private fun refresh() { preview.text = "ACTIVITY PREVIEW\n\n" + fields.joinToString("\n") { it.text.toString() } }
    private fun save() {
        val input = EditText(this).apply { hint = "Preset name" }
        AlertDialog.Builder(this).setTitle("Save preset").setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val key = input.text.toString().trim()
                if (key.isNotEmpty()) {
                    val data = JSONObject().put("values", org.json.JSONArray(fields.map { it.text.toString() }))
                    getSharedPreferences("presets", MODE_PRIVATE).edit().putString(key, data.toString()).apply()
                }
            }.show()
    }
    private fun load() {
        val prefs = getSharedPreferences("presets", MODE_PRIVATE)
        val keys = prefs.all.keys.sorted().toTypedArray()
        if (keys.isEmpty()) { Toast.makeText(this, "No saved presets", Toast.LENGTH_SHORT).show(); return }
        AlertDialog.Builder(this).setTitle("Load preset").setItems(keys) { _, index ->
            val values = JSONObject(prefs.getString(keys[index], "{}") ?: "{}").getJSONArray("values")
            fields.forEachIndexed { i, field -> field.setText(values.optString(i)) }
        }.setNegativeButton("Cancel", null).show()
    }
}
