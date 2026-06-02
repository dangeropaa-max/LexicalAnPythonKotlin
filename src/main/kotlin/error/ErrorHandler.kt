package main.kotlin.error

import main.kotlin.lexer.Token
import main.kotlin.lexer.TokenType

sealed class LexicalError(
    val message: String,
    val line: Int,
    val column: Int,
    val file: String
)

class InvalidCharacter(ch: Char, line: Int, column: Int, file: String) :
    LexicalError("Недопустимый символ: '$ch'", line, column, file)

class UnterminatedString(line: Int, column: Int, file: String) :
    LexicalError("Незакрытая строковая константа", line, column, file)

class InvalidNumber(line: Int, column: Int, file: String, val number: String) :
    LexicalError("Некорректное число: '$number'", line, column, file)

class UnexpectedEOF(line: Int, column: Int, file: String) :
    LexicalError("Неожиданный конец файла", line, column, file)

class InvalidEscapeSequence(line: Int, column: Int, file: String, val sequence: String) :
    LexicalError("Некорректная escape-последовательность: '$sequence'", line, column, file)

class InvalidIndentation(line: Int, column: Int, file: String, val spaces: Int) :
    LexicalError("Некорректный отступ: $spaces пробелов", line, column, file)

class UnknownToken(line: Int, column: Int, file: String, val lexeme: String) :
    LexicalError("Неизвестная лексема: '$lexeme'", line, column, file)

class ErrorHandler {
    private val errors = mutableListOf<LexicalError>()
    private var hasCriticalError = false
    private var currentSource: String = ""

    fun setSource(source: String, fileName: String) {
        currentSource = source
    }

    fun addError(error: LexicalError) {
        errors.add(error)
        if (error is UnterminatedString || error is UnexpectedEOF) {
            hasCriticalError = true
        }
        printErrorWithContext(error)
    }

    fun hasErrors(): Boolean = errors.isNotEmpty()

    fun hasCriticalErrors(): Boolean = hasCriticalError

    fun printErrors() {
        if (errors.isEmpty()) return

        println()
        println("ИТОГО: ${errors.size} ошибок")
        if (hasCriticalError) {
            println("ВНИМАНИЕ: Обнаружены критические ошибки")
        }
        println()
    }

    private fun printErrorWithContext(error: LexicalError) {
        println()
        println("  ОШИБКА: ${error.message}")
        println("    ${error.file}:${error.line}:${error.column}")

        val lines = currentSource.lines()
        if (error.line <= lines.size && error.line > 0) {
            val sourceLine = lines[error.line - 1]
            println("\n    ${error.line} | $sourceLine")

            val arrow = "         " + " ".repeat(maxOf(0, error.column - 1)) + "^"
            println(arrow)
        }

        when (error) {
            is InvalidCharacter ->
                println("\n    Совет: удалите недопустимый символ")
            is UnterminatedString ->
                println("\n    Совет: добавьте закрывающую кавычку")
            is InvalidNumber ->
                println("\n    Совет: проверьте формат числа '${error.number}'")
            is InvalidIndentation ->
                println("\n    Совет: используйте 4 пробела для отступов")
            is UnexpectedEOF ->
                println("\n    Совет: проверьте закрывающие скобки и кавычки")
            is InvalidEscapeSequence ->
                println("\n    Совет: проверьте escape-последовательность '${error.sequence}'")
            is UnknownToken ->
                println("\n    Совет: проверьте синтаксис вокруг '${error.lexeme}'")
        }
        println()
    }

    fun createErrorToken(error: LexicalError): Token {
        return Token(
            type = TokenType.ERROR,
            lexeme = error.message,
            line = error.line,
            column = error.column,
            file = error.file
        )
    }

    fun clear() {
        errors.clear()
        hasCriticalError = false
        currentSource = ""
    }
}