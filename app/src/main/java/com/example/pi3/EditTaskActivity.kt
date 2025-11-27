package com.example.pi3

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.pi3.models.Task

class EditTaskActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private var taskId = -1
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_task)

        db = DBHelper(this)

        taskId = intent.getIntExtra("TASK_ID", -1)
        userId = intent.getIntExtra("USER_ID", -1)

        val etTitle = findViewById<EditText>(R.id.etEditTaskTitle)
        val etDesc = findViewById<EditText>(R.id.etEditTaskDescription)
        val spinner = findViewById<Spinner>(R.id.spinnerEditFrequency)
        val btnSave = findViewById<Button>(R.id.btnSaveEdits)

        val frequencies = listOf("DIÁRIO", "SEMANAL", "MENSAL")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, frequencies)

        val task = db.getTaskById(taskId)

        if (task != null) {
            etTitle.setText(task.title)
            etDesc.setText(task.description ?: "")

            val pos = when (task.frequency) {
                "DAILY" -> 0
                "WEEKLY" -> 1
                else -> 2
            }
            spinner.setSelection(pos)
        }

        btnSave.setOnClickListener {
            if (etTitle.text.isBlank()) {
                Toast.makeText(this, "Digite um título!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mappedFreq = when (spinner.selectedItem.toString()) {
                "DIÁRIO" -> "DAILY"
                "SEMANAL" -> "WEEKLY"
                else -> "MONTHLY"
            }

            val updated = Task(
                id = taskId,
                userId = userId,
                title = etTitle.text.toString(),
                description = etDesc.text.toString(),
                frequency = mappedFreq,
                currentStreak = task?.currentStreak ?: 0,
                bestStreak = task?.bestStreak ?: 0,
                lastCompletedDate = task?.lastCompletedDate
            )

            if (db.updateTask(updated)) {
                Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Erro ao salvar!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
