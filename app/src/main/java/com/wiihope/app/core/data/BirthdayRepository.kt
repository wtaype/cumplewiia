package com.cumplewii.app.core.data

import com.cumplewii.app.core.model.Birthday
import com.cumplewii.app.core.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class BirthdayRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun load(profile: UserProfile): List<Birthday> {
        val snapshot = firestore.collection("cumples")
            .whereEqualTo("ownerUid", profile.uid)
            .get()
            .await()

        return snapshot.documents.map(Birthday::fromFirestore)
            .sortedWith(compareBy<Birthday> { it.daysUntil() }.thenBy { it.nombre.lowercase() })
    }

    suspend fun save(profile: UserProfile, birthday: Birthday) {
        val doc = if (birthday.id.isBlank()) firestore.collection("cumples").document() else firestore.collection("cumples").document(birthday.id)
        doc.set(
            birthday.copy(
                id = doc.id,
                ownerUid = profile.uid,
                usuario = profile.usuarioLimpio,
            ).toFirestore()
        ).await()
    }

    suspend fun delete(birthday: Birthday) {
        require(birthday.id.isNotBlank()) { "Cumple sin id" }
        firestore.collection("cumples").document(birthday.id).delete().await()
    }
}
