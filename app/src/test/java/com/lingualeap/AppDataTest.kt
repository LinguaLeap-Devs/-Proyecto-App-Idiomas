package com.lingualeap

import com.lingualeap.data.model.AppData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Test de salud para asegurar la integridad de los datos de la aplicación.
 * Previene errores de lecciones vacías o IDs duplicados.
 */
class AppDataTest {

    @Test
    fun `verificar consistencia de lecciones en ingles`() {
        val leccionesEn = AppData.getLessonsForLanguage("en")
        
        // 1. Verificar que existan las lecciones esperadas (mínimo 2 que configuramos hoy)
        assertTrue("Debe haber al menos 2 lecciones configuradas", leccionesEn.size >= 2)

        // 2. Verificar que la lección 'Un Café' tenga el ID 5
        val leccionCafe = leccionesEn.find { it.title.contains("Café", ignoreCase = true) }
        assertTrue("No se encontró la lección de Café", leccionCafe != null)
        assertEquals("La lección de Café debe tener el ID 5", 5, leccionCafe?.id)

        // 3. Verificar que todas las lecciones tengan 10 preguntas
        leccionesEn.forEach { leccion ->
            assertEquals("La lección '${leccion.title}' (ID ${leccion.id}) debe tener exactamente 10 preguntas", 
                10, leccion.questions.size)
        }
    }

    @Test
    fun `verificar que no haya IDs de preguntas duplicados`() {
        val leccionesEn = AppData.getLessonsForLanguage("en")
        val ids = leccionesEn.flatMap { lecc -> lecc.questions.map { it.id } }
        
        val uniqueIds = ids.distinct()
        assertEquals("Existen IDs de preguntas duplicados en AppData", ids.size, uniqueIds.size)
    }

    @Test
    fun `verificar glosarios no vacios`() {
        assertTrue("El glosario de viajes no debería estar vacío", AppData.glossaryViajes.isNotEmpty())
        assertTrue("El glosario de comida no debería estar vacío", AppData.glossaryComida.isNotEmpty())
        assertTrue("El glosario de frases no debería estar vacío", AppData.glossaryFrases.isNotEmpty())
    }
}
