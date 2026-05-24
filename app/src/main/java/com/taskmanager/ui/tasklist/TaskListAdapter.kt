package com.taskmanager.ui.tasklist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.taskmanager.R
import com.taskmanager.data.db.entity.Task
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.databinding.ItemTaskBinding
import com.taskmanager.util.DateUtils

/**
 * Adaptador para la lista de tareas con RecyclerView.
 * Usa ListAdapter con DiffUtil para actualizaciones eficientes.
 */
class TaskListAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onStatusToggle: (Task) -> Unit
) : ListAdapter<Task, TaskListAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.apply {
                tvTitle.text = task.title
                tvType.text = task.type
                tvPriority.text = task.priority
                tvDueDate.text = DateUtils.formatRelative(task.dueDate)
                tvFullDate.text = DateUtils.formatDate(task.dueDate)

                // Chip de tipo
                chipType.text = task.type
                chipType.setChipBackgroundColorResource(
                    when (task.type) {
                        "Personal" -> R.color.type_personal
                        "Trabajo" -> R.color.type_work
                        "Estudio" -> R.color.type_study
                        "Salud" -> R.color.type_health
                        else -> R.color.type_other
                    }
                )

                // Indicador de prioridad
                val priorityColor = when (task.priority) {
                    "Alta" -> R.color.priority_high
                    "Media" -> R.color.priority_medium
                    else -> R.color.priority_low
                }
                viewPriorityIndicator.setBackgroundColor(
                    ContextCompat.getColor(root.context, priorityColor)
                )

                // Checkbox de estado
                cbStatus.isChecked = task.status == TaskStatus.COMPLETED
                cbStatus.setOnCheckedChangeListener { _, _ ->
                    onStatusToggle(task)
                }

                // Indicador de vencimiento
                val isOverdue = DateUtils.isOverdue(
                    task.dueDate,
                    task.status == TaskStatus.COMPLETED
                )
                tvOverdueBadge.visibility = if (isOverdue) android.view.View.VISIBLE else android.view.View.GONE

                // Tachado si completada
                val textDecoration = if (task.status == TaskStatus.COMPLETED) {
                    android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    0
                }
                tvTitle.paintFlags = textDecoration

                // Click en la card
                root.setOnClickListener { onTaskClick(task) }
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
