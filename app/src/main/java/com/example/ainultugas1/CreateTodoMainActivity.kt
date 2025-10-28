package com.example.ainultugas1

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.ainultugas1.Entity.Todo
import com.example.ainultugas1.Usecase.TodoUsecase
import com.example.ainultugas1.databinding.ActivityCreateTodoMainBinding
import kotlinx.coroutines.launch

class CreateTodoMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateTodoMainBinding
    private lateinit var todoUsecase: TodoUsecase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTodoMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        todoUsecase = TodoUsecase()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        registerEvents()
    }

    private fun registerEvents() {
        binding.tombolTambah.setOnClickListener {
            saveTodoToFireStore()
        }
    }

    private fun saveTodoToFireStore() {
        val title = binding.title.text.toString().trim()
        val description = binding.description.text.toString().trim()

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Judul dan Deskripsi tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val todo = Todo(
            id = "",
            title = title,
            description = description
        )

        lifecycleScope.launch {
            try {
                todoUsecase.createTodo(todo)
                Toast.makeText(this@CreateTodoMainActivity, "Sukses menambahkan data", Toast.LENGTH_SHORT).show()
                toTodoListPage()
            } catch (exc: Exception) {
                Toast.makeText(this@CreateTodoMainActivity, exc.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toTodoListPage() {
        val intent = Intent(this, MainActivity_todo::class.java)
        startActivity(intent)
        finish()
    }
}
