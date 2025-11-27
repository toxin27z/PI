package com.example.pi3

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.pi3.models.Task

class AddTaskActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        db = DBHelper(this)
        userId = intent.getIntExtra("USER_ID", -1)

        val title = findViewById<EditText>(R.id.etTaskTitle)
        val desc = findViewById<EditText>(R.id.etTaskDescription)
        val spinner = findViewById<Spinner>(R.id.spinnerFrequency)
        val btnSave = findViewById<Button>(R.id.btnSaveTask)

        val frequencies = listOf("DIÁRIO", "SEMANAL", "MENSAL")

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            frequencies
        )

        btnSave.setOnClickListener {
            if (title.text.isBlank()) {
                Toast.makeText(this, "Digite um título!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mappedFrequency = when (spinner.selectedItem.toString()) {
                "DIÁRIO" -> "DAILY"
                "SEMANAL" -> "WEEKLY"
                else -> "MONTHLY"
            }

            val task = Task(
                id = 0,
                userId = userId,
                title = title.text.toString(),
                description = desc.text.toString(),
                frequency = mappedFrequency
            )

            if (db.insertTask(task)) {
                Toast.makeText(this, "Tarefa criada!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Erro ao criar tarefa!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
