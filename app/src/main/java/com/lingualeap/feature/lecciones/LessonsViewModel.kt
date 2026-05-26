package com.lingualeap.feature.lecciones

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.lingualeap.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LessonsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FirebaseFirestore.getInstance()

    private val _lecciones = MutableStateFlow<List<Lesson>>(emptyList())
    val lecciones: StateFlow<List<Lesson>> = _lecciones

    private val _idiomas = MutableStateFlow<List<Language>>(AppData.availableLanguages)
    val idiomas: StateFlow<List<Language>> = _idiomas

    private val _palabrasGlosario = MutableStateFlow<List<AppData.CategoryWord>>(emptyList())
    val palabrasGlosario: StateFlow<List<AppData.CategoryWord>> = _palabrasGlosario

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    fun cargarPalabrasGlosario(categoriaId: String, favoritosIds: List<String> = emptyList()) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                if (categoriaId == "favorites") {
                    _palabrasGlosario.value = favoritosIds.mapNotNull { AppData.findWordData(it) }
                } else {
                    val snapshot = db.collection("glossary")
                        .document(categoriaId)
                        .collection("words")
                        .get()
                        .await()
                    
                    val lista = snapshot.toObjects(AppData.CategoryWord::class.java)
                    if (lista.isNotEmpty()) {
                        _palabrasGlosario.value = lista
                    } else {
                        _palabrasGlosario.value = when(categoriaId) {
                            "viajes" -> AppData.glossaryViajes
                            "comida" -> AppData.glossaryComida
                            "cultura" -> AppData.glossaryCultura
                            "negocios" -> AppData.glossaryNegocios
                            "hogar" -> AppData.glossaryHogar
                            "transporte" -> AppData.glossaryTransporte
                            "ropa" -> AppData.glossaryRopa
                            "frases" -> AppData.glossaryFrases
                            else -> emptyList()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("LessonsViewModel", "Error al cargar glosario $categoriaId", e)
            } finally {
                _cargando.value = false
            }
        }
    }

    /**
     * OPTIMIZADO: Carga lecciones usando la versión 92 (Ruta completa de 8 lecciones).
     */
    fun cargarLeccionesDesdeFirebase(langCode: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                // Sincronizado con v92 que tiene todas las lecciones del 1 al 8
                val snapshot = db.collectionGroup("lessons")
                    .whereEqualTo("languageCode", langCode)
                    .whereEqualTo("dataVersion", 92L)
                    .get()
                    .await()
                
                val leccionesSnapshot = snapshot.toObjects(Lesson::class.java)
                
                if (leccionesSnapshot.isEmpty()) {
                    Log.d("LessonsViewModel", "v92 no encontrada en Firebase, usando AppData local")
                    _lecciones.value = AppData.getLessonsForLanguage(langCode)
                } else {
                    _lecciones.value = leccionesSnapshot.sortedBy { it.id }
                }
            } catch (e: Exception) {
                Log.e("LessonsViewModel", "Error cargando lecciones v92", e)
                _lecciones.value = AppData.getLessonsForLanguage(langCode)
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cargarIdiomas() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val snapshot = db.collection("languages").get().await()
                val lista = snapshot.toObjects(Language::class.java)
                if (lista.isNotEmpty()) {
                    _idiomas.value = lista
                } else {
                    _idiomas.value = AppData.availableLanguages
                }
            } catch (e: Exception) {
                Log.e("LessonsViewModel", "Error al cargar idiomas", e)
                _idiomas.value = AppData.availableLanguages
            } finally {
                _cargando.value = false
            }
        }
    }
}
