package com.telnetclient.app.core

/**
 * Emulador de terminal VT100/ANSI simples
 * Responsável por:
 * - Parsing de sequências ANSI
 * - Armazenar estado da tela
 * - Aplicar cores e atributos
 */
class TerminalEmulator(width: Int = 80, height: Int = 24) {
    
    // Dimensões da tela
    private val screenWidth = width
    private val screenHeight = height
    
    // Buffer da tela: array de TerminalChar
    private val screenBuffer = Array(screenHeight) { 
        Array(screenWidth) { TerminalChar(' ', 0xFFFFFFFF.toInt(), 0xFF000000.toInt()) } 
    }
    
    // Posição atual do cursor
    private var cursorX = 0
    private var cursorY = 0
    
    // Cores atuais
    private var currentForeground = 0xFFFFFFFF.toInt()
    private var currentBackground = 0xFF000000.toInt()
    
    // Scroll buffer (histórico)
    private val scrollBuffer = mutableListOf<Array<TerminalChar>>()
    private val maxScrollLines = 1000
    
    /**
     * Processar dados recebidos do servidor
     */
    fun processData(data: ByteArray, length: Int) {
        var i = 0
        while (i < length) {
            val byte = data[i].toInt() and 0xFF
            
            when (byte) {
                27 -> { // ESC - sequência ANSI
                    i = processEscapeSequence(data, i, length)
                }
                10 -> { // LF (line feed)
                    cursorY++
                    if (cursorY >= screenHeight) {
                        scrollUp()
                        cursorY = screenHeight - 1
                    }
                }
                13 -> { // CR (carriage return)
                    cursorX = 0
                }
                8 -> { // Backspace
                    if (cursorX > 0) cursorX--
                }
                else -> {
                    // Caractere normal
                    if (cursorX < screenWidth && cursorY < screenHeight) {
                        screenBuffer[cursorY][cursorX] = TerminalChar(
                            byte.toChar(),
                            currentForeground,
                            currentBackground
                        )
                        cursorX++
                        
                        if (cursorX >= screenWidth) {
                            cursorX = 0
                            cursorY++
                            if (cursorY >= screenHeight) {
                                scrollUp()
                                cursorY = screenHeight - 1
                            }
                        }
                    }
                }
            }
            i++
        }
    }
    
    /**
     * Processar sequência ANSI (ESC [...[m, etc)
     */
    private fun processEscapeSequence(data: ByteArray, startIndex: Int, length: Int): Int {
        if (startIndex + 1 >= length) return startIndex
        
        if (data[startIndex + 1].toInt() == 0x5B) { // ESC [
            var i = startIndex + 2
            var params = mutableListOf<Int>()
            var currentParam = ""
            
            while (i < length) {
                val char = data[i].toChar()
                
                when {
                    char.isDigit() -> currentParam += char
                    char == ';' -> {
                        params.add(currentParam.toIntOrNull() ?: 0)
                        currentParam = ""
                    }
                    char == 'm' -> { // SGR (Select Graphic Rendition)
                        params.add(currentParam.toIntOrNull() ?: 0)
                        processGraphicRendition(params)
                        return i
                    }
                    char == 'H' || char == 'f' -> { // Cursor position
                        params.add(currentParam.toIntOrNull() ?: 0)
                        if (params.size >= 2) {
                            cursorY = (params[0] - 1).coerceIn(0, screenHeight - 1)
                            cursorX = (params[1] - 1).coerceIn(0, screenWidth - 1)
                        }
                        return i
                    }
                    char == 'J' -> { // Clear display
                        clearScreen()
                        return i
                    }
                    char == 'K' -> { // Clear line
                        clearLine()
                        return i
                    }
                    else -> return i
                }
                i++
            }
            return i
        }
        return startIndex
    }
    
    /**
     * Processar atributos gráficos (cores, bold, etc)
     */
    private fun processGraphicRendition(params: List<Int>) {
        for (param in params) {
            when (param) {
                0 -> { // Reset
                    currentForeground = 0xFFFFFFFF.toInt()
                    currentBackground = 0xFF000000.toInt()
                }
                30 -> currentForeground = 0xFF000000.toInt() // Preto
                31 -> currentForeground = 0xFFFF0000.toInt() // Vermelho
                32 -> currentForeground = 0xFF00FF00.toInt() // Verde
                33 -> currentForeground = 0xFFFFFF00.toInt() // Amarelo
                34 -> currentForeground = 0xFF0000FF.toInt() // Azul
                35 -> currentForeground = 0xFFFF00FF.toInt() // Magenta
                36 -> currentForeground = 0xFF00FFFF.toInt() // Cyan
                37 -> currentForeground = 0xFFFFFFFF.toInt() // Branco
                40 -> currentBackground = 0xFF000000.toInt()
                41 -> currentBackground = 0xFFFF0000.toInt()
                42 -> currentBackground = 0xFF00FF00.toInt()
                43 -> currentBackground = 0xFFFFFF00.toInt()
                44 -> currentBackground = 0xFF0000FF.toInt()
                45 -> currentBackground = 0xFFFF00FF.toInt()
                46 -> currentBackground = 0xFF00FFFF.toInt()
                47 -> currentBackground = 0xFFFFFFFF.toInt()
            }
        }
    }
    
    /**
     * Limpar a tela
     */
    private fun clearScreen() {
        for (y in 0 until screenHeight) {
            for (x in 0 until screenWidth) {
                screenBuffer[y][x] = TerminalChar(' ', currentForeground, currentBackground)
            }
        }
        cursorX = 0
        cursorY = 0
    }
    
    /**
     * Limpar a linha atual
     */
    private fun clearLine() {
        for (x in 0 until screenWidth) {
            screenBuffer[cursorY][x] = TerminalChar(' ', currentForeground, currentBackground)
        }
        cursorX = 0
    }
    
    /**
     * Scroll up (uma linha)
     */
    private fun scrollUp() {
        // Salvar linha no scroll buffer
        scrollBuffer.add(screenBuffer[0].clone())
        if (scrollBuffer.size > maxScrollLines) {
            scrollBuffer.removeAt(0)
        }
        
        // Deslocar linhas para cima
        for (y in 0 until screenHeight - 1) {
            screenBuffer[y] = screenBuffer[y + 1]
        }
        
        // Limpar última linha
        for (x in 0 until screenWidth) {
            screenBuffer[screenHeight - 1][x] = TerminalChar(' ', currentForeground, currentBackground)
        }
    }
    
    /**
     * Obter o buffer da tela atual
     */
    fun getScreenBuffer(): Array<Array<TerminalChar>> = screenBuffer
    
    /**
     * Obter posição do cursor
     */
    fun getCursorPosition(): Pair<Int, Int> = Pair(cursorX, cursorY)
    
    /**
     * Obter o scroll buffer (histórico)
     */
    fun getScrollBuffer(): List<Array<TerminalChar>> = scrollBuffer
    
    /**
     * Limpar tudo (reset)
     */
    fun reset() {
        clearScreen()
        scrollBuffer.clear()
        currentForeground = 0xFFFFFFFF.toInt()
        currentBackground = 0xFF000000.toInt()
    }
}

/**
 * Representa um caractere na tela com atributos
 */
data class TerminalChar(
    val char: Char,
    val foreground: Int, // ARGB color
    val background: Int  // ARGB color
)
