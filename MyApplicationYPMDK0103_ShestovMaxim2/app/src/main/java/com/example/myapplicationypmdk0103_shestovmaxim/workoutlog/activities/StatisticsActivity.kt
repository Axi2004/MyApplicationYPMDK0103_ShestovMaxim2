package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.activities

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.example.myapplicationypmdk0103_shestovmaxim.R
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.database.WorkoutDbHelper
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Exercise

class StatisticsActivity : AppCompatActivity() {

    private lateinit var dbHelper: WorkoutDbHelper
    private lateinit var radioGroup: RadioGroup
    private lateinit var tvTotalWeight: TextView
    private lateinit var tvWorkoutCount: TextView
    private lateinit var chart: LineChart
    private lateinit var spinnerExercise: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        dbHelper = WorkoutDbHelper(this)

        initViews()
        setupListeners()
        setupActionBar()

        // Загрузка статистики за текущую неделю по умолчанию
        loadStatistics("week")
    }

    private fun initViews() {
        radioGroup = findViewById(R.id.radioGroup)
        tvTotalWeight = findViewById(R.id.tvTotalWeight)
        tvWorkoutCount = findViewById(R.id.tvWorkoutCount)
        chart = findViewById(R.id.chart)
        spinnerExercise = findViewById(R.id.spinnerExercise)

        // Настройка графика
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.setPinchZoom(true)
    }

    private fun setupActionBar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Статистика"
    }

    private fun setupListeners() {
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbWeek -> loadStatistics("week")
                R.id.rbMonth -> loadStatistics("month")
            }
        }

        // Загрузка списка упражнений для спиннера
        loadExercisesForSpinner()
    }

    private fun loadStatistics(period: String) {
        val calendar = java.util.Calendar.getInstance()
        val endDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(calendar.time)

        val startDate = when (period) {
            "week" -> {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -7)
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(calendar.time)
            }
            "month" -> {
                calendar.add(java.util.Calendar.MONTH, -1)
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(calendar.time)
            }
            else -> endDate
        }

        // Получение статистики из БД
        val totalWeight = dbHelper.getTotalWeightForPeriod(startDate, endDate)
        val workoutCount = dbHelper.getWorkoutCountForPeriod(startDate, endDate)

        tvTotalWeight.text = "Общий вес: %.1f кг".format(totalWeight)
        tvWorkoutCount.text = "Тренировок: $workoutCount"
    }

    private fun loadExercisesForSpinner() {
        val exercises: List<Exercise> = dbHelper.getAllExercises()  // Явно указываем тип

        // Явно указываем тип в лямбде
        val exerciseNames = exercises.map { exercise: Exercise -> exercise.name }.toList()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, exerciseNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerExercise.adapter = adapter

        spinnerExercise.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                val exerciseId = exercises[position].id
                loadProgressChart(exerciseId)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    private fun loadProgressChart(exerciseId: Long) {
        // Получение данных прогресса для конкретного упражнения
        val progressData = dbHelper.getExerciseProgress(exerciseId)

        if (progressData.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        val entries = java.util.ArrayList<Entry>()
        progressData.forEachIndexed { index, (date, weight) ->
            entries.add(Entry(index.toFloat(), weight.toFloat()))
        }

        val dataSet = LineDataSet(entries, "Прогресс")
        dataSet.color = Color.BLUE
        dataSet.valueTextColor = Color.BLACK
        dataSet.lineWidth = 2f
        dataSet.circleRadius = 4f
        dataSet.setCircleColor(Color.BLUE)

        val lineData = LineData(dataSet)
        chart.data = lineData
        chart.invalidate() // обновление графика
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}