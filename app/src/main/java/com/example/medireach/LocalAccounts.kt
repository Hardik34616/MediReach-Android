package com.example.medireach

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Only stable catalogue IDs are stored. Android drawable IDs change between builds.
class LocalAccounts(context: Context) {
    private val prefs = context.getSharedPreferences("customers", Context.MODE_PRIVATE)
    private val files = context.noBackupFilesDir

    fun exists(key: String) = prefs.contains("user-$key")
    fun restore() = load(prefs.getString("active", "").orEmpty())
    fun discard(file: String?) {
        if (file != null && file.startsWith("rx-") && '/' !in file) File(files, file).delete()
    }
    private fun encode(items: Map<Medicine, Int>) = JSONObject(items.mapKeys { it.key.id })
    private fun decode(items: JSONObject) = items.keys().asSequence().mapNotNull { id ->
        catalogue.find { it.id == id }?.let { it to items.getInt(id) }
    }.toMap()

    fun save(s: PharmacyState) {
        val edit = prefs.edit().putString("active", s.account)
        if (s.account.isNotEmpty()) {
            val addresses = JSONArray()
            s.addresses.forEach { addresses.put(JSONArray(listOf(it.label, it.street, it.city, it.pin))) }
            val history = JSONArray()
            s.orders.forEach {
                history.put(JSONObject().put("number", it.number).put("items", encode(it.items))
                    .put("address", it.location).put("payment", it.payment)
                    .put("time", it.created).put("approved", it.approved))
            }
            val json = JSONObject().put("name", s.name).put("portrait", s.portrait)
                .put("addresses", addresses).put("cart", encode(s.cart)).put("history", history)
                .put("attachment", s.attachment).put("review", s.review)
                .put("alerts", s.alerts).put("haptics", s.haptics)
            edit.putString("user-${s.account}", json.toString())
        }
        edit.apply()
    }

    fun load(key: String): PharmacyState? {
        val obj = JSONObject(prefs.getString("user-$key", null) ?: return null)
        val a = obj.getJSONArray("addresses")
        val history = obj.getJSONArray("history")
        val file = obj.optString("attachment").takeIf {
            it == "sample" || it.startsWith("rx-") && File(files, it).isFile
        }
        return PharmacyState(account = key, name = obj.getString("name"), portrait = obj.getInt("portrait"),
            addresses = List(a.length()) { i ->
                val row = a.getJSONArray(i)
                Address(row.getString(0), row.getString(1), row.getString(2), row.getString(3))
            }, cart = decode(obj.getJSONObject("cart")), orders = List(history.length()) { i ->
                val o = history.getJSONObject(i)
                Order(o.getInt("number"), decode(o.getJSONObject("items")), o.getString("address"),
                    o.getString("payment"), o.getLong("time"), o.getBoolean("approved"))
            }, attachment = file, review = if (file == null) 0 else obj.optLong("review"),
            alerts = obj.optBoolean("alerts", true), haptics = obj.optBoolean("haptics", true))
    }
}
