package com.example.pg77slot.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameHistoryItem(
    val id: String,
    val gameName: String,
    val bet: Long,
    val win: Long,
    val timestamp: Long
)

object GameRepository {
    private const val PREF_NAME = "pg77_slot_prefs"
    private const val KEY_BALANCE = "virtual_coin_balance"
    private const val KEY_USERNAME = "active_username"

    private lateinit var prefs: SharedPreferences

    private val _balance = MutableStateFlow(1250000L)
    val balance: StateFlow<Long> = _balance.asStateFlow()

    private val _username = MutableStateFlow("Player77")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _history = MutableStateFlow<List<GameHistoryItem>>(emptyList())
    val history: StateFlow<List<GameHistoryItem>> = _history.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedBalance = prefs.getLong(KEY_BALANCE, 1250000L)
        val savedUser = prefs.getString(KEY_USERNAME, "Player77") ?: "Player77"
        _balance.value = savedBalance
        _username.value = savedUser
    }

    fun updateBalance(amountChange: Long): Long {
        val newBal = (_balance.value + amountChange).coerceAtLeast(0L)
        _balance.value = newBal
        prefs.edit().putLong(KEY_BALANCE, newBal).apply()
        return newBal
    }

    fun setBalance(newBal: Long) {
        val bal = newBal.coerceAtLeast(0L)
        _balance.value = bal
        prefs.edit().putLong(KEY_BALANCE, bal).apply()
    }

    fun setUsername(name: String) {
        _username.value = name
        prefs.edit().putString(KEY_USERNAME, name).apply()
    }

    fun addHistory(gameName: String, bet: Long, win: Long) {
        val item = GameHistoryItem(
            id = System.currentTimeMillis().toString(),
            gameName = gameName,
            bet = bet,
            win = win,
            timestamp = System.currentTimeMillis()
        )
        val updated = listOf(item) + _history.value.take(49)
        _history.value = updated
    }
}
