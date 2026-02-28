package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Exercise
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Workout
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Set
import java.text.SimpleDateFormat
import java.util.*

class WorkoutDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "workout.db"
        private const val DATABASE_VERSION = 1

        // Имена таблиц
        const val TABLE_WORKOUTS = "workouts"
        const val TABLE_EXERCISES = "exercises"
        const val TABLE_SETS = "sets"
        

        // Общие колонки
        const val COLUMN_ID = "_id"

        // Колонки таблицы workouts
        const val COLUMN_DATE = "date"
        const val COLUMN_WORKOUT_NAME = "name"

        // Колонки таблицы exercises
        const val COLUMN_EXERCISE_NAME = "name"
        const val COLUMN_CATEGORY = "category"

        // Колонки таблицы sets
        const val COLUMN_WORKOUT_ID = "workout_id"
        const val COLUMN_EXERCISE_ID = "exercise_id"
        const val COLUMN_REPS = "reps"
        const val COLUMN_WEIGHT = "weight"
        const val COLUMN_IS_COMPLETED = "is_completed"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Создание таблицы workouts
        val createWorkoutsTable = """
            CREATE TABLE $TABLE_WORKOUTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_WORKOUT_NAME TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createWorkoutsTable)

        // Создание таблицы exercises
        val createExercisesTable = """
            CREATE TABLE $TABLE_EXERCISES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_EXERCISE_NAME TEXT NOT NULL UNIQUE,
                $COLUMN_CATEGORY TEXT
            )
        """.trimIndent()
        db.execSQL(createExercisesTable)

        // Создание таблицы sets
        val createSetsTable = """
            CREATE TABLE $TABLE_SETS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORKOUT_ID INTEGER NOT NULL,
                $COLUMN_EXERCISE_ID INTEGER NOT NULL,
                $COLUMN_REPS INTEGER NOT NULL,
                $COLUMN_WEIGHT REAL NOT NULL,
                $COLUMN_IS_COMPLETED INTEGER DEFAULT 0,
                FOREIGN KEY ($COLUMN_WORKOUT_ID) 
                    REFERENCES $TABLE_WORKOUTS($COLUMN_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COLUMN_EXERCISE_ID) 
                    REFERENCES $TABLE_EXERCISES($COLUMN_ID)
            )
        """.trimIndent()
        db.execSQL(createSetsTable)

        // Создание индексов для ускорения запросов
        db.execSQL("CREATE INDEX idx_sets_workout_id ON $TABLE_SETS($COLUMN_WORKOUT_ID)")
        db.execSQL("CREATE INDEX idx_workouts_date ON $TABLE_WORKOUTS($COLUMN_DATE)")

        // Добавление тестовых данных
        insertTestData(db)
    }

    private fun insertTestData(db: SQLiteDatabase) {
        // Добавление тестовых упражнений
        val exercises = listOf(
            "Жим лежа" to "Грудь",
            "Приседания" to "Ноги",
            "Тяга штанги" to "Спина",
            "Подтягивания" to "Спина",
            "Жим гантелей" to "Плечи"
        )

        exercises.forEach { (name, category) ->
            val values = ContentValues().apply {
                put(COLUMN_EXERCISE_NAME, name)
                put(COLUMN_CATEGORY, category)
            }
            db.insert(TABLE_EXERCISES, null, values)
        }

        // Добавление тестовой тренировки на сегодня
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val workoutValues = ContentValues().apply {
            put(COLUMN_DATE, today)
            put(COLUMN_WORKOUT_NAME, "Тестовая тренировка")
        }
        val workoutId = db.insert(TABLE_WORKOUTS, null, workoutValues)

        // Добавление подходов для тестовой тренировки
        if (workoutId > 0) {
            // Жим лежа - 3 подхода
            addTestSet(db, workoutId, 1, 10, 60.0)  // exercise_id = 1 (Жим лежа)
            addTestSet(db, workoutId, 1, 8, 70.0)
            addTestSet(db, workoutId, 1, 6, 80.0)

            // Приседания - 3 подхода
            addTestSet(db, workoutId, 2, 12, 80.0)  // exercise_id = 2 (Приседания)
            addTestSet(db, workoutId, 2, 10, 90.0)
            addTestSet(db, workoutId, 2, 8, 100.0)
        }
    }

    private fun addTestSet(db: SQLiteDatabase, workoutId: Long, exerciseId: Long, reps: Int, weight: Double) {
        val values = ContentValues().apply {
            put(COLUMN_WORKOUT_ID, workoutId)
            put(COLUMN_EXERCISE_ID, exerciseId)
            put(COLUMN_REPS, reps)
            put(COLUMN_WEIGHT, weight)
        }
        db.insert(TABLE_SETS, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SETS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXERCISES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORKOUTS")
        onCreate(db)
    }

    // ============ МЕТОДЫ ДЛЯ РАБОТЫ С ТРЕНИРОВКАМИ ============

    fun insertWorkout(workout: Workout): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DATE, workout.date)
            put(COLUMN_WORKOUT_NAME, workout.name)
        }
        return db.insert(TABLE_WORKOUTS, null, values)
    }

    fun updateWorkout(workout: Workout): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DATE, workout.date)
            put(COLUMN_WORKOUT_NAME, workout.name)
        }
        return db.update(TABLE_WORKOUTS, values, "$COLUMN_ID = ?", arrayOf(workout.id.toString()))
    }

    fun deleteWorkout(workoutId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_WORKOUTS, "$COLUMN_ID = ?", arrayOf(workoutId.toString()))
    }

    fun getWorkoutsByDate(date: String): List<Workout> {
        val workouts = mutableListOf<Workout>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_WORKOUTS,
            null,
            "$COLUMN_DATE = ?",
            arrayOf(date),
            null,
            null,
            "$COLUMN_ID DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val workout = Workout(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    date = it.getString(it.getColumnIndexOrThrow(COLUMN_DATE)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_WORKOUT_NAME))
                )
                workouts.add(workout)
            }
        }
        return workouts
    }

    fun getWorkoutById(workoutId: Long): Workout? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_WORKOUTS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(workoutId.toString()),
            null,
            null,
            null
        )

        return cursor.use {
            if (it.moveToFirst()) {
                Workout(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    date = it.getString(it.getColumnIndexOrThrow(COLUMN_DATE)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_WORKOUT_NAME))  // проверьте название колонки
                )
            } else {
                null
            }
        }
    }

    // ============ МЕТОДЫ ДЛЯ РАБОТЫ С УПРАЖНЕНИЯМИ ============

    fun getAllExercises(): List<Exercise> {
        val exercises = mutableListOf<Exercise>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_EXERCISES,
            null,
            null,
            null,
            null,
            null,
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val exercise = Exercise(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(COLUMN_EXERCISE_NAME)),
                    category = it.getString(it.getColumnIndexOrThrow(COLUMN_CATEGORY))
                )
                exercises.add(exercise)
            }
        }
        return exercises
    }

    fun insertExercise(name: String, category: String? = null): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_EXERCISE_NAME, name)
            put(COLUMN_CATEGORY, category)
        }
        return db.insert(TABLE_EXERCISES, null, values)
    }

    // ============ МЕТОДЫ ДЛЯ РАБОТЫ С ПОДХОДАМИ ============

    fun insertSet(set: Set): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_WORKOUT_ID, set.workoutId)
            put(COLUMN_EXERCISE_ID, set.exerciseId)
            put(COLUMN_REPS, set.reps)
            put(COLUMN_WEIGHT, set.weight)
            put(COLUMN_IS_COMPLETED, if (set.isCompleted) 1 else 0)
        }
        return db.insert(TABLE_SETS, null, values)
    }

    fun updateSet(set: Set): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_REPS, set.reps)
            put(COLUMN_WEIGHT, set.weight)
            put(COLUMN_IS_COMPLETED, if (set.isCompleted) 1 else 0)
        }
        return db.update(TABLE_SETS, values, "$COLUMN_ID = ?", arrayOf(set.id.toString()))
    }

    fun deleteSetsForWorkout(workoutId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_SETS, "$COLUMN_WORKOUT_ID = ?", arrayOf(workoutId.toString()))
    }

    fun getSetsForWorkout(workoutId: Long): List<Set> {
        val sets = mutableListOf<Set>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SETS,
            null,
            "$COLUMN_WORKOUT_ID = ?",
            arrayOf(workoutId.toString()),
            null,
            null,
            "$COLUMN_ID"
        )

        cursor.use {
            while (it.moveToNext()) {
                val set = Set(
                    id = it.getLong(it.getColumnIndexOrThrow(COLUMN_ID)),
                    workoutId = it.getLong(it.getColumnIndexOrThrow(COLUMN_WORKOUT_ID)),
                    exerciseId = it.getLong(it.getColumnIndexOrThrow(COLUMN_EXERCISE_ID)),
                    reps = it.getInt(it.getColumnIndexOrThrow(COLUMN_REPS)),
                    weight = it.getDouble(it.getColumnIndexOrThrow(COLUMN_WEIGHT)),
                    isCompleted = it.getInt(it.getColumnIndexOrThrow(COLUMN_IS_COMPLETED)) == 1
                )
                sets.add(set)
            }
        }
        return sets
    }

    fun updateSetCompleted(setId: Long, isCompleted: Boolean): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_IS_COMPLETED, if (isCompleted) 1 else 0)
        }
        return db.update(TABLE_SETS, values, "$COLUMN_ID = ?", arrayOf(setId.toString()))
    }

    // ============ МЕТОДЫ ДЛЯ СТАТИСТИКИ ============

    fun getTotalWeightForPeriod(startDate: String, endDate: String): Double {
        val db = readableDatabase
        val query = """
            SELECT SUM(s.$COLUMN_WEIGHT * s.$COLUMN_REPS) as total
            FROM $TABLE_SETS s
            JOIN $TABLE_WORKOUTS w ON s.$COLUMN_WORKOUT_ID = w.$COLUMN_ID
            WHERE w.$COLUMN_DATE BETWEEN ? AND ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(startDate, endDate))
        var total = 0.0

        cursor.use {
            if (it.moveToFirst()) {
                total = it.getDouble(0)
            }
        }
        return total
    }

    fun getWorkoutCountForPeriod(startDate: String, endDate: String): Int {
        val db = readableDatabase
        val query = """
            SELECT COUNT(*) as count
            FROM $TABLE_WORKOUTS
            WHERE $COLUMN_DATE BETWEEN ? AND ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(startDate, endDate))
        var count = 0

        cursor.use {
            if (it.moveToFirst()) {
                count = it.getInt(0)
            }
        }
        return count
    }

    fun getExerciseProgress(exerciseId: Long): List<Pair<String, Double>> {
        val progress = mutableListOf<Pair<String, Double>>()
        val db = readableDatabase
        val query = """
            SELECT w.$COLUMN_DATE, AVG(s.$COLUMN_WEIGHT) as avg_weight
            FROM $TABLE_SETS s
            JOIN $TABLE_WORKOUTS w ON s.$COLUMN_WORKOUT_ID = w.$COLUMN_ID
            WHERE s.$COLUMN_EXERCISE_ID = ?
            GROUP BY w.$COLUMN_DATE
            ORDER BY w.$COLUMN_DATE
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(exerciseId.toString()))

        cursor.use {
            while (it.moveToNext()) {
                val date = it.getString(0)
                val avgWeight = it.getDouble(1)
                progress.add(Pair(date, avgWeight))
            }
        }
        return progress
    }
}