package com.habittracker.ui.logging

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.habittracker.R
import com.habittracker.data.model.Habit
import com.habittracker.viewmodel.HabitViewModel

class LoggingFragment : Fragment() {

    private val viewModel: HabitViewModel by viewModels()
    private lateinit var adapter: LoggingAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_logging, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.loggingRecyclerView)

        // Set up RecyclerView
        adapter = LoggingAdapter { habit ->
            showLogCompletionDialog(habit)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observe habits
        viewModel.allActiveHabits.observe(viewLifecycleOwner) { habits ->
            adapter.submitList(habits)
        }
    }

    private fun showLogCompletionDialog(habit: Habit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_log_habit, null)
        val notesInput = dialogView.findViewById<TextInputEditText>(R.id.logNotesInput)
        val difficultySeekBar = dialogView.findViewById<SeekBar>(R.id.difficultySeekBar)

        AlertDialog.Builder(requireContext())
            .setTitle("Log: ${habit.name}")
            .setView(dialogView)
            .setPositiveButton("Log Completion") { _, _ ->
                val notes = notesInput?.text?.toString() ?: ""
                val difficulty = difficultySeekBar?.progress ?: 3

                viewModel.logHabitCompletion(habit, notes, difficulty)
                Toast.makeText(
                    requireContext(),
                    "✅ ${habit.name} logged! +${habit.pointValue} points",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
