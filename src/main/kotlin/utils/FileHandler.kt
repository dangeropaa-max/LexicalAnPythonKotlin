package main.kotlin.utils

import java.io.File

class FileHandler {
    companion object {
        fun readFile(file: File): String {
            return file.readText()
        }

        fun fileExists(path: String): Boolean {
            return File(path).exists()
        }

        fun getFileName(file: File): String {
            return file.name
        }
    }
}