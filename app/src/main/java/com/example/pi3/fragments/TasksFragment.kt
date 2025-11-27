package com.example.pi3.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pi3.DBHelper
import com.example.pi3.EditTaskActivity
import com.example.pi3.TaskAdapter
import com.example.pi3.databinding.FragmentTasksBinding

class TasksFragment : Fragment() {

 private lateinit var bind: FragmentTasksBinding
 private lateinit var db: DBHelper
 private var userId: Int = -1

 override fun onCreateView(
  inflater: LayoutInflater,
  container: ViewGroup?,
  savedInstanceState: Bundle?
 ): View {

  bind = FragmentTasksBinding.inflate(inflater, container, false)
  db = DBHelper(requireContext())

  userId = activity?.intent?.getIntExtra("USER_ID", -1) ?: -1

  setupRecycler()

  return bind.root
 }

 private fun setupRecycler() {
  val tasksList = db.getTasks(userId)

  bind.recyclerTasks.layoutManager = LinearLayoutManager(requireContext())

  bind.recyclerTasks.adapter = TaskAdapter(
   tasks = tasksList,

   onDoneClick = { task ->
    db.updateStreak(task.id)
    refreshRecycler()
   },

   onEditClick = { task ->
    val intent = Intent(requireContext(), EditTaskActivity::class.java)
    intent.putExtra("TASK_ID", task.id)
    startActivity(intent)
   },

   onDeleteClick = { task ->
    db.deleteTask(task.id)
    refreshRecycler()
   }
  )
 }

 private fun refreshRecycler() {
  val updatedList = db.getTasks(userId)
  (bind.recyclerTasks.adapter as TaskAdapter).updateData(updatedList)
 }
}
