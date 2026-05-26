package com.lingualeap.feature.autenticacion

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.lingualeap.data.ThemeManager
import com.lingualeap.data.model.AppData
import com.lingualeap.data.model.AuthState
import com.lingualeap.data.model.Language
import com.lingualeap.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.concurrent.TimeUnit

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val themeManager = ThemeManager(application)

    private val _estadoAuth = MutableStateFlow<AuthState>(AuthState.Idle)
    val estadoAuth: StateFlow<AuthState> = _estadoAuth.asStateFlow()

    private val _usuarioActual = MutableStateFlow<User?>(null)
    val usuarioActual: StateFlow<User?> = _usuarioActual.asStateFlow()

    private val _onboardingFinalizado = MutableStateFlow(false)
    val onboardingFinalizado: StateFlow<Boolean> = _onboardingFinalizado.asStateFlow()

    private val _cargandoOnboarding = MutableStateFlow(false)
    val cargandoOnboarding: StateFlow<Boolean> = _cargandoOnboarding.asStateFlow()

    private val _rankingUsuarios = MutableStateFlow<List<User>>(emptyList())
    val rankingUsuarios: StateFlow<List<User>> = _rankingUsuarios.asStateFlow()

    private val _rankingAmigos = MutableStateFlow<List<User>>(emptyList())
    val rankingAmigos: StateFlow<List<User>> = _rankingAmigos.asStateFlow()

    private val _resultadosBusqueda = MutableStateFlow<List<User>>(emptyList())
    val resultadosBusqueda: StateFlow<List<User>> = _resultadosBusqueda.asStateFlow()

    init {
        auth.currentUser?.let { cargarPerfilUsuario(it.uid) }
    }

    fun registrar(nombre: String, correo: String, contrasena: String) {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(correo, contrasena).await()
                val uid = result.user?.uid ?: ""
                
                val nuevoUsuario = User(
                    id = uid,
                    name = nombre.trim(),
                    email = correo.trim(),
                    avatarInitials = nombre.trim().take(2).uppercase(),
                    memberSince = System.currentTimeMillis(),
                    dailyGoalXp = 50
                )

                db.collection("users").document(uid).set(nuevoUsuario).await()
                _usuarioActual.value = nuevoUsuario
                _estadoAuth.value = AuthState.Success(nuevoUsuario)

            } catch (e: Exception) {
                val mensajeError = when (e) {
                    is FirebaseAuthUserCollisionException -> "Este correo electrónico ya está registrado."
                    else -> "No se pudo crear la cuenta: ${e.localizedMessage}"
                }
                _estadoAuth.value = AuthState.Error(mensajeError)
            }
        }
    }

    fun marcarLeccionCompletada(lessonId: Int, xp: Int) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                val userRef = db.collection("users").document(usuario.id)
                val yaCompletada = usuario.completedLessons.contains(lessonId)

                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val currentTotalXp = snapshot.getLong("totalXp") ?: 0L
                    val currentTodayXp = snapshot.getLong("todayXp") ?: 0L
                    val currentWeeklyXp = snapshot.getLong("weeklyXp") ?: 0L

                    if (!yaCompletada) {
                        transaction.update(userRef, "completedLessons", FieldValue.arrayUnion(lessonId))
                        transaction.update(userRef, "totalXp", currentTotalXp + xp)
                        transaction.update(userRef, "todayXp", currentTodayXp + xp)
                        transaction.update(userRef, "weeklyXp", currentWeeklyXp + xp)
                    }
                }.await()

                actualizarRachaTrasActividad(usuario)
                cargarPerfilUsuario(usuario.id) // Recarga para actualizar UI
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error al guardar progreso", e)
            }
        }
    }

    private suspend fun actualizarRachaTrasActividad(usuario: User) {
        val momentoActual = System.currentTimeMillis()
        val ultimaVez = usuario.fechaUltimaLeccion
        
        val hoy = Calendar.getInstance()
        val fechaUltima = Calendar.getInstance().apply { timeInMillis = ultimaVez }
        
        val esMismoDia = hoy.get(Calendar.YEAR) == fechaUltima.get(Calendar.YEAR) && 
                        hoy.get(Calendar.DAY_OF_YEAR) == fechaUltima.get(Calendar.DAY_OF_YEAR)

        if (ultimaVez == 0L || !esMismoDia) {
            val diferenciaDias = if (ultimaVez == 0L) 0L else TimeUnit.MILLISECONDS.toDays(momentoActual - ultimaVez)
            val nuevosDias = if (diferenciaDias <= 1) usuario.streakDays + 1 else 1
            
            val updates = mapOf(
                "streakDays" to nuevosDias,
                "fechaUltimaLeccion" to momentoActual,
                "activityHistory" to FieldValue.arrayUnion(momentoActual)
            )
            db.collection("users").document(usuario.id).update(updates).await()
        }
    }

    private fun cargarPerfilUsuario(uid: String) {
        viewModelScope.launch {
            try {
                val doc = db.collection("users").document(uid).get().await()
                val user = doc.toObject(User::class.java)
                user?.let {
                    _usuarioActual.value = it
                    _estadoAuth.value = AuthState.Success(it)
                    themeManager.saveDarkMode(it.darkModeEnabled)
                    cargarRanking()
                    cargarRankingAmigos()
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error cargando perfil", e)
            }
        }
    }

    fun login(correo: String, contrasena: String) {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(correo, contrasena).await()
                result.user?.let { cargarPerfilUsuario(it.uid) }
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("Credenciales incorrectas.")
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        _usuarioActual.value = null
        _estadoAuth.value = AuthState.Idle
    }

    fun cargarRanking() {
        viewModelScope.launch {
            try {
                val snapshot = db.collection("users")
                    .orderBy("totalXp", Query.Direction.DESCENDING)
                    .limit(20)
                    .get().await()
                _rankingUsuarios.value = snapshot.toObjects(User::class.java)
            } catch (e: Exception) { Log.e("AuthViewModel", "Error ranking", e) }
        }
    }

    fun cargarRankingAmigos() {
        val user = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                val ids = (user.friendsIds + user.id).take(25) // Límite de seguridad Firestore
                val snapshot = db.collection("users").whereIn("id", ids).get().await()
                _rankingAmigos.value = snapshot.toObjects(User::class.java).sortedByDescending { it.totalXp }
            } catch (e: Exception) { Log.e("AuthViewModel", "Error ranking amigos", e) }
        }
    }
    
    fun toggleFavoriteWord(word: String) {
        val usuario = _usuarioActual.value ?: return
        val isFavorite = usuario.favoriteWordsIds.contains(word)
        viewModelScope.launch {
            val op = if (isFavorite) FieldValue.arrayRemove(word) else FieldValue.arrayUnion(word)
            db.collection("users").document(usuario.id).update("favoriteWordsIds", op).await()
            val nuevaLista = if (isFavorite) usuario.favoriteWordsIds - word else usuario.favoriteWordsIds + word
            _usuarioActual.value = usuario.copy(favoriteWordsIds = nuevaLista)
        }
    }

    fun registrarErrorEnPregunta(id: Int) {
        val usuario = _usuarioActual.value ?: return
        if (usuario.wrongQuestionsIds.contains(id)) return
        viewModelScope.launch {
            db.collection("users").document(usuario.id).update("wrongQuestionsIds", FieldValue.arrayUnion(id)).await()
            _usuarioActual.value = usuario.copy(wrongQuestionsIds = usuario.wrongQuestionsIds + id)
        }
    }

    fun actualizarMetaDiaria(xp: Int) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(usuario.id).update("dailyGoalXp", xp).await()
                _usuarioActual.value = usuario.copy(dailyGoalXp = xp)
            } catch (e: Exception) { Log.e("AuthViewModel", "Error meta diaria", e) }
        }
    }

    fun completarOnboarding(
        country: String, region: String, nativeLang: String, 
        learningLanguage: Language, level: String, name: String, 
        birthDate: String, gender: String
    ) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            _cargandoOnboarding.value = true
            try {
                val updates = mapOf(
                    "country" to country, "region" to region, "nativeLang" to nativeLang,
                    "selectedLang" to learningLanguage, "learningLevel" to level,
                    "name" to name, "birthDate" to birthDate, "gender" to gender
                )
                db.collection("users").document(usuario.id).update(updates).await()
                _usuarioActual.value = usuario.copy(
                    country = country, region = region, nativeLang = nativeLang,
                    selectedLang = learningLanguage, learningLevel = level,
                    name = name, birthDate = birthDate, gender = gender
                )
                _onboardingFinalizado.value = true
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("Error al guardar preferencias.")
            } finally {
                _cargandoOnboarding.value = false
            }
        }
    }
}
