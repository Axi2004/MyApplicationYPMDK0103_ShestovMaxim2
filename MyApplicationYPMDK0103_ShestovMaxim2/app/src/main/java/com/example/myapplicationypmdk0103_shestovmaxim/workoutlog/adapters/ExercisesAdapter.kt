package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationypmdk0103_shestovmaxim.R
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Exercise
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.ExerciseSet
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Set

class ExercisesAdapter(
    private var exercises: List<Pair<Exercise, MutableList<Set>>>,
    private val onAddSetClick: (Int) -> Unit,
    private val onSetChanged: (Int, Int, Set) -> Unit
) : RecyclerView.Adapter<ExercisesAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise_with_sets, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val (exercise, sets) = exercises[position]
        holder.bind(exercise, sets, position)
    }

    override fun getItemCount() = exercises.size

    inner class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvExerciseName: TextView = itemView.findViewById(R.id.tvExerciseName)
        private val containerSets: LinearLayout = itemView.findViewById(R.id.containerSets)
        private val btnAddSet: Button = itemView.findViewById(R.id.btnAddSet)

        fun bind(exercise: Exercise, sets: MutableList<Set>, exerciseIndex: Int) {
            tvExerciseName.text = exercise.name
            containerSets.removeAllViews()

            // Отображаем все подходы
            sets.forEachIndexed { setIndex, set ->
                val setView = LayoutInflater.from(itemView.context)
                    .inflate(R.layout.item_set, containerSets, false)

                val etReps: EditText = setView.findViewById(R.id.etReps)
                val etWeight: EditText = setView.findViewById(R.id.etWeight)

                etReps.setText(set.reps.toString())
                etWeight.setText(set.weight.toString())

                // Слушатели изменений - создаем копию индексов для использования в лямбде
                val currentExerciseIndex = exerciseIndex
                val currentSetIndex = setIndex
                val currentSet = set

                etReps.setOnFocusChangeListener { _, hasFocus ->
                    if (!hasFocus) {
                        val newReps = etReps.text.toString().toIntOrNull() ?: 0
                        if (newReps != currentSet.reps) {
                            // Создаем новый объект Set с измененными значениями
                            val updatedSet = currentSet.copy(
                                reps = newReps,
                                weight = currentSet.weight,
                                isCompleted = currentSet.isCompleted
                            )
                            // Обновляем список через коллбек
                            onSetChanged(currentExerciseIndex, currentSetIndex, updatedSet)
                        }
                    }
                }

                etWeight.setOnFocusChangeListener { _, hasFocus ->
                    if (!hasFocus) {
                        val newWeight = etWeight.text.toString().toDoubleOrNull() ?: 0.0
                        if (newWeight != currentSet.weight) {
                            // Создаем новый объект Set с измененными значениями
                            val updatedSet = currentSet.copy(
                                reps = currentSet.reps,
                                weight = newWeight,
                                isCompleted = currentSet.isCompleted
                            )
                            // Обновляем список через коллбек
                            onSetChanged(currentExerciseIndex, currentSetIndex, updatedSet)
                        }
                    }
                }

                containerSets.addView(setView)
            }

            btnAddSet.setOnClickListener {
                onAddSetClick(exerciseIndex)
            }
        }
    }
}