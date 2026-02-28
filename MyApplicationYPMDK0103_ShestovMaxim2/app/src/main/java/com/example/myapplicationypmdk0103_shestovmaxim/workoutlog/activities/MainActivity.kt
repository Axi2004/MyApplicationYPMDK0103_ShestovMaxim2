package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.adapters.WorkoutsAdapter
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.database.WorkoutDbHelper
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Workout
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.utils.Constants
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.utils.DateUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.activities.AddEditWorkoutActivity
import com.example.myapplicationypmdk0103_shestovmaxim.R

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: WorkoutDbHelper
    private lateinit var adapter: WorkoutsAdapter
    private lateinit var rvWorkouts: RecyclerView
    private lateinit var calendarView: CalendarView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = WorkoutDbHelper(this)

        initViews()
        setupRecyclerView()
        setupListeners()

        // Загрузка тренировок на текущую дату
        val today = DateUtils.getCurrentDate()
        loadWorkoutsForDate(today)
    }

    private fun initViews() {
        rvWorkouts = findViewById(R.id.rvWorkouts)
        calendarView = findViewById(R.id.calendarView)
        fabAdd = findViewById(R.id.fabAdd)
    }

    private fun setupRecyclerView() {
        adapter = WorkoutsAdapter(emptyList())
        rvWorkouts.layoutManager = LinearLayoutManager(this)
        rvWorkouts.adapter = adapter

        // Обработка клика по карточке - редактирование
        adapter.setOnItemClickListener { workout ->
            val intent = Intent(this, AddEditWorkoutActivity::class.java)
            intent.putExtra(Constants.EXTRA_WORKOUT_ID, workout.id)
            startActivityForResult(intent, Constants.REQUEST_CODE_EDIT_WORKOUT)
        }

        // Обработка долгого клика - удаление с подтверждением
        adapter.setOnLongItemClickListener { workout ->
            showDeleteConfirmationDialog(workout)
            true
        }
    }

    private fun showDeleteConfirmationDialog(workout: Workout) {
        AlertDialog.Builder(this)
            .setTitle("Удаление тренировки")
            .setMessage("Вы уверены, что хотите удалить '${workout.name}'?")
            .setPositiveButton("Удалить") { _, _ ->
                deleteWorkout(workout.id)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun setupListeners() {
        // Обработка выбора даты в календаре
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            loadWorkoutsForDate(selectedDate)
        }

        // Обработка нажатия на FAB - создание новой тренировки
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditWorkoutActivity::class.java)
            // Передаем выбранную дату
            val selectedDate = getSelectedDateFromCalendar()
            intent.putExtra(Constants.EXTRA_SELECTED_DATE, selectedDate)
            startActivityForResult(intent, Constants.REQUEST_CODE_ADD_WORKOUT)
        }
    }

    private fun getSelectedDateFromCalendar(): String {
        // Получаем выбранную дату из CalendarView
        val dateInMillis = calendarView.date
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(dateInMillis))
    }

    private fun loadWorkoutsForDate(date: String) {
        val workouts = dbHelper.getWorkoutsByDate(date)
        adapter.updateWorkouts(workouts)

        if (workouts.isEmpty()) {
            Toast.makeText(this, "Нет тренировок на эту дату", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteWorkout(workoutId: Long) {
        val result = dbHelper.deleteWorkout(workoutId)
        if (result > 0) {
            Toast.makeText(this, "Тренировка удалена", Toast.LENGTH_SHORT).show()
            // Обновляем список
            val currentDate = getSelectedDateFromCalendar()
            loadWorkoutsForDate(currentDate)
        } else {
            Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            // Обновляем список после добавления или редактирования
            val currentDate = getSelectedDateFromCalendar()
            loadWorkoutsForDate(currentDate)
        }
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}