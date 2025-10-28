package com.example.ainultugas1

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.ainultugas1.Entity.Todo
import com.example.ainultugas1.Usecase.TodoUsecase
import com.example.ainultugas1.databinding.ActivityEditMainTodoBinding
import kotlinx.coroutines.launch

class EditMainActivity_todo : AppCompatActivity() {

    private lateinit var binding: ActivityEditMainTodoBinding
    private lateinit var todoItemId: String
    private lateinit var todoUsecase: TodoUsecase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditMainTodoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ambil ID Todo dari Intent
        todoItemId = intent.getStringExtra("to_do_item_id").orEmpty()
        todoUsecase = TodoUsecase()

        registerEvents()
    }

    override fun onStart() {
        super.onStart()
        loadData()
    }

    private fun registerEvents() {
        binding.tombolEdit.setOnClickListener {
            lifecycleScope.launch {
                val title = binding.editTitle.text.toString().trim()
                val description = binding.editDescription.text.toString().trim()

                if (title.isEmpty() || description.isEmpty()) {
                    displayMessage("Judul dan deskripsi tidak boleh kosong!")
                    return@launch
                }

                val payload = Todo(
                    id = todoItemId,
                    title = title,
                    description = description
                )

                try {
                    todoUsecase.updateTodo(payload)
                    displayMessage("Berhasil memperbarui data")
                    back()
                } catch (exc: Exception) {
                    displayMessage("Gagal memperbarui data: ${exc.message}")
                }
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val data = todoUsecase.getTodoById(todoItemId)
            if (data == null) {
                displayMessage("Data task tidak ditemukan di server")
                back()
                return@launch
            }

            binding.editTitle.setText(data.title)
            binding.editDescription.setText(data.description)
        }
    }

    private fun back() {
        val intent = Intent(this, MainActivity_todo::class.java)
        startActivity(intent)
        finish()
    }

    private fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
