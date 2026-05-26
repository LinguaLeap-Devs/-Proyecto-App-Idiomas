package com.lingualeap.data.repository

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.lingualeap.R
import com.lingualeap.data.model.AppData
import com.lingualeap.data.model.LessonLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await

class DatabaseSyncManager(private val context: Context) {

    // Versión 92: Ruta completa de 8 lecciones con 10 preguntas cada una
    private val VERSION_ACTUAL_DATOS = 92

    fun verificarYSincronizar(coroutineScope: CoroutineScope) {
        val prefs = context.getSharedPreferences("lingualeap_prefs", Context.MODE_PRIVATE)
        val versionSincronizada = prefs.getInt("version_db_firestore", 0)

        if (versionSincronizada < VERSION_ACTUAL_DATOS) {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    mostrarToast(context.getString(R.string.sync_start))
                    sincronizarTodoFirestore()
                    prefs.edit().putInt("version_db_firestore", VERSION_ACTUAL_DATOS).apply()
                    mostrarToast(context.getString(R.string.sync_success))
                } catch (e: Exception) {
                    Log.e("DatabaseSyncManager", "Error en sincronización", e)
                    mostrarToast(context.getString(R.string.sync_error))
                }
            }
        }
    }

    private suspend fun mostrarToast(mensaje: String) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun sincronizarTodoFirestore() {
        val db = FirebaseFirestore.getInstance()

        // 1. Configuración, Desafíos e Insignias
        db.collection("config").document("word_of_the_day").set(AppData.wordOfTheDay).await()
        for (desafio in AppData.listaDesafios) {
            db.collection("challenges").document(desafio.id).set(desafio).await()
        }
        for (insignia in AppData.listBadges) {
            db.collection("badges").document(insignia.id).set(insignia).await()
        }

        // 2. Glosarios
        val glosarios = mapOf(
            "viajes" to AppData.glossaryViajes,
            "comida" to AppData.glossaryComida,
            "cultura" to AppData.glossaryCultura,
            "negocios" to AppData.glossaryNegocios,
            "hogar" to AppData.glossaryHogar,
            "transporte" to AppData.glossaryTransporte,
            "ropa" to AppData.glossaryRopa,
            "frases" to AppData.glossaryFrases
        ).filter { it.value.isNotEmpty() }

        for ((catId, lista) in glosarios) {
            val catRef = db.collection("glossary").document(catId)
            catRef.set(mapOf("id" to catId, "title" to catId.replaceFirstChar { it.uppercase() })).await()
            for (wordItem in lista) {
                catRef.collection("words").document(wordItem.word).set(wordItem).await()
            }
        }

        // 3. Idiomas y Lecciones
        for (idioma in AppData.availableLanguages) {
            db.collection("languages").document(idioma.code).set(idioma).await()

            val todasLasLecciones = AppData.getLessonsForLanguage(idioma.code)
            val nivelesConContenido = todasLasLecciones.map { it.level }.distinct()

            for (nivelEnum in nivelesConContenido) {
                val levelDocRef = db.collection("languages").document(idioma.code)
                    .collection("levels").document(nivelEnum.name)

                levelDocRef.set(mapOf("id" to nivelEnum.name, "name" to nivelEnum.displayName)).await()

                val leccionesDelNivel = todasLasLecciones.filter { it.level == nivelEnum }
                val leccionesPorSubtema = leccionesDelNivel.groupBy { it.subtopicId.ifBlank { "general" } }

                for ((subtopicId, lecciones) in leccionesPorSubtema) {
                    val subtopicRef = levelDocRef.collection("subtopics").document(subtopicId)
                    val subtopicTitle = if (subtopicId == "general") "Etapa Inicial" else subtopicId.replace("_", " ").replaceFirstChar { it.uppercase() }
                    
                    subtopicRef.set(mapOf("id" to subtopicId, "title" to subtopicTitle)).await()
                    
                    for (leccion in lecciones) {
                        val mapLeccion = mutableMapOf<String, Any>(
                            "id" to leccion.id,
                            "title" to leccion.title,
                            "description" to leccion.description,
                            "emoji" to leccion.emoji,
                            "imageUrl" to leccion.imageUrl,
                            "level" to leccion.level.name,
                            "subtopicId" to leccion.subtopicId,
                            "durationMin" to leccion.durationMin,
                            "xpReward" to leccion.xpReward,
                            "isLocked" to leccion.isLocked,
                            "isCompleted" to leccion.isCompleted,
                            "questions" to leccion.questions,
                            "languageCode" to idioma.code,
                            "dataVersion" to VERSION_ACTUAL_DATOS.toLong()
                        )
                        subtopicRef.collection("lessons").document(leccion.id.toString()).set(mapLeccion).await()
                    }
                }
            }
        }
    }
}
