package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationypmdk0103_shestovmaxim.R
import com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models.Workout


class WorkoutsAdapter(
    private var workouts: List<Workout>
) : RecyclerView.Adapter<WorkoutsAdapter.WorkoutViewHolder>() {

    // Правильное объявление типов для слушателей
    private var onItemClickListener: ((Workout) -> Unit)? = null
    private var onLongItemClickListener: ((Workout) -> Boolean)? = null

    // Методы с правильной сигнатурой
    fun setOnItemClickListener(listener: (Workout) -> Unit) {
        onItemClickListener = listener
    }

    fun setOnLongItemClickListener(listener: (Workout) -> Boolean) {
        onLongItemClickListener = listener
    }

    fun updateWorkouts(newWorkouts: List<Workout>) {
        workouts = newWorkouts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)
        return WorkoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        val workout = workouts[position]
        holder.bind(workout)

        holder.itemView.setOnClickListener {
            onItemClickListener?.invoke(workout)  // передаем workout в listener
        }

        holder.itemView.setOnLongClickListener {
            onLongItemClickListener?.invoke(workout) == true  // передаем workout в listener
        }
    }

    override fun getItemCount() = workouts.size

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvWorkoutName)
        private val tvDate: TextView = itemView.findViewById(R.id.tvWorkoutDate)
        private val tvExerciseCount: TextView = itemView.findViewById(R.id.tvExerciseCount)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)

        fun bind(workout: Workout) {
            tvName.text = workout.name
            tvDate.text = workout.date
            // Здесь потом будут реальные данные из БД
            tvExerciseCount.text = "Упражнений: 0"
            progressBar.progress = 0
        }
    }
}