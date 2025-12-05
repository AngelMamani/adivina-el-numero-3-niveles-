package com.unamad.adivinanumero

import android.content.Context
import android.content.SharedPreferences

object UserPreferences {
    private const val PREFS_NAME = "user_prefs"
    private const val KEY_USERNAME = "username"
    private const val KEY_USER_ID = "user_id"

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveUsername(context: Context, userId: String, username: String) {
        val prefs = getSharedPreferences(context)
        prefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_USER_ID, userId)
            .apply()
    }

    fun getUsername(context: Context, userId: String): String? {
        val prefs = getSharedPreferences(context)
        val savedUserId = prefs.getString(KEY_USER_ID, null)
        return if (savedUserId == userId) {
            prefs.getString(KEY_USERNAME, null)
        } else {
            null
        }
    }

    fun hasUsername(context: Context, userId: String): Boolean {
        return getUsername(context, userId) != null
    }

    fun clearUsername(context: Context) {
        val prefs = getSharedPreferences(context)
        prefs.edit()
            .remove(KEY_USERNAME)
            .remove(KEY_USER_ID)
            .apply()
    }
}

