package com.telnetclient.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.telnetclient.app.R
import com.telnetclient.app.core.CredentialManager

/**
 * Tela de login/configuração
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var edtHostname: EditText
    private lateinit var edtPort: EditText
    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnConnect: Button
    private lateinit var credentialManager: CredentialManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Inicializar
        credentialManager = CredentialManager(this)
        setupViews()
        loadLastConnection()
    }
    
    private fun setupViews() {
        edtHostname = findViewById(R.id.edtHostname)
        edtPort = findViewById(R.id.edtPort)
        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnConnect = findViewById(R.id.btnConnect)
        
        btnConnect.setOnClickListener {
            connectToServer()
        }
    }
    
    private fun connectToServer() {
        val hostname = edtHostname.text.toString().trim()
        val port = edtPort.text.toString().toIntOrNull() ?: 23
        val username = edtUsername.text.toString().trim()
        val password = edtPassword.text.toString()
        
        // Validar
        if (hostname.isEmpty()) {
            Toast.makeText(this, "Digite o hostname/IP", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (username.isEmpty()) {
            Toast.makeText(this, "Digite o usuário", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (password.isEmpty()) {
            Toast.makeText(this, "Digite a senha", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Salvar configuração
        credentialManager.saveHost(
            id = "default",
            hostname = hostname,
            port = port,
            username = username,
            password = password
        )
        
        // Ir para TerminalActivity
        val intent = Intent(this, TerminalActivity::class.java).apply {
            putExtra("hostname", hostname)
            putExtra("port", port)
            putExtra("username", username)
            putExtra("password", password)
        }
        startActivity(intent)
    }
    
    private fun loadLastConnection() {
        val lastHost = credentialManager.getHost("default")
        if (lastHost != null) {
            edtHostname.setText(lastHost.hostname)
            edtPort.setText(lastHost.port.toString())
            edtUsername.setText(lastHost.username)
            // Não pre-carregar senha por segurança
        }
    }
}
