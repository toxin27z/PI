package com.example.pi3

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pi3.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: TaskAdapter

    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)
        userId = intent.getIntExtra("USER_ID", -1)

        setupTabs()
        setupRecycler()
        setupButtons()
        loadStats()

        //  Aplica o filtro inicial automaticamente
        filterTasks()
    }

    // ----------------------------------------------------------------------

    private fun setupTabs() {
        val tabs = binding.tabLayout
        tabs.addTab(tabs.newTab().setText("Diário"))
        tabs.addTab(tabs.newTab().setText("Semanal"))
        tabs.addTab(tabs.newTab().setText("Mensal"))

        tabs.addOnTabSelectedListener(object :
            com.google.android.material.tabs.TabLayout.OnTabSelectedListener {

            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                filterTasks()
            }

            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })
    }

    // ----------------------------------------------------------------------

    private fun setupButtons() {

        binding.fabAddTask.setOnClickListener {
            startActivity(
                Intent(this, AddTaskActivity::class.java)
                    .putExtra("USER_ID", userId)
            )
        }

        binding.btnAddTaskHeader.setOnClickListener {
            startActivity(
                Intent(this, AddTaskActivity::class.java)
                    .putExtra("USER_ID", userId)
            )
        }
    }

    // ----------------------------------------------------------------------

    private fun setupRecycler() {
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(
            tasks = db.getTasks(userId),

            onDoneClick = { task ->
                db.updateStreak(task.id)
                refreshTasks()   // ⭐ Atualiza lista + painel instantaneamente
            },

            onEditClick = { task ->
                startActivity(
                    Intent(this, EditTaskActivity::class.java)
                        .putExtra("TASK_ID", task.id)
                        .putExtra("USER_ID", userId)
                )
            },

            onDeleteClick = { task ->
                db.deleteTask(task.id)
                refreshTasks()
            }
        )

        binding.recyclerViewTasks.adapter = adapter
    }

    // ----------------------------------------------------------------------

    override fun onResume() {
        super.onResume()
        refreshTasks()
        loadStats()
    }

    // ----------------------------------------------------------------------

    private fun refreshTasks() {
        // ⭐ sempre reaplica o filtro ao atualizar a lista
        filterTasks()
        loadStats()
    }

    // ----------------------------------------------------------------------

    private fun filterTasks() {
        val tasks = db.getTasks(userId)
        val tab = binding.tabLayout.selectedTabPosition

        val filtered = when (tab) {
            0 -> tasks.filter { it.frequency.uppercase() == "DIÁRIO" || it.frequency.uppercase() == "DAILY" }
            1 -> tasks.filter { it.frequency.uppercase() == "SEMANAL" || it.frequency.uppercase() == "WEEKLY" }
            2 -> tasks.filter { it.frequency.uppercase() == "MENSAL" || it.frequency.uppercase() == "MONTHLY" }
            else -> tasks
        }

        adapter.updateData(filtered)
    }

    // ----------------------------------------------------------------------

    private fun loadStats() {
        val tasks = db.getTasks(userId)

        binding.tvTotalCompleted.text = tasks.count { it.currentStreak > 0 }.toString()
        binding.tvBestStreak.text = db.getUserBestStreak(userId).toString()
        binding.tvCurrentStreak.text = tasks.sumOf { it.currentStreak }.toString()
    }
}
