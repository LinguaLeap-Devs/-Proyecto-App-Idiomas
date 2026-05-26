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

    // --- AUTENTICACIÓN ---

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
                    memberSince = System.currentTimeMillis()
                )
                db.collection("users").document(uid).set(nuevoUsuario).await()
                _usuarioActual.value = nuevoUsuario
                _estadoAuth.value = AuthState.Success(nuevoUsuario)
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error(e.localizedMessage ?: "Error al registrar")
            }
        }
    }

    fun loginConGoogle(idToken: String) {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                result.user?.let { cargarPerfilUsuario(it.uid) }
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("Error con Google")
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        _usuarioActual.value = null
        _estadoAuth.value = AuthState.Idle
    }

    fun limpiarError() {
        if (_estadoAuth.value is AuthState.Error) _estadoAuth.value = AuthState.Idle
    }

    fun mostrarErrorManual(mensaje: String) {
        _estadoAuth.value = AuthState.Error(mensaje)
    }

    // --- PERFIL Y AJUSTES ---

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
            } catch (e: Exception) { Log.e("AuthViewModel", "Error perfil", e) }
        }
    }

    fun actualizarNombre(nuevoNombre: String) {
        actualizarCampoUsuario("name", nuevoNombre) { copy(name = nuevoNombre) }
    }

    fun cambiarContrasena(nueva: String) {
        viewModelScope.launch {
            try { auth.currentUser?.updatePassword(nueva)?.await() }
            catch (e: Exception) { _estadoAuth.value = AuthState.Error("Error al cambiar contraseña") }
        }
    }

    fun actualizarMetaDiaria(xp: Int) {
        actualizarCampoUsuario("dailyGoalXp", xp) { copy(dailyGoalXp = xp) }
    }

    fun actualizarIdiomaUsuario(lang: Language) {
        actualizarCampoUsuario("selectedLang", lang) { copy(selectedLang = lang) }
    }

    fun actualizarIdiomaNativo(idioma: String) {
        actualizarCampoUsuario("nativeLang", idioma) { copy(nativeLang = idioma) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            themeManager.saveDarkMode(enabled)
            actualizarCampoUsuario("darkModeEnabled", enabled) { copy(darkModeEnabled = enabled) }
        }
    }

    fun toggleNotificaciones(e: Boolean) = actualizarCampoUsuario("notificationsEnabled", e) { copy(notificationsEnabled = e) }
    fun toggleStreakNotifications(e: Boolean) = actualizarCampoUsuario("streakNotificationsEnabled", e) { copy(streakNotificationsEnabled = e) }
    fun toggleSounds(e: Boolean) = actualizarCampoUsuario("soundsEnabled", e) { copy(soundsEnabled = e) }
    fun toggleEmailNotifications(e: Boolean) = actualizarCampoUsuario("emailNotificationsEnabled", e) { copy(emailNotificationsEnabled = e) }
    fun toggleShowAiChatIdeas(e: Boolean) = actualizarCampoUsuario("showAiChatIdeas", e) { copy(showAiChatIdeas = e) }
    fun updateChatTextSize(s: Float) = actualizarCampoUsuario("chatTextSize", s) { copy(chatTextSize = s) }

    private fun actualizarCampoUsuario(campo: String, valor: Any, localUpdate: User.() -> User) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(usuario.id).update(campo, valor).await()
                _usuarioActual.value = usuario.localUpdate()
            } catch (e: Exception) { Log.e("AuthViewModel", "Error $campo", e) }
        }
    }

    // --- GAMIFICACIÓN Y ESTUDIO ---

    fun marcarLeccionCompletada(lessonId: Int, xp: Int) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                val userRef = db.collection("users").document(usuario.id)
                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val total = (snapshot.getLong("totalXp") ?: 0L) + xp
                    transaction.update(userRef, "completedLessons", FieldValue.arrayUnion(lessonId))
                    transaction.update(userRef, "totalXp", total)
                    transaction.update(userRef, "todayXp", (snapshot.getLong("todayXp") ?: 0L) + xp)
                    transaction.update(userRef, "weeklyXp", (snapshot.getLong("weeklyXp") ?: 0L) + xp)
                }.await()
                actualizarRachaTrasActividad(usuario)
                cargarPerfilUsuario(usuario.id)
            } catch (e: Exception) { Log.e("AuthViewModel", "Error progreso", e) }
        }
    }

    private suspend fun actualizarRachaTrasActividad(usuario: User) {
        val ahora = System.currentTimeMillis()
        val hoy = Calendar.getInstance()
        val ultima = Calendar.getInstance().apply { timeInMillis = usuario.fechaUltimaLeccion }
        
        if (usuario.fechaUltimaLeccion == 0L || hoy.get(Calendar.DAY_OF_YEAR) != ultima.get(Calendar.DAY_OF_YEAR)) {
            val diff = if (usuario.fechaUltimaLeccion == 0L) 0L else TimeUnit.MILLISECONDS.toDays(ahora - usuario.fechaUltimaLeccion)
            val nuevaRacha = if (diff <= 1) usuario.streakDays + 1 else 1
            
            db.collection("users").document(usuario.id).update(mapOf(
                "streakDays" to nuevaRacha,
                "fechaUltimaLeccion" to ahora,
                "activityHistory" to FieldValue.arrayUnion(ahora)
            )).await()
        }
    }

    fun registrarErrorEnPregunta(id: Int) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            db.collection("users").document(usuario.id).update("wrongQuestionsIds", FieldValue.arrayUnion(id)).await()
            _usuarioActual.value = usuario.copy(wrongQuestionsIds = usuario.wrongQuestionsIds + id)
        }
    }

    fun eliminarErrorDePregunta(id: Int) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            db.collection("users").document(usuario.id).update("wrongQuestionsIds", FieldValue.arrayRemove(id)).await()
            _usuarioActual.value = usuario.copy(wrongQuestionsIds = usuario.wrongQuestionsIds - id)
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

    // --- RANKING Y SOCIAL ---

    fun cargarRanking() {
        viewModelScope.launch {
            try {
                val snap = db.collection("users").orderBy("totalXp", Query.Direction.DESCENDING).limit(20).get().await()
                _rankingUsuarios.value = snap.toObjects(User::class.java)
            } catch (e: Exception) { Log.e("AuthViewModel", "Error ranking", e) }
        }
    }

    fun cargarRankingAmigos() {
        val u = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                val ids = (u.friendsIds + u.id).take(25)
                val snap = db.collection("users").whereIn("id", ids).get().await()
                _rankingAmigos.value = snap.toObjects(User::class.java).sortedByDescending { it.totalXp }
            } catch (e: Exception) { Log.e("AuthViewModel", "Error amigos", e) }
        }
    }

    fun buscarUsuarios(query: String) {
        if (query.isBlank()) { _resultadosBusqueda.value = emptyList(); return }
        viewModelScope.launch {
            try {
                val snap = db.collection("users").orderBy("name").startAt(query).endAt(query + "\uf8ff").limit(10).get().await()
                _resultadosBusqueda.value = snap.toObjects(User::class.java).filter { it.id != _usuarioActual.value?.id }
            } catch (e: Exception) { Log.e("AuthViewModel", "Error búsqueda", e) }
        }
    }

    fun limpiarBusqueda() { _resultadosBusqueda.value = emptyList() }

    fun agregarAmigo(amigoId: String) {
        val u = _usuarioActual.value ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(u.id).update("friendsIds", FieldValue.arrayUnion(amigoId)).await()
                _usuarioActual.value = u.copy(friendsIds = u.friendsIds + amigoId)
                cargarRankingAmigos()
            } catch (e: Exception) { Log.e("AuthViewModel", "Error amigo", e) }
        }
    }

    fun completarOnboarding(
        country: String,
        region: String,
        nativeLang: String,
        learningLanguage: Language,
        level: String,
        name: String,
        birthDate: String,
        gender: String
    ) {
        val u = _usuarioActual.value ?: return
        viewModelScope.launch {
            _cargandoOnboarding.value = true
            try {
                val m = mapOf(
                    "country" to country,
                    "region" to region,
                    "nativeLang" to nativeLang,
                    "selectedLang" to learningLanguage,
                    "learningLevel" to level,
                    "name" to name,
                    "birthDate" to birthDate,
                    "gender" to gender
                )
                db.collection("users").document(u.id).update(m).await()
                _usuarioActual.value = u.copy(
                    country = country,
                    region = region,
                    nativeLang = nativeLang,
                    selectedLang = learningLanguage,
                    learningLevel = level,
                    name = name,
                    birthDate = birthDate,
                    gender = gender
                )
                _onboardingFinalizado.value = true
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("Error Onboarding")
            } finally {
                _cargandoOnboarding.value = false
            }
        }
    }
}
