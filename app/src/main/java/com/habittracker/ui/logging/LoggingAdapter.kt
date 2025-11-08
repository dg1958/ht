package com.habittracker.ui.logging

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habittracker.R
import com.habittracker.data.model.Habit

class LoggingAdapter(
    private val onLogClick: (Habit) -> Unit
) : ListAdapter<Habit, LoggingAdapter.LoggingViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoggingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_logging, parent, false)
        return LoggingViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoggingViewHolder, position: Int) {
        holder.bind(getItem(position), onLogClick)
    }

    class LoggingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.loggingHabitName)
        private val streakText: TextView = itemView.findViewById(R.id.loggingStreakText)
        private val pointsText: TextView = itemView.findViewById(R.id.loggingPointsText)
        private val logButton: Button = itemView.findViewById(R.id.logButton)
        private val colorIndicator: View = itemView.findViewById(R.id.loggingColorIndicator)

        fun bind(habit: Habit, onClick: (Habit) -> Unit) {
            nameText.text = habit.name
            streakText.text = "Current Streak: ${habit.streak} days"
            pointsText.text = "${habit.pointValue} points"

            try {
                colorIndicator.setBackgroundColor(Color.parseColor(habit.color))
            } catch (e: Exception) {
                colorIndicator.setBackgroundColor(Color.parseColor("#2196F3"))
            }

            logButton.setOnClickListener { onClick(habit) }
        }
    }

    class HabitDiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem == newItem
        }
    }
}
