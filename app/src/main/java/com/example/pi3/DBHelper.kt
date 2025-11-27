package com.example.pi3

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.pi3.models.Task
import com.example.pi3.models.User
import java.time.LocalDate

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "routine_app.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL
            );
        """)

        db.execSQL("""
            CREATE TABLE tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT,
                frequency TEXT NOT NULL,
                current_streak INTEGER DEFAULT 0,
                best_streak INTEGER DEFAULT 0,
                last_completed_date TEXT,
                FOREIGN KEY(user_id) REFERENCES users(id)
            );
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        db.execSQL("DROP TABLE IF EXISTS tasks")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    // -----------------------------
    //   USUÁRIOS
    // -----------------------------
    fun registerUser(name: String, email: String, password: String): Boolean {
        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
            put("password", password)
        }
        val db = writableDatabase
        return db.insert("users", null, values) != -1L
    }

    fun login(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM users WHERE email = ? AND password = ?",
            arrayOf(email, password)
        )

        var user: User? = null

        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(0),
                name = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
        }

        cursor.close()
        return user
    }

    // -----------------------------
    //   TASKS
    // -----------------------------
    fun insertTask(task: Task): Boolean {
        val values = ContentValues().apply {
            put("user_id", task.userId)
            put("title", task.title)
            put("description", task.description)
            put("frequency", task.frequency)
        }

        val db = writableDatabase
        return db.insert("tasks", null, values) != -1L
    }

    fun getTasks(userId: Int): List<Task> {
        val list = mutableListOf<Task>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM tasks WHERE user_id = ?",
            arrayOf(userId.toString())
        )

        while (cursor.moveToNext()) {
            list.add(
                Task(
                    id = cursor.getInt(0),
                    userId = cursor.getInt(1),
                    title = cursor.getString(2),
                    description = cursor.getString(3),
                    frequency = cursor.getString(4),
                    currentStreak = cursor.getInt(5),
                    bestStreak = cursor.getInt(6),
                    lastCompletedDate = cursor.getString(7)
                )
            )
        }

        cursor.close()
        return list
    }

    fun getTaskById(id: Int): Task? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM tasks WHERE id = ?",
            arrayOf(id.toString())
        )

        var task: Task? = null

        if (cursor.moveToFirst()) {
            task = Task(
                id = cursor.getInt(0),
                userId = cursor.getInt(1),
                title = cursor.getString(2),
                description = cursor.getString(3),
                frequency = cursor.getString(4),
                currentStreak = cursor.getInt(5),
                bestStreak = cursor.getInt(6),
                lastCompletedDate = cursor.getString(7)
            )
        }

        cursor.close()
        return task
    }

    fun updateTask(task: Task): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("title", task.title)
            put("description", task.description)
            put("frequency", task.frequency)
        }

        val rows = db.update(
            "tasks",
            values,
            "id = ?",
            arrayOf(task.id.toString())
        )

        return rows > 0
    }

    fun deleteTask(taskId: Int): Boolean {
        val db = writableDatabase
        val rows = db.delete("tasks", "id = ?", arrayOf(taskId.toString()))
        return rows > 0
    }

    // -----------------------------
    //   STREAK
    // -----------------------------
    fun updateStreak(taskId: Int) {
        val task = getTaskById(taskId) ?: return
        checkAndResetStreak(task)

        val today = LocalDate.now().toString()
        val db = writableDatabase

        db.execSQL("""
            UPDATE tasks
            SET current_streak = current_streak + 1,
                best_streak = MAX(best_streak, current_streak + 1),
                last_completed_date = ?
            WHERE id = ?
        """, arrayOf(today, taskId.toString()))
    }

    fun checkAndResetStreak(task: Task) {
        val today = LocalDate.now()

        if (task.lastCompletedDate.isNullOrEmpty()) return

        val last = LocalDate.parse(task.lastCompletedDate)

        val shouldReset = when (task.frequency.uppercase()) {
            "DIÁRIO", "DAILY" -> last != today.minusDays(1)
            "SEMANAL", "WEEKLY" -> last.isBefore(today.minusWeeks(1))
            "MENSAL", "MONTHLY" -> last.monthValue != today.monthValue
            else -> false
        }

        if (shouldReset) {
            val db = writableDatabase
            db.execSQL("""
                UPDATE tasks
                SET current_streak = 0
                WHERE id = ?
            """, arrayOf(task.id.toString()))
        }
    }

    fun getUserBestStreak(userId: Int): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT MAX(best_streak) FROM tasks WHERE user_id = ?",
            arrayOf(userId.toString())
        )

        var result = 0
        if (cursor.moveToFirst()) {
            result = cursor.getInt(0)
        }

        cursor.close()
        return result
    }
}
