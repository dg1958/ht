package com.habittracker.ui.habits

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.habittracker.R
import com.habittracker.data.model.Habit

class HabitAdapter(
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitLongClick: (Habit) -> Unit
) : ListAdapter<Habit, HabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position), onHabitClick, onHabitLongClick)
    }

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.habitNameText)
        private val descriptionText: TextView = itemView.findViewById(R.id.habitDescriptionText)
        private val streakText: TextView = itemView.findViewById(R.id.habitStreakText)
        private val pointsText: TextView = itemView.findViewById(R.id.habitPointsText)
        private val colorIndicator: View = itemView.findViewById(R.id.habitColorIndicator)

        fun bind(habit: Habit, onClick: (Habit) -> Unit, onLongClick: (Habit) -> Unit) {
            nameText.text = habit.name
            descriptionText.text = habit.description
            streakText.text = "🔥 ${habit.streak} days"
            pointsText.text = "⭐ ${habit.pointValue} pts"

            try {
                colorIndicator.setBackgroundColor(Color.parseColor(habit.color))
            } catch (e: Exception) {
                colorIndicator.setBackgroundColor(Color.parseColor("#2196F3"))
            }

            itemView.setOnClickListener { onClick(habit) }
            itemView.setOnLongClickListener {
                onLongClick(habit)
                true
            }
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
