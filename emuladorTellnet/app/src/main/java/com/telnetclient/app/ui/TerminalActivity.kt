package com.telnetclient.app.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.telnetclient.app.R
import com.telnetclient.app.core.TelnetConnection
import com.telnetclient.app.core.TerminalEmulator

/**
 * Tela do terminal - emulador Telnet
 */
class TerminalActivity : AppCompatActivity(), TelnetConnection.ConnectionListener {
    
    private lateinit var tvTerminal: TextView
    private lateinit var edtInput: EditText
    private lateinit var btnSend: Button
    private lateinit var btnDisconnect: Button
    
    private lateinit var telnetConnection: TelnetConnection
    private lateinit var terminalEmulator: TerminalEmulator
    
    private var hostname = ""
    private var port = 23
    private var username = ""
    private var password = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terminal)
        
        // Obter dados do Intent
        hostname = intent.getStringExtra("hostname") ?: ""
        port = intent.getIntExtra("port", 23)
        username = intent.getStringExtra("username") ?: ""
        password = intent.getStringExtra("password") ?: ""
        
        setupViews()
        connectToServer()
    }
    
    private fun setupViews() {
        tvTerminal = findViewById(R.id.tvTerminal)
        edtInput = findViewById(R.id.edtInput)
        btnSend = findViewById(R.id.btnSend)
        btnDisconnect = findViewById(R.id.btnDisconnect)
        
        // Configurar fonte monoespacial
        tvTerminal.typeface = android.graphics.Typeface.MONOSPACE
        
        btnSend.setOnClickListener {
            val input = edtInput.text.toString()
            if (input.isNotEmpty()) {
                telnetConnection.sendString(input + "\r\n")
                edtInput.text.clear()
            }
        }
        
        btnDisconnect.setOnClickListener {
            telnetConnection.disconnect()
            finish()
        }
    }
    
    private fun connectToServer() {
        terminalEmulator = TerminalEmulator(80, 24)
        telnetConnection = TelnetConnection(hostname, port, username, password)
        telnetConnection.connectionListener = this
        
        telnetConnection.connect()
    }
    
    override fun onDataReceived(data: ByteArray, length: Int) {
        // Processar dados no terminal emulator
        terminalEmulator.processData(data, length)
        
        // Atualizar UI na main thread
        runOnUiThread {
            updateTerminalView()
        }
    }
    
    override fun onConnectionEstablished() {
        runOnUiThread {
            Toast.makeText(this, "Conectado!", Toast.LENGTH_SHORT).show()
            tvTerminal.append("=== CONECTADO ===\n")
        }
    }
    
    override fun onConnectionClosed() {
        runOnUiThread {
            Toast.makeText(this, "Desconectado", Toast.LENGTH_SHORT).show()
            tvTerminal.append("\n=== CONEXÃO FECHADA ===\n")
        }
    }
    
    override fun onError(error: String) {
        runOnUiThread {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            tvTerminal.append("\n[ERRO] $error\n")
        }
    }
    
    private fun updateTerminalView() {
        val buffer = terminalEmulator.getScreenBuffer()
        val text = StringBuilder()
        
        for (line in buffer) {
            for (char in line) {
                text.append(char.char)
            }
            text.append("\n")
        }
        
        tvTerminal.text = text.toString()
        
        // Scroll para o final
        tvTerminal.post {
            val scrollAmount = tvTerminal.layout.getLineTop(tvTerminal.lineCount) - tvTerminal.height
            if (scrollAmount > 0) {
                tvTerminal.scrollTo(0, scrollAmount)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        if (telnetConnection.isConnected()) {
            telnetConnection.disconnect()
        }
    }
}
