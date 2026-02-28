package com.example.workoutlog.database.activities

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.workoutlog.R
import com.example.workoutlog.adapters.ExercisesAdapter
import com.example.workoutlog.database.WorkoutDbHelper
import com.example.workoutlog.models.Exercise
import com.example.workoutlog.models.Workout
import com.example.workoutlog.utils.Constants

class AddEditWorkoutActivity : AppCompatActivity() {

    private lateinit var dbHelper: WorkoutDbHelper
    private lateinit var etWorkoutName: EditText
    private lateinit var rvExercises: RecyclerView
    private lateinit var btnAddExercise: Button
    private lateinit var btnSaveWorkout: Button

    private var exercisesWithSets = mutableListOf<Pair<Exercise, MutableList<Set>>>()
    private lateinit var adapter: ExercisesAdapter
    private var workoutId: Long = 0
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_workout)

        dbHelper = WorkoutDbHelper(this)

        initViews()
        getIntentData()
        setupRecyclerView()
        setupListeners()

        if (workoutId > 0) {
            // Режим редактирования - загружаем данные
            title = "Редактирование тренировки"
            loadWorkoutData()
        } else {
            title = "Новая тренировка"
        }
    }

    private fun initViews() {
        etWorkoutName = findViewById(R.id.etWorkoutName)
        rvExercises = findViewById(R.id.rvExercises)
        btnAddExercise = findViewById(R.id.btnAddExercise)
        btnSaveWorkout = findViewById(R.id.btnSaveWorkout)
    }

    private fun getIntentData() {
        workoutId = intent.getLongExtra(Constants.EXTRA_WORKOUT_ID, 0)
        selectedDate = intent.getStringExtra(Constants.EXTRA_SELECTED_DATE) ?: ""
    }

    private fun setupRecyclerView() {
        adapter = ExercisesAdapter(
            exercisesWithSets,
            { exerciseIndex -> addSetToExercise(exerciseIndex) },
            { exerciseIndex, setIndex, set ->
                // Обновляем подход в памяти (в БД сохраним при сохранении тренировки)
                exercisesWithSets[exerciseIndex].second[setIndex] = set
            }
        )
        rvExercises.layoutManager = LinearLayoutManager(this)
        rvExercises.adapter = adapter
    }

    private fun setupListeners() {
        btnAddExercise.setOnClickListener {
            showAddExerciseDialog()
        }

        btnSaveWorkout.setOnClickListener {
            saveWorkout()
        }
    }

    private fun showAddExerciseDialog() {
        val options = arrayOf("Выбрать из списка", "Создать новое")

        AlertDialog.Builder(this)
            .setTitle("Добавить упражнение")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showChooseExerciseDialog()
                    1 -> showCreateNewExerciseDialog()
                }
            }
            .show()
    }

    private fun showChooseExerciseDialog() {
        val exercises = dbHelper.getAllExercises()
        val exerciseNames = exercises.map { it.name }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Выберите упражнение")
            .setItems(exerciseNames) { _, which ->
                val selectedExercise = exercises[which]
                addExerciseToWorkout(selectedExercise)
            }
            .show()
    }

    private fun showCreateNewExerciseDialog() {
        val input = EditText(this)
        input.hint = "Название упражнения"

        AlertDialog.Builder(this)
            .setTitle("Новое упражнение")
            .setView(input)
            .setPositiveButton("Создать") { _, _ ->
                val exerciseName = input.text.toString().trim()
                if (exerciseName.isNotEmpty()) {
                    // Проверяем, есть ли уже такое упражнение
                    val existingExercises = dbHelper.getAllExercises()
                    val exists = existingExercises.any { it.name.equals(exerciseName, ignoreCase = true) }

                    if (exists) {
                        Toast.makeText(this, "Упражнение уже существует", Toast.LENGTH_SHORT).show()
                    } else {
                        // Создаем новое упражнение в БД
                        val exerciseId = dbHelper.insertExercise(exerciseName)
                        val newExercise = Exercise(exerciseId, exerciseName)
                        addExerciseToWorkout(newExercise)
                    }
                } else {
                    Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun addExerciseToWorkout(exercise: Exercise) {
        // Добавляем упражнение с пустым списком подходов
        exercisesWithSets.add(Pair(exercise, mutableListOf()))
        // Добавляем первый подход по умолчанию
        addSetToExercise(exercisesWithSets.size - 1)
        adapter.notifyItemInserted(exercisesWithSets.size - 1)
    }

    private fun addSetToExercise(exerciseIndex: Int) {
        val (exercise, sets) = exercisesWithSets[exerciseIndex]
        val newSet = Set(
            workoutId = workoutId,
            exerciseId = exercise.id,
            reps = 10,
            weight = 0.0,
            isCompleted = false
        )
        sets.add(newSet)
        adapter.notifyItemChanged(exerciseIndex)
    }

    private fun loadWorkoutData() {
        val workout = dbHelper.getWorkoutById(workoutId)
        if (workout != null) {
            etWorkoutName.setText(workout.name)
            selectedDate = workout.date

            // Загружаем подходы для этой тренировки
            val sets = dbHelper.getSetsForWorkout(workoutId)
            // Группируем подходы по упражнениям
            val setsByExercise = sets.groupBy { it.exerciseId }

            // Загружаем все упражнения
            val allExercises = dbHelper.getAllExercises().associateBy { it.id }

            setsByExercise.forEach { (exerciseId, exerciseSets) ->
                val exercise = allExercises[exerciseId]
                if (exercise != null) {
                    exercisesWithSets.add(Pair(exercise, exerciseSets.toMutableList()))
                }
            }

            adapter.notifyDataSetChanged()
        }
    }

    private fun saveWorkout() {
        val workoutName = etWorkoutName.text.toString().trim()

        if (workoutName.isEmpty()) {
            Toast.makeText(this, "Введите название тренировки", Toast.LENGTH_SHORT).show()
            return
        }

        if (exercisesWithSets.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы одно упражнение", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty()) {
            selectedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(java.util.Date())
        }

        val workout = Workout(
            id = workoutId,
            date = selectedDate,
            name = workoutName
        )

        if (workoutId > 0) {
            // Обновление существующей тренировки
            dbHelper.updateWorkout(workout)

            // Удаляем старые подходы и добавляем новые
            dbHelper.deleteSetsForWorkout(workoutId)

            exercisesWithSets.forEach { (exercise, sets) ->
                sets.forEach { set ->
                    val newSet = set.copy(workoutId = workoutId)
                    dbHelper.insertSet(newSet)
                }
            }

            Toast.makeText(this, "Тренировка обновлена", Toast.LENGTH_SHORT).show()
        } else {
            // Создание новой тренировки
            val newWorkoutId = dbHelper.insertWorkout(workout)

            exercisesWithSets.forEach { (exercise, sets) ->
                sets.forEach { set ->
                    val newSet = set.copy(workoutId = newWorkoutId)
                    dbHelper.insertSet(newSet)
                }
            }

            Toast.makeText(this, "Тренировка сохранена", Toast.LENGTH_SHORT).show()
        }

        setResult(RESULT_OK)
        finish()
    }
}