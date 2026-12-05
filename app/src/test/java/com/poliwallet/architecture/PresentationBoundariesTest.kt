package com.poliwallet.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Regla 5 (D-02): la capa `presentation/` nunca accede directo a Room, DataStore ni repositorios
 * de `data/`; solo consume casos de uso y modelos de `domain/`.
 */
class PresentationBoundariesTest {

    private val forbiddenPrefixes = listOf(
        "import com.poliwallet.data.",
        "import com.poliwallet.domain.repository.",
        "import androidx.room.",
        "import androidx.datastore.",
    )

    @Test
    fun `presentation no importa Room, DataStore ni repositorios directamente`() {
        val presentationDir = listOf(
            File("src/main/java/com/poliwallet/presentation"),
            File("app/src/main/java/com/poliwallet/presentation"),
        ).firstOrNull { it.exists() } ?: File("src/main/java/com/poliwallet/presentation")

        assertTrue("No se encontró presentation/", presentationDir.exists())
        val kotlinFiles = presentationDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue("presentation/ debe contener archivos Kotlin", kotlinFiles.isNotEmpty())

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
            "Se encontraron imports prohibidos en presentation/:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }
}
