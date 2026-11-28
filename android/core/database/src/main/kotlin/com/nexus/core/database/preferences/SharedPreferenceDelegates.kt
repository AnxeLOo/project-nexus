package com.nexus.core.database.preferences

import android.content.SharedPreferences
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Property delegates do Kotlin para leitura e escrita tipada em [SharedPreferences].
 * Utiliza [SharedPreferences.Editor.apply] para gravação assíncrona em disco sem bloquear a main thread.
 */
fun stringPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: String
): ReadWriteProperty<Any, String> = object : ReadWriteProperty<Any, String> {
    override fun getValue(thisRef: Any, property: KProperty<*>): String =
        preferences.getString(key, defaultValue) ?: defaultValue

    override fun setValue(thisRef: Any, property: KProperty<*>, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}

fun intPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Int
): ReadWriteProperty<Any, Int> = object : ReadWriteProperty<Any, Int> {
    override fun getValue(thisRef: Any, property: KProperty<*>): Int =
        preferences.getInt(key, defaultValue)

    override fun setValue(thisRef: Any, property: KProperty<*>, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }
}

fun booleanPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Boolean
): ReadWriteProperty<Any, Boolean> = object : ReadWriteProperty<Any, Boolean> {
    override fun getValue(thisRef: Any, property: KProperty<*>): Boolean =
        preferences.getBoolean(key, defaultValue)

    override fun setValue(thisRef: Any, property: KProperty<*>, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }
}

inline fun <reified E : Enum<E>> enumPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: E
): ReadWriteProperty<Any, E> = object : ReadWriteProperty<Any, E> {
    override fun getValue(thisRef: Any, property: KProperty<*>): E {
        val stored = preferences.getString(key, defaultValue.name) ?: return defaultValue
        return enumValues<E>().firstOrNull { it.name == stored } ?: defaultValue
    }

    override fun setValue(thisRef: Any, property: KProperty<*>, value: E) {
        preferences.edit().putString(key, value.name).apply()
    }
}
