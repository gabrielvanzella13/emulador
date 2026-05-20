package com.telnetclient.app.core

import org.apache.commons.net.telnet.TelnetClient
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Gerenciador de conexão Telnet
 * Responsável por estabelecer e manter conexão com servidor Telnet
 */
class TelnetConnection(
    private val hostname: String,
    private val port: Int,
    private val username: String,
    private val password: String
) {
    
    private var telnetClient: TelnetClient? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null
    private var readerThread: Thread? = null
    private var isConnected = false
    
    // Listener para eventos de conexão
    var connectionListener: ConnectionListener? = null
    
    interface ConnectionListener {
        fun onDataReceived(data: ByteArray, length: Int)
        fun onConnectionEstablished()
        fun onConnectionClosed()
        fun onError(error: String)
    }
    
    /**
     * Conectar ao servidor Telnet
     */
    fun connect() {
        try {
            telnetClient = TelnetClient()
            telnetClient?.connect(hostname, port)
            
            inputStream = telnetClient?.inputStream
            outputStream = telnetClient?.outputStream
            
            if (inputStream != null && outputStream != null) {
                isConnected = true
                connectionListener?.onConnectionEstablished()
                
                // Iniciar thread de leitura
                startReaderThread()
            } else {
                throw IOException("Não foi possível obter streams")
            }
        } catch (e: IOException) {
            connectionListener?.onError("Erro ao conectar: ${e.message}")
        }
    }
    
    /**
     * Desconectar do servidor
     */
    fun disconnect() {
        try {
            isConnected = false
            readerThread?.interrupt()
            telnetClient?.disconnect()
            connectionListener?.onConnectionClosed()
        } catch (e: Exception) {
            connectionListener?.onError("Erro ao desconectar: ${e.message}")
        }
    }
    
    /**
     * Enviar dados (string)
     */
    fun sendString(data: String) {
        try {
            outputStream?.write(data.toByteArray())
            outputStream?.flush()
        } catch (e: IOException) {
            connectionListener?.onError("Erro ao enviar dados: ${e.message}")
        }
    }
    
    /**
     * Enviar dados (bytes)
     */
    fun sendBytes(data: ByteArray) {
        try {
            outputStream?.write(data)
            outputStream?.flush()
        } catch (e: IOException) {
            connectionListener?.onError("Erro ao enviar dados: ${e.message}")
        }
    }
    
    /**
     * Verificar se está conectado
     */
    fun isConnected(): Boolean = isConnected && telnetClient?.isConnected == true
    
    /**
     * Thread contínua de leitura de dados do servidor
     */
    private fun startReaderThread() {
        readerThread = Thread {
            val buffer = ByteArray(4096)
            try {
                while (isConnected) {
                    val bytesRead = inputStream?.read(buffer) ?: -1
                    
                    if (bytesRead > 0) {
                        connectionListener?.onDataReceived(buffer, bytesRead)
                    } else if (bytesRead < 0) {
                        // Conexão fechada pelo servidor
                        isConnected = false
                        connectionListener?.onConnectionClosed()
                        break
                    }
                }
            } catch (e: IOException) {
                if (isConnected) {
                    connectionListener?.onError("Erro ao ler dados: ${e.message}")
                }
                isConnected = false
            }
        }
        readerThread?.start()
    }
}
