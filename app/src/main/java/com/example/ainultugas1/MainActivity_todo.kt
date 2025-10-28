package com.example.ainultugas1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ainultugas1.Adaptor.TodoAdaptor
import com.example.ainultugas1.Entity.Todo
import com.example.ainultugas1.Usecase.TodoUsecase
import com.example.ainultugas1.databinding.ActivityMainTodoBinding
import kotlinx.coroutines.launch

class MainActivity_todo : AppCompatActivity() {

    private lateinit var binding: ActivityMainTodoBinding
    private lateinit var todoAdapter: TodoAdaptor
    private lateinit var todoUsecase: TodoUsecase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainTodoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        todoUsecase = TodoUsecase()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        initializeData()
        registerEvents()
    }

    private fun registerEvents() {
        binding.tombolTambah.setOnClickListener {
            toCreateTodoPage()
        }
    }

    private fun setupRecyclerView() {
        todoAdapter = TodoAdaptor(mutableListOf(), object : TodoAdaptor.TodoItemEvents {
            override fun onEdit(todo: Todo) {
                val intent = Intent(this@MainActivity_todo, EditMainActivity_todo::class.java)
                intent.putExtra("to_do_item_id", todo.id)
                startActivity(intent)
            }

            override fun onDelete(todo: Todo) {
                val builder = AlertDialog.Builder(this@MainActivity_todo)
                builder.setTitle("Konfirmasi Hapus Data")
                builder.setMessage("Apakah Anda yakin mau menghapus data ini?")

                builder.setPositiveButton("Ya") { dialog, _ ->
                    lifecycleScope.launch {
                        try {
                            todoUsecase.getTodoById(todo.id)
                            Toast.makeText(
                                this@MainActivity_todo,
                                "Data berhasil dihapus",
                                Toast.LENGTH_SHORT
                            ).show()
                            initializeData()
                        } catch (exc: Exception) {
                            displayMessage("Gagal menghapus data: ${exc.message}")
                        }
                    }
                }

                builder.setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }

                builder.create().show()
            }
        })

        binding.container.layoutManager = LinearLayoutManager(this)
        binding.container.adapter = todoAdapter
    }

    private fun initializeData() {
        binding.container.visibility = View.GONE
        binding.loading.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val data = todoUsecase.getAllTodo()
                todoAdapter.updateData(data)

                binding.loading.visibility = View.GONE
                binding.container.visibility = View.VISIBLE
            } catch (e: Exception) {
                displayMessage("Gagal memuat data: ${e.message}")
            }
        }
    }

    private fun toCreateTodoPage() {
        val intent = Intent(this, CreateTodoMainActivity::class.java)
        startActivity(intent)
    }

    private fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
