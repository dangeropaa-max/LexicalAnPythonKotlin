package main.kotlin.lexer

import main.kotlin.error.ErrorHandler
import main.kotlin.error.*
import java.io.File

class Lexer(
    private val file: File,
    private val errorHandler: ErrorHandler
) {
    private var source = file.readText().replace("\t", "    ")
    private var position = 0
    private var line = 1
    private var column = 1
    private var currentChar: Char = ' '
    private val tokens = mutableListOf<Token>()
    private val indentStack = mutableListOf(0)
    private var lineStart = true
    private var hasError = false

    init {
        errorHandler.setSource(source, file.name)
        nextChar()
    }

    private fun nextChar() {
        if (position < source.length) {
            currentChar = source[position]
            position++

            if (currentChar == '\n') {
                line++
                column = 1
            } else {
                column++
            }
        } else {
            currentChar = '\u0000'
        }
    }

    private fun peekChar(): Char {
        return if (position < source.length) source[position] else '\u0000'
    }

    private fun addError(error: LexicalError) {
        errorHandler.addError(error)
        hasError = true
    }

    fun tokenize(): List<Token> {
        try {
            var tokenCount = 0

            while (currentChar != '\u0000' && tokenCount < 100000 && !hasError) {
                when {
                    lineStart -> handleIndentation()
                    currentChar.isWhitespace() && currentChar != '\n' -> skipWhitespace()
                    currentChar == '\n' -> handleNewline()
                    currentChar == '#' -> handleComment()
                    currentChar == '\'' || currentChar == '"' -> handleString()
                    currentChar.isDigit() -> handleNumber()
                    currentChar.isLetter() || currentChar == '_' -> handleIdentifier()
                    else -> handleOperator()
                }
                tokenCount++
            }

            if (hasError) {
                tokens.clear()
                return emptyList()
            }

            while (indentStack.size > 1) {
                tokens.add(Token(TokenType.DEDENT, "", line, column, file.name))
                indentStack.removeAt(indentStack.size - 1)
            }

            tokens.add(Token(TokenType.EOF, "", line, column, file.name))

        } catch (e: Exception) {
            addError(UnexpectedEOF(line, column, file.name))
            tokens.clear()
            return emptyList()
        }
        return tokens
    }

    private fun handleIndentation() {
        if (hasError) return

        var indentSize = 0
        val startLine = line
        val startColumn = column
        var spaceCount = 0

        while (currentChar == ' ' && spaceCount < 100 && !hasError) {
            indentSize++
            spaceCount++
            nextChar()
        }

        var tabCount = 0
        while (currentChar == '\t' && tabCount < 100 && !hasError) {
            indentSize += 4
            tabCount++
            nextChar()
        }

        if (currentChar == '\u0000') {
            lineStart = false
            return
        }

        if (currentChar == '\n') {
            lineStart = true
            nextChar()
            return
        }

        if (currentChar == '#') {
            while (currentChar != '\n' && currentChar != '\u0000' && !hasError) {
                nextChar()
            }
            lineStart = true
            return
        }

        try {
            when {
                indentSize > indentStack.last() -> {
                    val diff = indentSize - indentStack.last()
                    if (diff > 0) {
                        tokens.add(Token(
                            TokenType.INDENT,
                            " ".repeat(diff),
                            startLine, startColumn, file.name
                        ))
                    }
                    indentStack.add(indentSize)
                }
                indentSize < indentStack.last() -> {
                    var loopGuard = 0
                    while (indentSize < indentStack.last() && loopGuard < 100 && !hasError) {
                        tokens.add(Token(TokenType.DEDENT, "", startLine, startColumn, file.name))
                        indentStack.removeAt(indentStack.size - 1)
                        loopGuard++
                    }
                }
            }
        } catch (e: Exception) {
            addError(InvalidIndentation(startLine, startColumn, file.name, indentSize))
            return
        }

        lineStart = false
    }

    private fun skipWhitespace() {
        if (hasError) return
        var count = 0
        while (currentChar.isWhitespace() && currentChar != '\n' && currentChar != '\u0000' && count < 100 && !hasError) {
            nextChar()
            count++
        }
    }

    private fun handleNewline() {
        if (hasError) return
        tokens.add(Token(TokenType.NEWLINE, "\\n", line, column, file.name))
        nextChar()
        if (currentChar == '\r') {
            nextChar()
        }
        lineStart = true
    }

    private fun handleComment() {
        if (hasError) return
        val startLine = line
        val startColumn = column
        val comment = StringBuilder()

        while (currentChar != '\n' && currentChar != '\u0000' && !hasError) {
            comment.append(currentChar)
            nextChar()
        }

        if (!hasError) {
            tokens.add(Token(TokenType.COMMENT, comment.toString(), startLine, startColumn, file.name))
        }
    }

    private fun handleString() {
        if (hasError) return
        val quote = currentChar
        val startLine = line
        val startColumn = column
        val stringBuilder = StringBuilder()
        var tripleQuote = false

        nextChar()


        if (currentChar == quote && peekChar() == quote) {
            tripleQuote = true
            nextChar()
            nextChar()
            stringBuilder.append(quote).append(quote).append(quote)
        } else {
            stringBuilder.append(quote)
        }

        var loopGuard = 0
        while (loopGuard < 100000 && !hasError) {
            loopGuard++
            when {
                currentChar == '\u0000' -> {
                    if (!tripleQuote) {
                        addError(UnterminatedString(startLine, startColumn, file.name))
                    }
                    return
                }

                !tripleQuote && currentChar == '\n' -> {
                    addError(UnterminatedString(startLine, startColumn, file.name))
                    return
                }

                tripleQuote && currentChar == '\n' -> {
                    stringBuilder.append(currentChar)
                    nextChar()
                }

                tripleQuote && currentChar == quote && peekChar() == quote &&
                        source.getOrNull(position + 1) == quote -> {
                    stringBuilder.append(quote).append(quote).append(quote)
                    nextChar()
                    nextChar()
                    nextChar()
                    break
                }

                !tripleQuote && currentChar == quote -> {
                    stringBuilder.append(quote)
                    nextChar()
                    break
                }

                currentChar == '\\' -> {
                    stringBuilder.append(currentChar)
                    nextChar()
                    if (currentChar == '\u0000') {
                        if (!tripleQuote) {
                            addError(UnterminatedString(startLine, startColumn, file.name))
                        }
                        return
                    }

                    val escapeLine = line
                    val escapeColumn = column
                    val validEscapes = setOf('\\', '\'', '"', 'n', 'r', 't', 'b', 'f', 'x', 'u', 'U')
                    if (currentChar !in validEscapes) {
                        addError(InvalidEscapeSequence(escapeLine, escapeColumn, file.name, "\\$currentChar"))
                        return
                    }
                    stringBuilder.append(currentChar)
                    nextChar()
                }
                else -> {
                    stringBuilder.append(currentChar)
                    nextChar()
                }
            }
        }
        if (!hasError) {
            tokens.add(Token(TokenType.STRING, stringBuilder.toString(), startLine, startColumn, file.name))
        }
    }
    private fun handleNumber() {
        if (hasError) return
        val startLine = line
        val startColumn = column
        val numberStr = StringBuilder()
        var isFloat = false

        try {
            // ===== 1. ЧИСЛО С ТОЧКИ В НАЧАЛЕ (.5, .001j) =====
            if (currentChar == '.' && peekChar().isDigit()) {
                numberStr.append(currentChar)
                nextChar()
                while (currentChar.isDigit()) {
                    numberStr.append(currentChar)
                    nextChar()
                }
                isFloat = true

                if (currentChar.lowercaseChar() == 'j') {
                    numberStr.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.IMAGINARY, numberStr.toString(), startLine, startColumn, file.name))
                    return
                }
                tokens.add(Token(TokenType.NUMBER, numberStr.toString(), startLine, startColumn, file.name))
                return
            }

            // ===== 2. HEX, OCT, BIN С ПРЕФИКСОМ 0x, 0o, 0b =====
            if (currentChar == '0' && peekChar().lowercaseChar() in setOf('x', 'o', 'b')) {
                val savePos = position
                val saveLine = line
                val saveCol = column

                numberStr.append(currentChar)
                nextChar()
                numberStr.append(currentChar)
                nextChar()

                val prefix = numberStr[1].lowercaseChar()
                val validChars = when (prefix) {
                    'x' -> setOf('0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f','A','B','C','D','E','F')
                    'o' -> setOf('0','1','2','3','4','5','6','7')
                    'b' -> setOf('0','1')
                    else -> emptySet()
                }

                var hasDigits = false
                while (currentChar in validChars) {
                    numberStr.append(currentChar)
                    nextChar()
                    hasDigits = true
                }

                // Есть хотя бы одна цифра после префикса - валидное число
                if (hasDigits) {
                    tokens.add(Token(TokenType.NUMBER, numberStr.toString(), startLine, startColumn, file.name))
                    return
                }

                // НЕТ ЦИФР - ОТКАТ! 0x без цифр -> число 0 и идентификатор x
                position = savePos
                line = saveLine
                column = saveCol
                currentChar = '0'
                tokens.add(Token(TokenType.NUMBER, "0", startLine, startColumn, file.name))
                return
            }

            // ===== 3. ОБЫЧНОЕ ДЕСЯТИЧНОЕ ЧИСЛО =====
            // Целая часть
            while (currentChar.isDigit()) {
                numberStr.append(currentChar)
                nextChar()
            }

            // Дробная часть (точка)
            if (currentChar == '.') {
                isFloat = true
                numberStr.append(currentChar)
                nextChar()
                // Цифры после точки (могут отсутствовать - 10. допустимо)
                while (currentChar.isDigit()) {
                    numberStr.append(currentChar)
                    nextChar()
                }
            }

            // Экспонента (e или E)
            // Экспонента (e или E)
            if (currentChar.lowercaseChar() == 'e') {
                val ePos = position
                val eLine = line
                val eCol = column
                val beforeE = numberStr.toString()  // сохраняем число до e

                numberStr.append(currentChar)
                nextChar()

                if (currentChar == '+' || currentChar == '-') {
                    numberStr.append(currentChar)
                    nextChar()
                }

                var hasExpDigits = false
                while (currentChar.isDigit()) {
                    numberStr.append(currentChar)
                    nextChar()
                    hasExpDigits = true
                }

                // Если после e нет цифр - ЭТО НЕ ЭКСПОНЕНТА!
                if (!hasExpDigits) {
                    // Откатываемся
                    position = ePos
                    line = eLine
                    column = eCol
                    currentChar = 'e'
                    numberStr.clear()
                    numberStr.append(beforeE)  // восстанавливаем число

                    // ДОБАВЛЯЕМ ТОКЕН ЧИСЛА!
                    if (numberStr.isNotEmpty()) {
                        tokens.add(Token(TokenType.NUMBER, numberStr.toString(), startLine, startColumn, file.name))
                    }
                    return
                } else {
                    isFloat = true
                }
            }

            // ===== 4. МНИМАЯ ЧАСТЬ (j) =====
            if (currentChar.lowercaseChar() == 'j') {
                numberStr.append(currentChar)
                nextChar()
                tokens.add(Token(TokenType.IMAGINARY, numberStr.toString(), startLine, startColumn, file.name))
                return
            }

            // ===== 5. ДОБАВЛЯЕМ ТОКЕН =====
            if (numberStr.isNotEmpty()) {
                tokens.add(Token(
                    if (isFloat) TokenType.NUMBER else TokenType.NUMBER,
                    numberStr.toString(), startLine, startColumn, file.name
                ))
            }

        } catch (e: Exception) {
            addError(InvalidNumber(startLine, startColumn, file.name, numberStr.toString()))
        }
    }

    private fun handleIdentifier() {
        if (hasError) return

        val startLine = line
        val startColumn = column
        val identifier = StringBuilder()

        var loopGuard = 0
        while ((currentChar.isLetterOrDigit() || currentChar == '_') && loopGuard < 100 && !hasError) {
            identifier.append(currentChar)
            nextChar()
            loopGuard++
        }

        val lexeme = identifier.toString()


        if (lexeme.isNotEmpty() && lexeme[0].isDigit()) {
            addError(InvalidCharacter(lexeme[0], startLine, startColumn, file.name))
            return
        }

        val tokenType = getKeywordType(lexeme) ?: TokenType.IDENTIFIER
        tokens.add(Token(tokenType, lexeme, startLine, startColumn, file.name))
    }

    private fun getKeywordType(lexeme: String): TokenType? {
        return when (lexeme) {
            "False" -> TokenType.FALSE
            "None" -> TokenType.NONE
            "True" -> TokenType.TRUE
            "and" -> TokenType.AND
            "as" -> TokenType.AS
            "assert" -> TokenType.ASSERT
            "async" -> TokenType.ASYNC
            "await" -> TokenType.AWAIT
            "break" -> TokenType.BREAK
            "class" -> TokenType.CLASS
            "continue" -> TokenType.CONTINUE
            "def" -> TokenType.DEF
            "del" -> TokenType.DEL
            "elif" -> TokenType.ELIF
            "else" -> TokenType.ELSE
            "except" -> TokenType.EXCEPT
            "finally" -> TokenType.FINALLY
            "for" -> TokenType.FOR
            "from" -> TokenType.FROM
            "global" -> TokenType.GLOBAL
            "if" -> TokenType.IF
            "import" -> TokenType.IMPORT
            "in" -> TokenType.IN
            "is" -> TokenType.IS
            "lambda" -> TokenType.LAMBDA
            "nonlocal" -> TokenType.NONLOCAL
            "not" -> TokenType.NOT
            "or" -> TokenType.OR
            "pass" -> TokenType.PASS
            "raise" -> TokenType.RAISE
            "return" -> TokenType.RETURN
            "try" -> TokenType.TRY
            "while" -> TokenType.WHILE
            "with" -> TokenType.WITH
            "yield" -> TokenType.YIELD
            else -> null
        }
    }

    private fun handleOperator() {
        if (hasError) return
        val startLine = line
        val startColumn = column
        val op = StringBuilder()

        try {
            when (currentChar) {
                '+' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.PLUS_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.PLUS, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '-' -> {
                    op.append(currentChar)
                    nextChar()
                    when {
                        currentChar == '=' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.MINUS_ASSIGN, op.toString(), startLine, startColumn, file.name))
                        }
                        currentChar == '>' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.ARROW, op.toString(), startLine, startColumn, file.name))
                        }
                        else -> {
                            tokens.add(Token(TokenType.MINUS, op.toString(), startLine, startColumn, file.name))
                        }
                    }
                }
                '*' -> {
                    op.append(currentChar)
                    nextChar()
                    when {
                        currentChar == '*' -> {
                            op.append(currentChar)
                            nextChar()
                            if (currentChar == '=') {
                                op.append(currentChar)
                                nextChar()
                                tokens.add(Token(TokenType.POWER_ASSIGN, op.toString(), startLine, startColumn, file.name))
                            } else {
                                tokens.add(Token(TokenType.POWER, op.toString(), startLine, startColumn, file.name))
                            }
                        }
                        currentChar == '=' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.MULTIPLY_ASSIGN, op.toString(), startLine, startColumn, file.name))
                        }
                        else -> {
                            tokens.add(Token(TokenType.MULTIPLY, op.toString(), startLine, startColumn, file.name))
                        }
                    }
                }
                '/' -> {
                    op.append(currentChar)
                    nextChar()
                    when {
                        currentChar == '/' -> {
                            op.append(currentChar)
                            nextChar()
                            if (currentChar == '=') {
                                op.append(currentChar)
                                nextChar()
                                tokens.add(Token(TokenType.FLOOR_DIVIDE_ASSIGN, op.toString(), startLine, startColumn, file.name))
                            } else {
                                tokens.add(Token(TokenType.FLOOR_DIVIDE, op.toString(), startLine, startColumn, file.name))
                            }
                        }
                        currentChar == '=' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.DIVIDE_ASSIGN, op.toString(), startLine, startColumn, file.name))
                        }
                        else -> {
                            tokens.add(Token(TokenType.DIVIDE, op.toString(), startLine, startColumn, file.name))
                        }
                    }
                }
                '%' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.MODULUS_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.MODULUS, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '=' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.EQUAL, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.ASSIGN, op.toString(), startLine, startColumn, file.name))
                    }
                }
                ':' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.WALRUS_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.COLON, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '!' -> {
                    nextChar()
                    if (currentChar == '=') {
                        op.append("!=")
                        nextChar()
                        tokens.add(Token(TokenType.NOT_EQUAL, op.toString(), startLine, startColumn, file.name))
                    } else {
                        addError(InvalidCharacter('!', startLine, startColumn, file.name))
                        return
                    }
                }
                '<' -> {
                    op.append(currentChar)
                    nextChar()
                    when {
                        currentChar == '=' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.LESS_EQUAL, op.toString(), startLine, startColumn, file.name))
                        }
                        currentChar == '<' -> {
                            op.append(currentChar)
                            nextChar()
                            if (currentChar == '=') {
                                op.append(currentChar)
                                nextChar()
                                tokens.add(Token(TokenType.LEFT_SHIFT_ASSIGN, op.toString(), startLine, startColumn, file.name))
                            } else {
                                tokens.add(Token(TokenType.LEFT_SHIFT, op.toString(), startLine, startColumn, file.name))
                            }
                        }
                        else -> {
                            tokens.add(Token(TokenType.LESS, op.toString(), startLine, startColumn, file.name))
                        }
                    }
                }
                '>' -> {
                    op.append(currentChar)
                    nextChar()
                    when {
                        currentChar == '=' -> {
                            op.append(currentChar)
                            nextChar()
                            tokens.add(Token(TokenType.GREATER_EQUAL, op.toString(), startLine, startColumn, file.name))
                        }
                        currentChar == '>' -> {
                            op.append(currentChar)
                            nextChar()
                            if (currentChar == '=') {
                                op.append(currentChar)
                                nextChar()
                                tokens.add(Token(TokenType.RIGHT_SHIFT_ASSIGN, op.toString(), startLine, startColumn, file.name))
                            } else {
                                tokens.add(Token(TokenType.RIGHT_SHIFT, op.toString(), startLine, startColumn, file.name))
                            }
                        }
                        else -> {
                            tokens.add(Token(TokenType.GREATER, op.toString(), startLine, startColumn, file.name))
                        }
                    }
                }
                '&' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.BIT_AND_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.BIT_AND, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '|' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.BIT_OR_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.BIT_OR, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '^' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.BIT_XOR_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.BIT_XOR, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '~' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.BIT_NOT, op.toString(), startLine, startColumn, file.name))
                }
                '@' -> {
                    op.append(currentChar)
                    nextChar()
                    if (currentChar == '=') {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.MATRIX_MULTIPLY_ASSIGN, op.toString(), startLine, startColumn, file.name))
                    } else {
                        tokens.add(Token(TokenType.AT, op.toString(), startLine, startColumn, file.name))
                    }
                }
                '(' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.LPAREN, op.toString(), startLine, startColumn, file.name))
                }
                ')' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.RPAREN, op.toString(), startLine, startColumn, file.name))
                }
                '[' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.LBRACKET, op.toString(), startLine, startColumn, file.name))
                }
                ']' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.RBRACKET, op.toString(), startLine, startColumn, file.name))
                }
                '{' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.LBRACE, op.toString(), startLine, startColumn, file.name))
                }
                '}' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.RBRACE, op.toString(), startLine, startColumn, file.name))
                }
                ',' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.COMMA, op.toString(), startLine, startColumn, file.name))
                }
                '.' -> {
                    if (peekChar() == '.' && source.getOrNull(position + 1) == '.') {
                        op.append("...")
                        nextChar()
                        nextChar()
                        nextChar()
                        tokens.add(Token(TokenType.ELLIPSIS, op.toString(), startLine, startColumn, file.name))
                    } else {
                        op.append(currentChar)
                        nextChar()
                        tokens.add(Token(TokenType.DOT, op.toString(), startLine, startColumn, file.name))
                    }
                }
                ';' -> {
                    op.append(currentChar)
                    nextChar()
                    tokens.add(Token(TokenType.SEMICOLON, op.toString(), startLine, startColumn, file.name))
                }
                else -> {
                    if (!currentChar.isWhitespace() && currentChar != '\u0000') {
                        addError(InvalidCharacter(currentChar, startLine, startColumn, file.name))
                        return
                    }
                    nextChar()
                }
            }
        } catch (e: Exception) {
            addError(UnknownToken(startLine, startColumn, file.name, op.toString()))
        }
    }
}