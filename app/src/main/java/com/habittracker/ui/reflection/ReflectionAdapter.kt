package com.habittracker.ui.reflection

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
import com.habittracker.data.model.Reflection
import java.text.SimpleDateFormat
import java.util.*

class ReflectionAdapter(
    private var habits: List<Habit>,
    private val onReflectionLongClick: (Reflection) -> Unit
) : ListAdapter<Reflection, ReflectionAdapter.ReflectionViewHolder>(ReflectionDiffCallback()) {

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReflectionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reflection, parent, false)
        return ReflectionViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReflectionViewHolder, position: Int) {
        holder.bind(getItem(position), habits, onReflectionLongClick)
    }

    class ReflectionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val typeText: TextView = itemView.findViewById(R.id.reflectionTypeText)
        private val dateText: TextView = itemView.findViewById(R.id.reflectionDateText)
        private val habitNameText: TextView = itemView.findViewById(R.id.reflectionHabitName)
        private val reflectionText: TextView = itemView.findViewById(R.id.reflectionText)
        private val moodText: TextView = itemView.findViewById(R.id.reflectionMoodText)

        fun bind(reflection: Reflection, habits: List<Habit>, onLongClick: (Reflection) -> Unit) {
            // Set type and color
            if (reflection.reflectionType == "success") {
                typeText.text = "✅ Success"
                typeText.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                typeText.text = "⚠️ Challenge"
                typeText.setTextColor(Color.parseColor("#FF9800"))
            }

            // Format date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            dateText.text = dateFormat.format(Date(reflection.createdAt))

            // Find and display habit name
            val habit = habits.find { it.id == reflection.habitId }
            habitNameText.text = habit?.name ?: "Unknown Habit"

            // Display reflection text
            reflectionText.text = reflection.reflectionText

            // Display mood with emoji
            val moodEmoji = when (reflection.mood) {
                1 -> "😞"
                2 -> "😕"
                3 -> "😐"
                4 -> "🙂"
                5 -> "😊"
                else -> "😐"
            }
            moodText.text = "Mood: $moodEmoji"

            itemView.setOnLongClickListener {
                onLongClick(reflection)
                true
            }
        }
    }

    class ReflectionDiffCallback : DiffUtil.ItemCallback<Reflection>() {
        override fun areItemsTheSame(oldItem: Reflection, newItem: Reflection): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reflection, newItem: Reflection): Boolean {
            return oldItem == newItem
        }
    }
}
