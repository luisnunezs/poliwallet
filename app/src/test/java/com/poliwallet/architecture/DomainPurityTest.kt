package com.poliwallet.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Regla 6 del proyecto: la capa `domain/` no debe depender de Android, AndroidX, Room ni Hilt-Android.
 * Solo se permiten Kotlin stdlib, JVM (`java.time`, `java.math`), `kotlinx.coroutines` y `javax.inject`.
 */
class DomainPurityTest {

    private val forbiddenPrefixes = listOf(
        "import android.",
        "import androidx.",
        "import dagger.",
        "import com.google.android.",
    )

    @Test
    fun `domain no importa dependencias de Android, Room ni Hilt`() {
        val domainDir = locateDomainDirectory()
        assertTrue(
            "No se encontró el directorio domain en ${domainDir.absolutePath}",
            domainDir.exists() && domainDir.isDirectory,
        )

        val kotlinFiles = domainDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue("domain/ debe contener archivos Kotlin", kotlinFiles.isNotEmpty())

        val violations = mutableListOf<String>()
        for (file in kotlinFiles) {
            file.readLines().forEachIndexed { index, rawLine ->
                val line = rawLine.trim()
                if (forbiddenPrefixes.any { line.startsWith(it) }) {
                    violations += "${file.name}:${index + 1}: $line"
                }
            }
        }

        assertTrue(
            "Se encontraron imports prohibidos en domain/:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    private fun locateDomainDirectory(): File {
        val candidates = listOf(
            File("src/main/java/com/poliwallet/domain"),
            File("app/src/main/java/com/poliwallet/domain"),
        )
        return candidates.firstOrNull { it.exists() } ?: candidates.first()
    }
}
