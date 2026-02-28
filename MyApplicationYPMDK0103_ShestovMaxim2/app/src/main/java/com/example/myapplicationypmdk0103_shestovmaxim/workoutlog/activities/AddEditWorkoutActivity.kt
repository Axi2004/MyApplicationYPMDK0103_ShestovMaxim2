package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.activities

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationypmdk0103_shestovmaxim.R
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.adapters.ExercisesAdapter
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.database.WorkoutDbHelper
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Exercise
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Set  // Импортируем Set, а не ExerciseSet
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Workout
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.utils.Constants
import java.text.SimpleDateFormat
import java.util.*

class AddEditWorkoutActivity : AppCompatActivity() {

    private lateinit var dbHelper: WorkoutDbHelper
    private lateinit var etWorkoutName: EditText
    private lateinit var rvExercises: RecyclerView
    private lateinit var btnAddExercise: Button
    private lateinit var btnSaveWorkout: Button

    // Используем Set вместо ExerciseSet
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
            exercises = exercisesWithSets,
            onAddSetClick = { exerciseIndex: Int ->
                addSetToExercise(exerciseIndex)
            },
            onSetChanged = { exerciseIndex: Int, setIndex: Int, set: Set ->  // используем Set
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
        val exercises: List<Exercise> = dbHelper.getAllExercises()

        val exerciseNames = arrayOfNulls<String>(exercises.size)
        for (i in exercises.indices) {
            val exercise: Exercise = exercises[i]
            exerciseNames[i] = exercise.name
        }

        val finalNames = exerciseNames.filterNotNull().toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Выберите упражнение")
            .setItems(finalNames) { _, which ->
                val selectedExercise: Exercise = exercises[which]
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
                    val existingExercises: List<Exercise> = dbHelper.getAllExercises()

                    var exists = false
                    for (i in existingExercises.indices) {
                        val exercise: Exercise = existingExercises[i]
                        if (exercise.name.equals(exerciseName, ignoreCase = true)) {
                            exists = true
                            break
                        }
                    }

                    if (exists) {
                        Toast.makeText(this, "Упражнение уже существует", Toast.LENGTH_SHORT).show()
                    } else {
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
        exercisesWithSets.add(Pair(exercise, mutableListOf()))
        addSetToExercise(exercisesWithSets.size - 1)
        adapter.notifyItemInserted(exercisesWithSets.size - 1)
    }

    private fun addSetToExercise(exerciseIndex: Int) {
        val currentPair: Pair<Exercise, MutableList<Set>> = exercisesWithSets[exerciseIndex]
        val exercise: Exercise = currentPair.first
        val sets: MutableList<Set> = currentPair.second

        // Создаем новый Set с правильными параметрами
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
        val workout: Workout? = dbHelper.getWorkoutById(workoutId)
        if (workout != null) {
            val workoutName: String = workout.name
            val workoutDate: String = workout.date

            etWorkoutName.setText(workoutName)
            selectedDate = workoutDate

            // Получаем списки данных
            val setsList: List<Set> = dbHelper.getSetsForWorkout(workoutId)
            val exercisesList: List<Exercise> = dbHelper.getAllExercises()

            // Создаем Map упражнений вручную
            val exercisesMap = mutableMapOf<Long, Exercise>()
            for (exercise in exercisesList) {
                exercisesMap[exercise.id] = exercise
            }

            // Очищаем текущий список
            exercisesWithSets.clear()

            // Группируем подходы по упражнениям
            val tempMap = mutableMapOf<Long, MutableList<Set>>()
            for (set in setsList) {
                val exerciseId = set.exerciseId
                if (!tempMap.containsKey(exerciseId)) {
                    tempMap[exerciseId] = mutableListOf()
                }
                tempMap[exerciseId]?.add(set)
            }

            // Создаем финальные пары
            for ((exerciseId, sets) in tempMap) {
                val exercise = exercisesMap[exerciseId]
                if (exercise != null) {
                    exercisesWithSets.add(Pair(exercise, sets))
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
            selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Date())
        }

        val workout = Workout(
            id = workoutId,
            date = selectedDate,
            name = workoutName
        )

        if (workoutId > 0) {
            // Обновление существующей тренировки
            dbHelper.updateWorkout(workout)
            dbHelper.deleteSetsForWorkout(workoutId)

            exercisesWithSets.forEach { pair ->
                val sets = pair.second
                sets.forEach { set ->
                    val newSet = set.copy(workoutId = workoutId)
                    dbHelper.insertSet(newSet)
                }
            }

            Toast.makeText(this, "Тренировка обновлена", Toast.LENGTH_SHORT).show()
        } else {
            // Создание новой тренировки
            val newWorkoutId = dbHelper.insertWorkout(workout)

            exercisesWithSets.forEach { pair ->
                val sets = pair.second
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