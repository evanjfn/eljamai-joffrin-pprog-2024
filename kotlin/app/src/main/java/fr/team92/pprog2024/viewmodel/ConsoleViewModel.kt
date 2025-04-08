package fr.team92.pprog2024.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.core.content.edit

/**
 * ViewModel pour la console
 * @param application Application
 */
class ConsoleViewModel(application: Application) : AndroidViewModel(application) {

    private val _messages = mutableStateListOf<String>()
    val messages: MutableList<String> get() = _messages

    init {
        restoreMessages()
    }

    /**
     * Ajoute un message à la console
     * @param message Message à ajouter
     */
    fun addMessage(message: String) {
        _messages.add(message)
    }

    /**
     * Sauvegarde les messages de la console
     */
    fun saveMessages() {
        val sharedPreferences = getApplication<Application>().getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit { putStringSet("consoleMessages", _messages.toSet()) }
    }

    /**
     * Restaure les messages de la console
     */
    private fun restoreMessages() {
        val sharedPreferences = getApplication<Application>().getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
        val savedMessages = sharedPreferences.getStringSet("consoleMessages", emptySet())?.toList() ?: emptyList()
        _messages.clear()
        _messages.addAll(savedMessages)
    }
}