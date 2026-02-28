package com.example.workoutlog.database.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.workoutlog.R
import com.example.workoutlog.models.Exercise

class ExercisesAdapter(
    private var exercisesWithSets: MutableList<Pair<Exercise, MutableList<Set>>>,
    private val onAddSetClick: (Int) -> Unit,
    private val onSetChanged: (Int, Int, Set) -> Unit  // (exerciseIndex, setIndex, set)
) : RecyclerView.Adapter<ExercisesAdapter.ExerciseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise_with_sets, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val (exercise, sets) = exercisesWithSets[position]
        holder.bind(exercise, sets, position)
    }

    override fun getItemCount() = exercisesWithSets.size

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

                // Слушатели изменений
                etReps.setOnFocusChangeListener { _, hasFocus ->
                    if (!hasFocus) {
                        val newReps = etReps.text.toString().toIntOrNull() ?: 0
                        if (newReps != set.reps) {
                            set.reps = newReps
                            onSetChanged(exerciseIndex, setIndex, set)
                        }
                    }
                }

                etWeight.setOnFocusChangeListener { _, hasFocus ->
                    if (!hasFocus) {
                        val newWeight = etWeight.text.toString().toDoubleOrNull() ?: 0.0
                        if (newWeight != set.weight) {
                            set.weight = newWeight
                            onSetChanged(exerciseIndex, setIndex, set)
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