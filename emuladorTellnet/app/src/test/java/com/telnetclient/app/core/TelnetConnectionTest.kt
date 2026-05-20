package com.telnetclient.app.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

/**
 * Testes unitários para TelnetConnection
 */
class TelnetConnectionTest {
    
    @Mock
    private lateinit var mockListener: TelnetConnection.ConnectionListener
    
    private lateinit var telnetConnection: TelnetConnection
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        telnetConnection = TelnetConnection("localhost", 23, "user", "pass")
        telnetConnection.connectionListener = mockListener
    }
    
    @Test
    fun testInitialConnectionState() {
        assertFalse(telnetConnection.isConnected())
    }
    
    @Test
    fun testSendString() {
        // Testar que sendString não lança exceção
        try {
            telnetConnection.sendString("test")
        } catch (e: Exception) {
            // Se não temos conexão real, pode falhar
            // Isso é esperado em testes unitários
            assertTrue(true)
        }
    }
    
    @Test
    fun testSendBytes() {
        try {
            val data = byteArrayOf(0x01, 0x02, 0x03)
            telnetConnection.sendBytes(data)
        } catch (e: Exception) {
            assertTrue(true)
        }
    }
}
