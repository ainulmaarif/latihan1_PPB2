package com.example.ainultugas1.Adaptor

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ainultugas1.Entity.Todo
import com.example.ainultugas1.databinding.ItemTodoBinding

class TodoAdaptor(
    private val dataset: MutableList<Todo>,
    private val events: TodoItemEvents
) : RecyclerView.Adapter<TodoAdaptor.CustomViewHolder>() {

    interface TodoItemEvents {
        fun onDelete(todo: Todo)
        fun onEdit(todo: Todo)
    }

    inner class CustomViewHolder(
        private val binding: ItemTodoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bindData(item: Todo) {
            binding.title.text = item.title
            binding.description.text = item.description

            // Klik lama untuk hapus
            binding.root.setOnLongClickListener {
                events.onDelete(item)
                true
            }

            // Klik biasa untuk edit
            binding.root.setOnClickListener {
                events.onEdit(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomViewHolder {
        val binding = ItemTodoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CustomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomViewHolder, position: Int) {
        val data = dataset[position]
        holder.bindData(data)
    }

    override fun getItemCount(): Int = dataset.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newData: List<Todo>) {
        dataset.clear()
        dataset.addAll(newData)
        notifyDataSetChanged()
    }
}
