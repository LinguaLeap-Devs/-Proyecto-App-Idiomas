package com.lingualeap.feature.autenticacion

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.lingualeap.data.model.User
import com.lingualeap.data.model.calcularLiga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.concurrent.TimeUnit

class GamificationViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _ultimoXpGanado = MutableStateFlow(0)
    val ultimoXpGanado: StateFlow<Int> = _ultimoXpGanado.asStateFlow()

    private fun getUsuarioActual(): User? {
        val uid = auth.currentUser?.uid ?: return null
        // Returns a cached local value; caller should handle null
        return null
    }

    fun marcarLeccionCompletada(lessonId: Int, xp: Int, onActualizado: (User) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val userRef = db.collection("users").document(uid)
                var nuevoTotalXp = xp
                var nuevoTodayXp = xp
                var nuevoWeeklyXp = xp
                var nuevoMonthlyXp = xp
                var nuevaLiga = calcularLiga(nuevoTotalXp)
                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val total = (snapshot.getLong("totalXp") ?: 0L) + xp
                    nuevoTotalXp = total.toInt()
                    nuevoTodayXp = ((snapshot.getLong("todayXp") ?: 0L) + xp).toInt()
                    nuevoWeeklyXp = ((snapshot.getLong("weeklyXp") ?: 0L) + xp).toInt()
                    nuevoMonthlyXp = ((snapshot.getLong("monthlyXp") ?: 0L) + xp).toInt()
                    nuevaLiga = calcularLiga(nuevoTotalXp)
                    transaction.update(userRef, "completedLessons", FieldValue.arrayUnion(lessonId))
                    transaction.update(userRef, "totalXp", total)
                    transaction.update(userRef, "todayXp", nuevoTodayXp.toLong())
                    transaction.update(userRef, "weeklyXp", nuevoWeeklyXp.toLong())
                    transaction.update(userRef, "monthlyXp", nuevoMonthlyXp.toLong())
                    transaction.update(userRef, "currentLeague", nuevaLiga)
                }.await()
                actualizarRachaTrasActividad(uid)
                _ultimoXpGanado.value = xp
                val userSnapshot = db.collection("users").document(uid).get().await()
                val usuario = userSnapshot.toObject(User::class.java)
                if (usuario != null) {
                    val updated = usuario.copy(
                        totalXp = nuevoTotalXp,
                        todayXp = nuevoTodayXp,
                        weeklyXp = nuevoWeeklyXp,
                        monthlyXp = nuevoMonthlyXp,
                        currentLeague = nuevaLiga,
                        completedLessons = usuario.completedLessons + lessonId
                    )
                    onActualizado(updated)
                }
            } catch (e: Exception) { Log.e("GamificationVM", "Error progreso", e) }
        }
    }

    fun reclamarCofre(chestId: Int, xp: Int, onActualizado: (User) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val userRef = db.collection("users").document(uid)
                var nuevoTotalXp = xp
                var nuevoTodayXp = xp
                var nuevoWeeklyXp = xp
                var nuevoMonthlyXp = xp
                var nuevaLiga = calcularLiga(nuevoTotalXp)
                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val total = (snapshot.getLong("totalXp") ?: 0L) + xp
                    nuevoTotalXp = total.toInt()
                    nuevoTodayXp = ((snapshot.getLong("todayXp") ?: 0L) + xp).toInt()
                    nuevoWeeklyXp = ((snapshot.getLong("weeklyXp") ?: 0L) + xp).toInt()
                    nuevoMonthlyXp = ((snapshot.getLong("monthlyXp") ?: 0L) + xp).toInt()
                    nuevaLiga = calcularLiga(nuevoTotalXp)
                    transaction.update(userRef, "totalXp", total)
                    transaction.update(userRef, "todayXp", nuevoTodayXp.toLong())
                    transaction.update(userRef, "weeklyXp", nuevoWeeklyXp.toLong())
                    transaction.update(userRef, "monthlyXp", nuevoMonthlyXp.toLong())
                    transaction.update(userRef, "currentLeague", nuevaLiga)
                }.await()
                actualizarRachaTrasActividad(uid)
                _ultimoXpGanado.value = xp
                val userSnapshot = db.collection("users").document(uid).get().await()
                val usuario = userSnapshot.toObject(User::class.java)
                if (usuario != null) {
                    val updated = usuario.copy(
                        totalXp = nuevoTotalXp,
                        todayXp = nuevoTodayXp,
                        weeklyXp = nuevoWeeklyXp,
                        monthlyXp = nuevoMonthlyXp,
                        currentLeague = nuevaLiga
                    )
                    onActualizado(updated)
                }
            } catch (e: Exception) { Log.e("GamificationVM", "Error cofre", e) }
        }
    }

    private suspend fun actualizarRachaTrasActividad(uid: String) {
        val userSnapshot = db.collection("users").document(uid).get().await()
        val usuario = userSnapshot.toObject(User::class.java) ?: return
        val ahora = System.currentTimeMillis()
        val hoy = Calendar.getInstance()
        val ultima = Calendar.getInstance().apply { timeInMillis = usuario.fechaUltimaLeccion }

        if (usuario.fechaUltimaLeccion == 0L || hoy.get(Calendar.DAY_OF_YEAR) != ultima.get(Calendar.DAY_OF_YEAR)) {
            val diff = if (usuario.fechaUltimaLeccion == 0L) 0L else TimeUnit.MILLISECONDS.toDays(ahora - usuario.fechaUltimaLeccion)
            val nuevaRacha = if (diff <= 1) usuario.streakDays + 1 else 1
            db.collection("users").document(uid).update(mapOf(
                "streakDays" to nuevaRacha,
                "fechaUltimaLeccion" to ahora,
                "activityHistory" to FieldValue.arrayUnion(ahora)
            )).await()
        }
    }

    fun registrarErrorEnPregunta(id: Int) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            db.collection("users").document(uid).update("wrongQuestionsIds", FieldValue.arrayUnion(id)).await()
        }
    }

    fun eliminarErrorDePregunta(id: Int) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            db.collection("users").document(uid).update("wrongQuestionsIds", FieldValue.arrayRemove(id)).await()
        }
    }

    fun toggleFavoriteWord(word: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val userDoc = db.collection("users").document(uid).get().await()
                val usuario = userDoc.toObject(User::class.java) ?: return@launch
                val isFavorite = usuario.favoriteWordsIds.contains(word)
                val op = if (isFavorite) FieldValue.arrayRemove(word) else FieldValue.arrayUnion(word)
                db.collection("users").document(uid).update("favoriteWordsIds", op).await()
            } catch (e: Exception) { Log.e("GamificationVM", "Error fav", e) }
        }
    }
}
