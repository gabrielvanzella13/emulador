package com.telnetclient.app.core

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Gerenciador de credenciais com criptografia
 */
class CredentialManager(context: Context) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPreferences = EncryptedSharedPreferences.create(
        context,
        "telnet_credentials",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    private val regularPreferences = context.getSharedPreferences("telnet_hosts", Context.MODE_PRIVATE)
    
    /**
     * Salvar configuração de host
     */
    fun saveHost(id: String, hostname: String, port: Int, username: String, password: String) {
        regularPreferences.edit().apply {
            putString("${id}_hostname", hostname)
            putInt("${id}_port", port)
            putString("${id}_username", username)
            apply()
        }
        
        encryptedPreferences.edit().apply {
            putString("${id}_password", password)
            apply()
        }
    }
    
    /**
     * Obter configuração de host
     */
    fun getHost(id: String): HostConfig? {
        val hostname = regularPreferences.getString("${id}_hostname", null)
        val port = regularPreferences.getInt("${id}_port", 23)
        val username = regularPreferences.getString("${id}_username", null)
        val password = encryptedPreferences.getString("${id}_password", null)
        
        return if (hostname != null && username != null && password != null) {
            HostConfig(id, hostname, port, username, password)
        } else {
            null
        }
    }
    
    /**
     * Listar todos os hosts salvos
     */
    fun listHosts(): List<HostConfig> {
        val hosts = mutableListOf<HostConfig>()
        
        regularPreferences.all.forEach { (key, _) ->
            if (key.endsWith("_hostname")) {
                val id = key.replace("_hostname", "")
                getHost(id)?.let { hosts.add(it) }
            }
        }
        
        return hosts
    }
    
    /**
     * Deletar host
     */
    fun deleteHost(id: String) {
        regularPreferences.edit().apply {
            remove("${id}_hostname")
            remove("${id}_port")
            remove("${id}_username")
            apply()
        }
        
        encryptedPreferences.edit().apply {
            remove("${id}_password")
            apply()
        }
    }
    
    /**
     * Modelo de dados para Host
     */
    data class HostConfig(
        val id: String,
        val hostname: String,
        val port: Int,
        val username: String,
        val password: String
    )
}
