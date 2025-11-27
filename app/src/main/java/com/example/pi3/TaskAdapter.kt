package com.example.pi3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.pi3.models.Task

class TaskAdapter(
    private var tasks: List<Task>,
    private val onDoneClick: (Task) -> Unit,
    private val onEditClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardTask: CardView = itemView.findViewById(R.id.cardTask)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val tvBadge: TextView = itemView.findViewById(R.id.tvTaskBadge)

        val btnDone: ImageButton = itemView.findViewById(R.id.btnTaskDone)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnTaskEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnTaskDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        // --- TÍTULO / DESCRIÇÃO ---
        holder.tvTitle.text = task.title
        holder.tvDescription.text =
            task.description?.ifEmpty { "Sem descrição" } ?: "Sem descrição"

        // --- BADGE (Frequência) ---
        holder.tvBadge.text = task.frequency.uppercase()

        when (task.frequency.lowercase()) {
            "diário", "daily" -> holder.tvBadge.setBackgroundResource(R.drawable.badge_daily)
            "semanal", "weekly" -> holder.tvBadge.setBackgroundResource(R.drawable.badge_weekly)
            "mensal", "monthly" -> holder.tvBadge.setBackgroundResource(R.drawable.badge_monthly)
            else -> holder.tvBadge.setBackgroundResource(R.drawable.badge_daily)
        }

        // --- AÇÕES ---
        holder.btnDone.setOnClickListener { onDoneClick(task) }
        holder.btnEdit.setOnClickListener { onEditClick(task) }
        holder.btnDelete.setOnClickListener { onDeleteClick(task) }
    }

    override fun getItemCount(): Int = tasks.size

    // --- ATUALIZAR LISTA ---
    fun updateData(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }
}
