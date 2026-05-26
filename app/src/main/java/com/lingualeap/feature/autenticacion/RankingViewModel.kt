package com.lingualeap.feature.autenticacion

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.lingualeap.data.model.RankingFilter
import com.lingualeap.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RankingViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _rankingUsuarios = MutableStateFlow<List<User>>(emptyList())
    val rankingUsuarios: StateFlow<List<User>> = _rankingUsuarios.asStateFlow()

    private val _rankingAmigos = MutableStateFlow<List<User>>(emptyList())
    val rankingAmigos: StateFlow<List<User>> = _rankingAmigos.asStateFlow()

    private val _cargandoRanking = MutableStateFlow(false)
    val cargandoRanking: StateFlow<Boolean> = _cargandoRanking.asStateFlow()

    private val _errorRanking = MutableStateFlow<String?>(null)
    val errorRanking: StateFlow<String?> = _errorRanking.asStateFlow()

    private val _resultadosBusqueda = MutableStateFlow<List<User>>(emptyList())
    val resultadosBusqueda: StateFlow<List<User>> = _resultadosBusqueda.asStateFlow()

    private val _cargandoBusqueda = MutableStateFlow(false)
    val cargandoBusqueda: StateFlow<Boolean> = _cargandoBusqueda.asStateFlow()

    init {
        cargarRanking()
    }

    fun cargarRanking(filter: RankingFilter = RankingFilter.ALL_TIME) {
        viewModelScope.launch {
            _cargandoRanking.value = true
            _errorRanking.value = null
            try {
                val field = when (filter) {
                    RankingFilter.WEEK -> "weeklyXp"
                    RankingFilter.MONTH -> "monthlyXp"
                    RankingFilter.ALL_TIME -> "totalXp"
                }
                val snap = db.collection("users")
                    .orderBy(field, Query.Direction.DESCENDING)
                    .limit(20).get().await()
                _rankingUsuarios.value = snap.toObjects(User::class.java)
            } catch (e: Exception) {
                Log.e("RankingViewModel", "Error ranking", e)
                _errorRanking.value = "Error al cargar el ranking"
            } finally {
                _cargandoRanking.value = false
            }
        }
    }

    fun cargarRankingAmigos() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val userDoc = db.collection("users").document(uid).get().await()
                val u = userDoc.toObject(User::class.java) ?: return@launch
                if (u.friendsIds.isEmpty()) {
                    _rankingAmigos.value = listOf(u)
                    return@launch
                }
                val ids = u.friendsIds + u.id
                val resultados = mutableListOf<User>()
                ids.chunked(10).forEach { batch ->
                    val snap = db.collection("users")
                        .whereIn("id", batch)
                        .get().await()
                    resultados.addAll(snap.toObjects(User::class.java))
                }
                _rankingAmigos.value = resultados
            } catch (e: Exception) {
                Log.e("RankingViewModel", "Error amigos", e)
            }
        }
    }

    fun buscarUsuarios(query: String) {
        if (query.isBlank()) { _resultadosBusqueda.value = emptyList(); return }
        val currentUid = auth.currentUser?.uid ?: return
        _cargandoBusqueda.value = true
        viewModelScope.launch {
            try {
                val snap = db.collection("users").limit(50).get().await()
                val allUsers = snap.toObjects(User::class.java)
                _resultadosBusqueda.value = allUsers
                    .filter { it.id != currentUid }
                    .filter { it.name.contains(query, ignoreCase = true) }
            } catch (e: Exception) { Log.e("RankingViewModel", "Error búsqueda", e) }
            finally { _cargandoBusqueda.value = false }
        }
    }

    fun limpiarBusqueda() { _resultadosBusqueda.value = emptyList() }

    fun agregarAmigo(amigoId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(uid).update("friendsIds", FieldValue.arrayUnion(amigoId)).await()
                cargarRankingAmigos()
            } catch (e: Exception) { Log.e("RankingViewModel", "Error amigo", e) }
        }
    }

    fun limpiarDatos() {
        _rankingUsuarios.value = emptyList()
        _rankingAmigos.value = emptyList()
        _errorRanking.value = null
        _resultadosBusqueda.value = emptyList()
    }
}
