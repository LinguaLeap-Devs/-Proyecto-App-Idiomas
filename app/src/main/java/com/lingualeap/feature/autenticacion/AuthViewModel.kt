package com.lingualeap.feature.autenticacion

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.lingualeap.data.ThemeManager
import com.lingualeap.data.model.AuthState
import com.lingualeap.data.model.Language
import com.lingualeap.data.model.User
import com.lingualeap.data.model.calcularLiga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar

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

    // Datos pendientes para registro con verificación de email
    private var _nombrePendiente = ""
    private var _correoPendiente = ""

    // Exposed for GamificationViewModel callback
    fun actualizarUsuario(user: User) {
        _usuarioActual.value = user
    }

    init {
        auth.currentUser?.let { user ->
            if (user.isEmailVerified) {
                _estadoAuth.value = AuthState.Loading
                cargarPerfilUsuario(user.uid)
            } else {
                viewModelScope.launch {
                    user.reload().await()
                    if (user.isEmailVerified) {
                        cargarPerfilUsuario(user.uid)
                    } else {
                        _estadoAuth.value = AuthState.EmailVerificationRequired
                    }
                }
            }
        }
    }

    // --- AUTENTICACIÓN ---

    fun login(correo: String, contrasena: String) {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(correo, contrasena).await()
                result.user?.let { user ->
                    user.reload().await()
                    if (!user.isEmailVerified) {
                        _estadoAuth.value = AuthState.Error("EMAIL:Debes verificar tu correo antes de iniciar sesión.")
                        return@launch
                    }
                    cargarPerfilUsuario(user.uid)
                }
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("GENERAL:Credenciales incorrectas.")
            }
        }
    }

    fun registrar(nombre: String, correo: String, contrasena: String) {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(correo, contrasena).await()
                result.user?.let { user ->
                    user.sendEmailVerification().await()
                    _nombrePendiente = nombre.trim()
                    _correoPendiente = correo.trim()
                    _estadoAuth.value = AuthState.EmailVerificationRequired
                }
            } catch (e: FirebaseAuthUserCollisionException) {
                _estadoAuth.value = AuthState.Error("EMAIL:Este correo ya está registrado.")
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                _estadoAuth.value = AuthState.Error("EMAIL:Correo electrónico inválido.")
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: ""
                val prefijo = when {
                    msg.contains("email", ignoreCase = true) || msg.contains("mail", ignoreCase = true) -> "EMAIL:"
                    msg.contains("password", ignoreCase = true) || msg.contains("contraseña", ignoreCase = true) -> "PASSWORD:"
                    else -> "GENERAL:"
                }
                _estadoAuth.value = AuthState.Error("$prefijo$msg")
            }
        }
    }

    fun verificarCorreo() {
        viewModelScope.launch {
            _estadoAuth.value = AuthState.Loading
            try {
                val user = auth.currentUser ?: run {
                    _estadoAuth.value = AuthState.Error("GENERAL:No se encontró la sesión. Vuelve a registrarte.")
                    return@launch
                }
                user.reload().await()
                if (user.isEmailVerified) {
                    val uid = user.uid
                    val nuevoUsuario = User(
                        id = uid,
                        name = _nombrePendiente,
                        email = _correoPendiente,
                        avatarInitials = _nombrePendiente.take(2).uppercase(),
                        memberSince = System.currentTimeMillis()
                    )
                    db.collection("users").document(uid).set(nuevoUsuario).await()
                    _usuarioActual.value = nuevoUsuario
                    _estadoAuth.value = AuthState.Success(nuevoUsuario)
                } else {
                    _estadoAuth.value = AuthState.Error("GENERAL:Aún no has verificado tu correo.")
                }
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("GENERAL:Error al verificar: ${e.localizedMessage}")
            }
        }
    }

    fun reenviarVerificacion() {
        viewModelScope.launch {
            try {
                auth.currentUser?.sendEmailVerification()?.await()
                _estadoAuth.value = AuthState.Error("GENERAL:Correo de verificación reenviado.")
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("GENERAL:Error al reenviar: ${e.localizedMessage}")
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
                _estadoAuth.value = AuthState.Error("GENERAL:Error con Google")
            }
        }
    }

    fun enviarRestablecerContrasena(correo: String) {
        if (correo.isBlank()) {
            _estadoAuth.value = AuthState.Error("EMAIL:Ingresa tu correo primero")
            return
        }
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(correo).await()
                _estadoAuth.value = AuthState.Error("GENERAL:Correo de restablecimiento enviado.")
            } catch (e: Exception) {
                _estadoAuth.value = AuthState.Error("GENERAL:Error al enviar: ${e.localizedMessage}")
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        _usuarioActual.value = null
        _estadoAuth.value = AuthState.Idle
        _nombrePendiente = ""
        _correoPendiente = ""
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
                if (user != null) {
                    val ahora = Calendar.getInstance()
                    val ultimaLeccion = Calendar.getInstance().apply { timeInMillis = user.fechaUltimaLeccion }
                    val updates = mutableMapOf<String, Any>()

                    if (user.fechaUltimaLeccion > 0 &&
                        ahora.get(Calendar.DAY_OF_YEAR) != ultimaLeccion.get(Calendar.DAY_OF_YEAR)) {
                        updates["todayXp"] = 0
                    }

                    if (user.fechaUltimaLeccion > 0 &&
                        ahora.get(Calendar.WEEK_OF_YEAR) != ultimaLeccion.get(Calendar.WEEK_OF_YEAR)) {
                        updates["weeklyXp"] = 0
                        updates["monthlyXp"] = 0
                    }

                    val ligaCorrecta = calcularLiga(user.totalXp)
                    if (ligaCorrecta != user.currentLeague) {
                        updates["currentLeague"] = ligaCorrecta
                    }

                    if (updates.isNotEmpty()) {
                        db.collection("users").document(uid).update(updates).await()
                    }

                    val userFinal = if (updates.isNotEmpty()) {
                        doc.toObject(User::class.java)?.let {
                            var u = it
                            updates.forEach { (k, v) ->
                                when (k) {
                                    "todayXp" -> u = u.copy(todayXp = (v as Long).toInt())
                                    "weeklyXp" -> u = u.copy(weeklyXp = (v as Long).toInt())
                                    "monthlyXp" -> u = u.copy(monthlyXp = (v as Long).toInt())
                                    "currentLeague" -> u = u.copy(currentLeague = v as String)
                                }
                            }
                            u
                        } ?: user
                    } else user

                    _usuarioActual.value = userFinal
                    _estadoAuth.value = AuthState.Success(userFinal)
                    themeManager.saveDarkMode(userFinal.darkModeEnabled)
                } else {
                    val fbUser = auth.currentUser
                    if (fbUser != null && fbUser.isEmailVerified) {
                        val email = fbUser.email ?: ""
                        val nombre = email.substringBefore("@")
                        val nuevoUsuario = User(
                            id = uid,
                            name = nombre,
                            email = email,
                            avatarInitials = nombre.take(2).uppercase(),
                            memberSince = System.currentTimeMillis()
                        )
                        db.collection("users").document(uid).set(nuevoUsuario).await()
                        _usuarioActual.value = nuevoUsuario
                        _estadoAuth.value = AuthState.Success(nuevoUsuario)
                    } else {
                        _estadoAuth.value = AuthState.EmailVerificationRequired
                    }
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error perfil", e)
                _estadoAuth.value = AuthState.Error("GENERAL:Error de conexión. Verifica tu internet.")
            }
        }
    }

    fun actualizarNombre(nuevoNombre: String) {
        actualizarCampoUsuario("name", nuevoNombre) { copy(name = nuevoNombre) }
    }

    fun cambiarContrasena(nueva: String) {
        viewModelScope.launch {
            try { auth.currentUser?.updatePassword(nueva)?.await() }
            catch (e: Exception) { _estadoAuth.value = AuthState.Error("GENERAL:Error al cambiar contraseña") }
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
                _estadoAuth.value = AuthState.Error("GENERAL:Error Onboarding")
            } finally {
                _cargandoOnboarding.value = false
            }
        }
    }
}
