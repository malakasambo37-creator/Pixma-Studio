package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.DesignProject
import com.example.data.model.ProjectCategory
import com.example.data.model.StyleToken
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudioRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Desainer Pixma").take(80)
            val photoUrl = user.photoUrl?.toString()?.take(500)
            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!photoUrl.isNullOrBlank()) {
                    payload["photoUrl"] = photoUrl
                }
                docRef.set(payload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "displayName" to displayName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!photoUrl.isNullOrBlank()) {
                    updatePayload["photoUrl"] = photoUrl
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeProjects(userId: String): Flow<List<DesignProject>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("projects")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DesignProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProject(userId: String, projectId: String): Flow<DesignProject?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid/projects/$projectId"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("projects")
                .document(projectId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        DesignProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createProject(
        userId: String,
        title: String,
        category: ProjectCategory,
        canvasPreset: String,
        showGrid: Boolean,
        snapEnabled: Boolean,
        frames: List<DesignFrame>,
        nodes: List<DesignNode>,
    ): Result<String> {
        var docPath = "users/$userId/projects"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val safeTitle = title.trim().ifBlank { "Desain Baru" }.take(80)
            val safePreset = canvasPreset.trim().ifBlank { "Mobile 360x640" }.take(40)
            val docRef = db.collection("users").document(uid).collection("projects").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "category" to category.label,
                "canvasPreset" to safePreset,
                "showGrid" to showGrid,
                "snapEnabled" to snapEnabled,
                "frames" to frames.take(20).map { it.toMap() },
                "nodes" to nodes.take(150).map { it.toMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProject(
        userId: String,
        projectId: String,
        title: String,
        category: ProjectCategory,
        canvasPreset: String,
        showGrid: Boolean,
        snapEnabled: Boolean,
        frames: List<DesignFrame>,
        nodes: List<DesignNode>,
    ): Result<Unit> {
        var docPath = "users/$userId/projects/$projectId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            require(projectId.isNotBlank()) { "Project ID tidak boleh kosong" }
            val safeTitle = title.trim().ifBlank { "Desain Tanpa Judul" }.take(80)
            val safePreset = canvasPreset.trim().ifBlank { "Custom" }.take(40)
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "title" to safeTitle,
                    "category" to category.label,
                    "canvasPreset" to safePreset,
                    "showGrid" to showGrid,
                    "snapEnabled" to snapEnabled,
                    "frames" to frames.take(20).map { it.toMap() },
                    "nodes" to nodes.take(150).map { it.toMap() },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renameProject(userId: String, projectId: String, newTitle: String): Result<Unit> {
        val docPath = "users/$userId/projects/$projectId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val safeTitle = newTitle.trim().ifBlank { "Desain Tanpa Judul" }.take(80)
            db.collection("users").document(uid).collection("projects").document(projectId)
                .update(
                    mapOf(
                        "title" to safeTitle,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(userId: String, projectId: String): Result<Unit> {
        val docPath = "users/$userId/projects/$projectId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            db.collection("users").document(uid).collection("projects").document(projectId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStyleTokens(userId: String): Flow<List<StyleToken>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid/styles"
        emitAll(
            db.collection("users")
                .document(uid)
                .collection("styles")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StyleToken::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStyleToken(
        userId: String,
        name: String,
        primaryHex: String,
        secondaryHex: String?,
        gradientEnabled: Boolean,
    ): Result<Unit> {
        var docPath = "users/$userId/styles"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val docRef = db.collection("users").document(uid).collection("styles").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().ifBlank { "Token Warna" }.take(50),
                "primaryHex" to primaryHex.take(10),
                "secondaryHex" to secondaryHex?.takeIf { it.isNotBlank() }?.take(10),
                "gradientEnabled" to gradientEnabled,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStyleToken(userId: String, styleId: String): Result<Unit> {
        val docPath = "users/$userId/styles/$styleId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            db.collection("users").document(uid).collection("styles").document(styleId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
