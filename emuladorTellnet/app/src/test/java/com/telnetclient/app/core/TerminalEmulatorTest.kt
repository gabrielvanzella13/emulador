package com.telnetclient.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Testes unitários para TerminalEmulator
 */
class TerminalEmulatorTest {
    
    private lateinit var emulator: TerminalEmulator
    
    @Before
    fun setup() {
        emulator = TerminalEmulator(80, 24)
    }
    
    @Test
    fun testSimpleCharacterInput() {
        val data = "Hello".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        assertEquals('H', buffer[0][0].char)
        assertEquals('e', buffer[0][1].char)
        assertEquals('l', buffer[0][2].char)
        assertEquals('l', buffer[0][3].char)
        assertEquals('o', buffer[0][4].char)
    }
    
    @Test
    fun testLineFeeds() {
        val data = "Line1\nLine2".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        
        // Primeira linha
        assertEquals('L', buffer[0][0].char)
        assertEquals('i', buffer[0][1].char)
        
        // Segunda linha
        assertEquals('L', buffer[1][0].char)
        assertEquals('i', buffer[1][1].char)
    }
    
    @Test
    fun testCarriageReturn() {
        val data = "Hello\rWorld".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        
        // CR deve voltar para o início da linha
        assertEquals('W', buffer[0][0].char)
        assertEquals('o', buffer[0][1].char)
        assertEquals('r', buffer[0][2].char)
    }
    
    @Test
    fun testCursorPosition() {
        val data = "Test".toByteArray()
        emulator.processData(data, data.size)
        
        val (x, y) = emulator.getCursorPosition()
        assertEquals(4, x) // Após "Test"
        assertEquals(0, y) // Primeira linha
    }
    
    @Test
    fun testResetTerminal() {
        val data = "Some text".toByteArray()
        emulator.processData(data, data.size)
        
        emulator.reset()
        
        val buffer = emulator.getScreenBuffer()
        assertEquals(' ', buffer[0][0].char)
        
        val (x, y) = emulator.getCursorPosition()
        assertEquals(0, x)
        assertEquals(0, y)
    }
    
    @Test
    fun testBackspace() {
        val data = byteArrayOf(
            'H'.code.toByte(),
            'e'.code.toByte(),
            'l'.code.toByte(),
            8 // Backspace
        )
        emulator.processData(data, data.size)
        
        val (x, _) = emulator.getCursorPosition()
        assertEquals(2, x) // Volta de 3 para 2
    }
    
    @Test
    fun testScrollBuffer() {
        // Encher mais de 24 linhas para trigger scroll
        val sb = StringBuilder()
        for (i in 0..30) {
            sb.append("Line $i\n")
        }
        
        val data = sb.toString().toByteArray()
        emulator.processData(data, data.size)
        
        val scrollBuffer = emulator.getScrollBuffer()
        assertTrue(scrollBuffer.size > 0) // Deve ter histórico
    }
    
    @Test
    fun testANSIColorSequence() {
        // ESC[31m = Vermelho
        val data = "\u001B[31mRed".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        assertEquals('R', buffer[0][0].char)
        assertEquals('e', buffer[0][1].char)
        assertEquals('d', buffer[0][2].char)
    }
    
    @Test
    fun testClearScreen() {
        // Primeiro, escrever algo
        val data1 = "Some text".toByteArray()
        emulator.processData(data1, data1.size)
        
        // Depois, limpar (ESC[2J)
        val data2 = "\u001B[2J".toByteArray()
        emulator.processData(data2, data2.size)
        
        val buffer = emulator.getScreenBuffer()
        assertEquals(' ', buffer[0][0].char)
    }
    
    @Test
    fun testClearLine() {
        // ESC[K = limpar linha
        val data = "Text\u001B[K".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        assertEquals('T', buffer[0][0].char)
    }
    
    @Test
    fun testMultipleLines() {
        val data = "Line 1\nLine 2\nLine 3".toByteArray()
        emulator.processData(data, data.size)
        
        val buffer = emulator.getScreenBuffer()
        
        // Validar cada linha
        assertEquals('L', buffer[0][0].char)
        assertEquals('L', buffer[1][0].char)
        assertEquals('L', buffer[2][0].char)
    }
}
