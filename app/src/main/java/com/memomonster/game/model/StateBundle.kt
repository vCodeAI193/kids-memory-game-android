package com.memomonster.game.model

/**
 * Kleiner Schlüssel-Wert-Speicher für bundle-fähige Primitive. Trennt die
 * Zustands-Kodierung ([GameStateCodec]) von der Android-Welt: In der App
 * schreibt eine Implementierung in den `SavedStateHandle`, im Test in eine Map.
 */
interface StateBundle {
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)
    fun putString(key: String, value: String)
    fun putIntArray(key: String, value: IntArray)
    fun putBooleanArray(key: String, value: BooleanArray)

    fun getInt(key: String): Int?
    fun getBoolean(key: String): Boolean?
    fun getString(key: String): String?
    fun getIntArray(key: String): IntArray?
    fun getBooleanArray(key: String): BooleanArray?
}

/** In-Memory-Implementierung – Grundlage der Save-/Restore-Tests. */
class MapStateBundle(
    private val values: MutableMap<String, Any> = mutableMapOf(),
) : StateBundle {

    override fun putInt(key: String, value: Int) {
        values[key] = value
    }

    override fun putBoolean(key: String, value: Boolean) {
        values[key] = value
    }

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun putIntArray(key: String, value: IntArray) {
        values[key] = value
    }

    override fun putBooleanArray(key: String, value: BooleanArray) {
        values[key] = value
    }

    override fun getInt(key: String): Int? = values[key] as? Int
    override fun getBoolean(key: String): Boolean? = values[key] as? Boolean
    override fun getString(key: String): String? = values[key] as? String
    override fun getIntArray(key: String): IntArray? = values[key] as? IntArray
    override fun getBooleanArray(key: String): BooleanArray? = values[key] as? BooleanArray

    /** Entfernt einen Eintrag – für Tests mit unvollständigen Daten. */
    fun remove(key: String) {
        values.remove(key)
    }
}
