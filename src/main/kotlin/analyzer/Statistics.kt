package main.kotlin.analyzer

import main.kotlin.lexer.Token
import main.kotlin.lexer.TokenType

class Statistics{
    data class TokenFrequency(
        val type: TokenType,
        val absolute: Int,
        val relative: Double,
        val examples: List<String>
    )

    data class IdentifierInfo(
        val name: String,
        val occurrences: List<Occurrence>
    )

    data class Occurrence(
        val file: String,
        val line: Int
    )

    private val tokenCount = mutableMapOf<TokenType,Int>()

    private val tokenExamples = mutableMapOf<TokenType,MutableList<String>>()

    private val identifiers = mutableMapOf<String, MutableList<Occurrence>>()

    private var totalTokens = 0

    fun processToken(token: Token){
        totalTokens++
        tokenCount[token.type] = tokenCount.getOrDefault(token.type,0) + 1

        if(tokenExamples.getOrDefault(token.type, mutableListOf()).size < 3){
            tokenExamples.computeIfAbsent(token.type){
                mutableListOf()
            }.add(token.lexeme)
        }

        if(token.type == TokenType.IDENTIFIER ){
            val occurrences = identifiers.getOrDefault(token.lexeme, mutableListOf())
            occurrences.add(Occurrence(token.file, token.line))
            identifiers[token.lexeme] = occurrences
        }
    }

    fun printStatistics() {

        println("Результаты")


        println("\n1. Число лексем: $totalTokens")

        println("\n2. Частота лексем")

        println(String.format("%-25s | %10s | %10s | %s", "ТИП ЛЕКСЕМЫ", "АБСОЛЮТНО", "ОТНОСИТЕЛЬНО", "ПРИМЕРЫ"))


        tokenCount.entries.sortedByDescending { it.value }.forEach { (type, count) ->
            val relative = (count.toDouble() / totalTokens) * 100
            val examples = tokenExamples[type]?.joinToString(", ") ?: "-"

            println(String.format("%-25s | %10d | %9.2f%% | %s", type.toString(), count, relative, examples))
        }

        if (identifiers.isNotEmpty()) {
            println("\n3. Индефикаторы:")


            identifiers.toSortedMap().forEach { (name, occurrences) ->
                println("\n  $name:")
                occurrences.forEach { occ ->
                    println("    - файл: ${occ.file}, строка: ${occ.line}")
                }
            }
        }


    }

    fun hasErrors(): Boolean{
        return tokenCount.containsKey(TokenType.ERROR)
    }

}