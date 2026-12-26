package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud workspaces.")

    private fun projectsCol(uid: String) =
        db.collection("users").document(uid).collection("projects")

    private fun filesCol(uid: String, projectId: String) =
        projectsCol(uid).document(projectId).collection("files")

    private fun snippetsCol(uid: String) =
        db.collection("users").document(uid).collection("snippets")

    fun observeProjects(userId: String): Flow<List<StudioProject>> = flow {
        val path = "users/$userId/projects"
        emitAll(
            projectsCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudioProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareByDescending<StudioProject> { it.pinned }
                            .thenByDescending { it.updatedAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFiles(userId: String, projectId: String): Flow<List<ProjectFile>> = flow {
        val path = "users/$userId/projects/$projectId/files"
        emitAll(
            filesCol(userId, projectId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProjectFile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedBy { it.path.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSnippets(userId: String): Flow<List<CodeSnippet>> = flow {
        val path = "users/$userId/snippets"
        emitAll(
            snippetsCol(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CodeSnippet::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedBy { it.prefix.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createProjectFromTemplate(
        name: String,
        description: String,
        template: ProjectTemplateType,
    ): Result<String> {
        var docPath = "users/unknown/projects"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Project name cannot be empty." }
            val cleanDescription = description.trim().ifBlank { template.defaultDescription }.take(240)
            val starterFiles = StudioTemplates.starterFilesFor(template, cleanName)

            val projectRef = projectsCol(uid).document()
            val projectId = projectRef.id
            docPath = projectRef.path

            val batch = db.batch()
            batch.set(
                projectRef,
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "description" to cleanDescription,
                    "templateType" to template.name,
                    "frameworkLabel" to template.frameworkLabel.take(40),
                    "languageTag" to template.languageTag.take(20),
                    "fileCount" to starterFiles.size.toLong(),
                    "pinned" to false,
                    "status" to ProjectStatus.ACTIVE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )

            starterFiles.forEach { fileSpec ->
                val fileRef = filesCol(uid, projectId).document()
                batch.set(
                    fileRef,
                    mapOf(
                        "userId" to uid,
                        "projectId" to projectId,
                        "name" to fileSpec.name.take(80),
                        "path" to fileSpec.path.take(120),
                        "language" to fileSpec.language.name,
                        "content" to fileSpec.content.take(150000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            batch.commit().await()
            Result.success(projectId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePinProject(projectId: String, newPinned: Boolean): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID is required." }
            val ref = projectsCol(uid).document(projectId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "pinned" to newPinned,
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

    suspend fun renameProject(projectId: String, newName: String, newDescription: String): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Project name cannot be empty." }
            val ref = projectsCol(uid).document(projectId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "name" to cleanName,
                    "description" to newDescription.trim().take(240),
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

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID is required." }
            val ref = projectsCol(uid).document(projectId)
            docPath = ref.path
            val childFiles = filesCol(uid, projectId).get().await()
            val batch = db.batch()
            childFiles.documents.forEach { batch.delete(it.reference) }
            batch.delete(ref)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createFile(
        projectId: String,
        name: String,
        path: String,
        language: CodeLanguage,
        initialContent: String,
        currentFileCount: Long,
    ): Result<String> {
        var docPath = "users/unknown/projects/$projectId/files"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            val cleanPath = path.trim().ifBlank { cleanName }.take(120)
            require(projectId.isNotBlank()) { "Project ID is required." }
            require(cleanName.isNotEmpty()) { "File name cannot be empty." }
            val fileRef = filesCol(uid, projectId).document()
            docPath = fileRef.path
            val nextCount = (currentFileCount + 1L).coerceIn(0L, 100L)
            val batch = db.batch()
            batch.set(
                fileRef,
                mapOf(
                    "userId" to uid,
                    "projectId" to projectId,
                    "name" to cleanName,
                    "path" to cleanPath,
                    "language" to language.name,
                    "content" to initialContent.take(150000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                projectsCol(uid).document(projectId),
                mapOf(
                    "fileCount" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(fileRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveFileContent(
        projectId: String,
        fileId: String,
        content: String,
    ): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId/files/$fileId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank() && fileId.isNotBlank()) { "Invalid file reference." }
            val fileRef = filesCol(uid, projectId).document(fileId)
            docPath = fileRef.path
            val safeContent = content.take(150000)
            fileRef.update(
                mapOf(
                    "content" to safeContent,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            projectsCol(uid).document(projectId).update(
                mapOf("updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFile(
        projectId: String,
        fileId: String,
        currentFileCount: Long,
    ): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId/files/$fileId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank() && fileId.isNotBlank()) { "Invalid file reference." }
            val fileRef = filesCol(uid, projectId).document(fileId)
            docPath = fileRef.path
            val nextCount = (currentFileCount - 1L).coerceIn(0L, 100L)
            val batch = db.batch()
            batch.delete(fileRef)
            batch.update(
                projectsCol(uid).document(projectId),
                mapOf(
                    "fileCount" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSnippet(
        prefix: String,
        title: String,
        language: CodeLanguage,
        body: String,
    ): Result<String> {
        var docPath = "users/unknown/snippets"
        return try {
            val uid = requireUserId()
            val cleanPrefix = prefix.trim().take(30)
            val cleanTitle = title.trim().take(60)
            val cleanBody = body.take(10000)
            require(cleanPrefix.isNotEmpty()) { "Snippet prefix is required." }
            require(cleanTitle.isNotEmpty()) { "Snippet title is required." }
            require(cleanBody.isNotBlank()) { "Snippet code body is required." }
            val ref = snippetsCol(uid).document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "prefix" to cleanPrefix,
                    "title" to cleanTitle,
                    "language" to language.name,
                    "body" to cleanBody,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSnippet(snippetId: String): Result<Unit> {
        var docPath = "users/unknown/snippets/$snippetId"
        return try {
            val uid = requireUserId()
            require(snippetId.isNotBlank()) { "Snippet ID is required." }
            val ref = snippetsCol(uid).document(snippetId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
