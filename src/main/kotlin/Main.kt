package main.kotlin

import main.kotlin.lexer.Lexer
import main.kotlin.lexer.TokenType
import main.kotlin.analyzer.Statistics
import main.kotlin.error.ErrorHandler
import java.io.File

fun main(args: Array<String>) {
    println("ЛЕКСИЧЕСКИЙ АНАЛИЗАТОР ДЛЯ ЯЗЫКА PYTHON")
    println("=".repeat(80))

    if (args.isEmpty()) {
        println("ОШИБКА: Не указаны файлы для анализа!")
        println("Использование: java -jar analyzer.jar <файл1.py> [файл2.py] ...")
        return
    }

    fun isPythonFile(file: File): Boolean {
        val name = file.name
        val lastDot = name.lastIndexOf('.')
        val extension = if (lastDot == -1) "" else name.substring(lastDot + 1)
        return extension.equals("py", ignoreCase = true)
    }

    val files = args.map { File(it) }.filter {
        if (!it.exists()) {
            println("✗ Файл '${it.name}' не существует!")
            false
        } else if (!isPythonFile(it)) {
            println("✗ Файл '${it.name}' не является .py файлом!")
            false
        } else true
    }

    if (files.isEmpty()) {
        println("ОШИБКА: Нет доступных .py файлов для анализа!")
        return
    }

    println("\nАнализируемые файлы: ${files.joinToString(", ") { it.name }}")

    val statistics = Statistics()
    val errorHandler = ErrorHandler()
    var hasAnyError = false

    files.forEach { file ->
        println("\n--- Обработка файла: ${file.name} ---")

        val lexer = Lexer(file, errorHandler)
        val tokens = lexer.tokenize()

        if (tokens.isEmpty()) {
            println("   Файл содержит критические ошибки, анализ пропущен")
            hasAnyError = true
        } else {
            println("   Файл обработан успешно")
            tokens.forEach { token ->
                if (token.type != TokenType.EOF && token.type != TokenType.COMMENT &&
                    token.type != TokenType.NEWLINE && token.type != TokenType.INDENT &&
                    token.type != TokenType.DEDENT) {
                    statistics.processToken(token)
                    println(token)
                }
            }
        }
    }

    if (!hasAnyError && !errorHandler.hasErrors()) {
        statistics.printStatistics()
        println("\nАНАЛИЗ ЗАВЕРШЕН УСПЕШНО")
        System.exit(0)
    } else {
        errorHandler.printErrors()
        println("\n АНАЛИЗ ЗАВЕРШЕН С ОШИБКАМИ")
        System.exit(1)
    }
}