package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiGenerationRecord
import com.example.model.AppProject
import com.example.model.PreviewPalette
import com.example.model.UiScreen
import com.example.model.UserProfile
import com.google.firebase.Firebase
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

class StudioRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun snapshotToProject(doc: DocumentSnapshot): AppProject? {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        val screensRaw = data["screens"] as? List<*> ?: emptyList<Any>()
        val screens = screensRaw.mapNotNull { (it as? Map<*, *>)?.let(UiScreen::fromMap) }
        return AppProject(
            id = doc.id,
            userId = (data["userId"] as? String).orEmpty(),
            nameEn = (data["nameEn"] as? String).orEmpty().ifBlank { "Untitled App" },
            nameAr = (data["nameAr"] as? String).orEmpty().ifBlank { "تطبيق جديد" },
            packageName = (data["packageName"] as? String).orEmpty().ifBlank { "com.studio.app" },
            description = (data["description"] as? String).orEmpty(),
            templateKey = (data["templateKey"] as? String).orEmpty().ifBlank { "BLANK" },
            minSdk = ((data["minSdk"] as? Number)?.toInt() ?: 24).coerceIn(21, 35),
            targetSdk = ((data["targetSdk"] as? Number)?.toInt() ?: 36).coerceIn(24, 37),
            versionName = (data["versionName"] as? String).orEmpty().ifBlank { "1.0.0" },
            versionCode = ((data["versionCode"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
            paletteKey = PreviewPalette.fromKey(data["paletteKey"] as? String).key,
            darkPreview = (data["darkPreview"] as? Boolean) ?: true,
            rtlPreview = (data["rtlPreview"] as? Boolean) ?: true,
            screens = screens,
            createdAt = data["createdAt"] as? com.google.firebase.Timestamp,
            updatedAt = data["updatedAt"] as? com.google.firebase.Timestamp
        )
    }

    fun observeProjects(): Flow<List<AppProject>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users").document(uid).collection("projects")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.documents.mapNotNull(::snapshotToProject) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiHistory(): Flow<List<AiGenerationRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/ai_generations"
        emitAll(
            db.collection("users").document(uid).collection("ai_generations")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiGenerationRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(displayName: String, langCode: String, darkTheme: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeName = displayName.trim().ifBlank { "Builder" }.take(100)
            val safeLang = if (langCode == "en") "en" else "ar"
            val safeTheme = if (darkTheme) "dark" else "light"
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "themeMode" to safeTheme,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "themeMode" to safeTheme,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createProject(project: AppProject): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("projects").document()
            docPath = docRef.path
            val safePkg = project.packageName.trim().take(120).let {
                if (it.length >= 3) it else "com.studio.app"
            }
            val payload = mapOf(
                "userId" to uid,
                "nameEn" to project.nameEn.trim().ifBlank { "New App" }.take(80),
                "nameAr" to project.nameAr.trim().ifBlank { "تطبيق جديد" }.take(80),
                "packageName" to safePkg,
                "description" to project.description.trim().take(400),
                "templateKey" to project.templateKey.trim().ifBlank { "BLANK" }.take(40),
                "minSdk" to project.minSdk.coerceIn(21, 35),
                "targetSdk" to project.targetSdk.coerceIn(24, 37),
                "versionName" to project.versionName.trim().ifBlank { "1.0.0" }.take(20),
                "versionCode" to project.versionCode.coerceIn(1, 100000),
                "paletteKey" to PreviewPalette.fromKey(project.paletteKey).key,
                "darkPreview" to project.darkPreview,
                "rtlPreview" to project.rtlPreview,
                "screens" to project.screens.take(12).map { it.toMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun updateProject(project: AppProject): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/${project.id}"
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "Project ID must not be blank for update" }
            val docRef = db.collection("users").document(uid).collection("projects").document(project.id)
            docPath = docRef.path
            val safePkg = project.packageName.trim().take(120).let {
                if (it.length >= 3) it else "com.studio.app"
            }
            val payload = mapOf(
                "nameEn" to project.nameEn.trim().ifBlank { "New App" }.take(80),
                "nameAr" to project.nameAr.trim().ifBlank { "تطبيق جديد" }.take(80),
                "packageName" to safePkg,
                "description" to project.description.trim().take(400),
                "templateKey" to project.templateKey.trim().ifBlank { "BLANK" }.take(40),
                "minSdk" to project.minSdk.coerceIn(21, 35),
                "targetSdk" to project.targetSdk.coerceIn(24, 37),
                "versionName" to project.versionName.trim().ifBlank { "1.0.0" }.take(20),
                "versionCode" to project.versionCode.coerceIn(1, 100000),
                "paletteKey" to PreviewPalette.fromKey(project.paletteKey).key,
                "darkPreview" to project.darkPreview,
                "rtlPreview" to project.rtlPreview,
                "screens" to project.screens.take(12).map { it.toMap() },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID must not be blank for delete" }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordAiGeneration(
        prompt: String,
        languageCode: String,
        resultTitle: String,
        resultSummary: String,
        screenCount: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_generations"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("ai_generations").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "prompt" to prompt.trim().ifBlank { "App Blueprint" }.take(1000),
                "language" to if (languageCode == "en") "en" else "ar",
                "resultTitle" to resultTitle.trim().ifBlank { "Generated App" }.take(120),
                "resultSummary" to resultSummary.trim().take(600),
                "screenCount" to screenCount.coerceIn(0, 20),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
