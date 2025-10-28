package com.example.ainultugas1.Usecase

import com.example.ainultugas1.Entity.Todo
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class TodoUsecase {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val collectionName = "todo" //

    // Ambil semua todo
    suspend fun getAllTodo(): List<Todo> {
        return try {
            val data = db.collection(collectionName)
                .get()
                .await()

            if (data.isEmpty) {
                throw Exception("Tidak ada data di server")
            }
            return data.documents.map {
                Todo(
                    id = it.id,
                    title = it.getString("title").orEmpty(),
                    description = it.getString("description").orEmpty()
                )
            }
        } catch (exc: Exception) {
            throw Exception("Error mengambil data: ${exc.message}")
        }
    }

    // Tambah todo
    suspend fun createTodo(todo: Todo): Todo {
        return try {
            val payload = hashMapOf(
                "title" to todo.title,
                "description" to todo.description
            )

            val data = db.collection(collectionName)
                .add(payload)
                .await()

            todo.copy(id = data.id)
        } catch (exc: Exception) {
            throw Exception("Gagal menyimpan data ke Firestore: ${exc.message}")
        }
    }


    // Update todo
    suspend fun updateTodo(todo: Todo) {
        val payload = hashMapOf(
            "title" to todo.title,
            "description" to todo.description
        )

        try {
            db.collection(collectionName)
                .document(todo.id)
                .set(payload)
                .await()
        } catch (exc: Exception) {
            throw Exception("Gagal memperbarui todo: ${exc.message}")
        }
    }

    // Ambil satu todo berdasarkan ID
    suspend fun getTodoById(id: String): Todo? {
        val data = db.collection(collectionName)
            .document(id)
            .get()
            .await()

        return if (data.exists()) {
            Todo(
                id = data.id,
                title = data.getString("title").orEmpty(),
                description = data.getString("description").orEmpty()
            )
        } else {
            null
        }
    }
}
