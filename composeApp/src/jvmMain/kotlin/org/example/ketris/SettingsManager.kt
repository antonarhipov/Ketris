package org.example.ketris

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.example.ketris.core.Settings
import java.io.File
import java.io.IOException

/**
 * Desktop-specific settings manager that handles persistence to JSON files.
 * Stores settings in the user's home directory under .ketris/
 */
class SettingsManager {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    private val settingsDir = File(System.getProperty("user.home"), ".ketris")
    private val settingsFile = File(settingsDir, "settings.json")
    
    init {
        // Ensure settings directory exists
        if (!settingsDir.exists()) {
            settingsDir.mkdirs()
        }
    }
    
    /**
     * Load settings from file, or return default settings if file doesn't exist or is corrupted.
     */
    fun loadSettings(): Settings {
        return try {
            if (settingsFile.exists()) {
                val jsonString = settingsFile.readText()
                json.decodeFromString<Settings>(jsonString)
            } else {
                Settings.default()
            }
        } catch (e: Exception) {
            println("Warning: Failed to load settings from ${settingsFile.absolutePath}: ${e.message}")
            println("Using default settings instead.")
            Settings.default()
        }
    }
    
    /**
     * Save settings to file.
     * @return true if successful, false if failed
     */
    fun saveSettings(settings: Settings): Boolean {
        return try {
            val jsonString = json.encodeToString(settings)
            settingsFile.writeText(jsonString)
            println("Settings saved to ${settingsFile.absolutePath}")
            true
        } catch (e: IOException) {
            println("Error: Failed to save settings to ${settingsFile.absolutePath}: ${e.message}")
            false
        }
    }
    
    /**
     * Get the path where settings are stored.
     */
    fun getSettingsPath(): String = settingsFile.absolutePath
    
    /**
     * Check if settings file exists.
     */
    fun settingsFileExists(): Boolean = settingsFile.exists()
    
    /**
     * Delete the settings file (reset to defaults).
     * @return true if successful or file didn't exist, false if failed
     */
    fun resetSettings(): Boolean {
        return try {
            if (settingsFile.exists()) {
                settingsFile.delete()
                println("Settings file deleted: ${settingsFile.absolutePath}")
            }
            true
        } catch (e: Exception) {
            println("Error: Failed to delete settings file: ${e.message}")
            false
        }
    }
}