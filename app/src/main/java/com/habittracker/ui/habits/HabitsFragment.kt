package com.habittracker.ui.habits

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.habittracker.R
import com.habittracker.data.model.Habit
import com.habittracker.viewmodel.HabitViewModel

class HabitsFragment : Fragment() {

    private val viewModel: HabitViewModel by viewModels()
    private lateinit var adapter: HabitAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyTextView: TextView

    private val habitColors = listOf(
        "#F44336", "#E91E63", "#9C27B0", "#2196F3", "#00BCD4",
        "#009688", "#4CAF50", "#CDDC39", "#FFEB3B", "#FF9800"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.habitsRecyclerView)
        emptyTextView = view.findViewById(R.id.emptyTextView)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddHabit)

        // Set up RecyclerView
        adapter = HabitAdapter(
            onHabitClick = { habit -> showEditHabitDialog(habit) },
            onHabitLongClick = { habit -> showDeleteDialog(habit) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observe habits
        viewModel.allActiveHabits.observe(viewLifecycleOwner) { habits ->
            adapter.submitList(habits)
            if (habits.isEmpty()) {
                emptyTextView.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyTextView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        // FAB click
        fab.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        setupHabitDialog(dialogView, null)
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        setupHabitDialog(dialogView, habit)
    }

    private fun setupHabitDialog(dialogView: View, existingHabit: Habit?) {
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.habitNameInput)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.habitDescriptionInput)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.categorySpinner)
        val frequencySpinner = dialogView.findViewById<Spinner>(R.id.frequencySpinner)
        val pointValueInput = dialogView.findViewById<TextInputEditText>(R.id.pointValueInput)
        val targetDaysInput = dialogView.findViewById<TextInputEditText>(R.id.targetDaysInput)
        val colorPickerLayout = dialogView.findViewById<LinearLayout>(R.id.colorPickerLayout)

        // Set up spinners
        val categories = listOf("Health", "Productivity", "Personal", "Social", "Learning", "Finance")
        val frequencies = listOf("daily", "weekly", "monthly")

        categorySpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        frequencySpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, frequencies)

        // Set up color picker
        var selectedColor = habitColors[0]
        habitColors.forEach { color ->
            val colorView = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(80, 80).apply {
                    marginEnd = 16
                }
                setBackgroundColor(Color.parseColor(color))
                setOnClickListener {
                    selectedColor = color
                    // Visual feedback could be added here
                }
            }
            colorPickerLayout.addView(colorView)
        }

        // Populate fields if editing
        existingHabit?.let { habit ->
            nameInput.setText(habit.name)
            descriptionInput.setText(habit.description)
            categorySpinner.setSelection(categories.indexOf(habit.category))
            frequencySpinner.setSelection(frequencies.indexOf(habit.frequency))
            pointValueInput.setText(habit.pointValue.toString())
            targetDaysInput.setText(habit.targetDays.toString())
            selectedColor = habit.color
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (existingHabit == null) "Add Habit" else "Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val habit = Habit(
                    id = existingHabit?.id ?: 0,
                    name = nameInput.text.toString(),
                    description = descriptionInput.text.toString(),
                    frequency = frequencySpinner.selectedItem.toString(),
                    category = categorySpinner.selectedItem.toString(),
                    pointValue = pointValueInput.text.toString().toIntOrNull() ?: 10,
                    targetDays = targetDaysInput.text.toString().toIntOrNull() ?: 30,
                    color = selectedColor,
                    streak = existingHabit?.streak ?: 0,
                    bestStreak = existingHabit?.bestStreak ?: 0
                )

                if (existingHabit == null) {
                    viewModel.insertHabit(habit)
                } else {
                    viewModel.updateHabit(habit)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun showDeleteDialog(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete ${habit.name}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteHabit(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
