package main.kotlin.lexer

data class Token(
    val type: TokenType,
    val lexeme: String,
    val line: Int,
    val column: Int,
    val file: String,
){
    override fun toString(): String {
        return "Token(type=$type, lexeme=$lexeme, position=$file:$line:$column)"
    }
}