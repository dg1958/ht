package com.habittracker.ui.reflection

import android.app.AlertDialog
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
import com.habittracker.data.model.Reflection
import com.habittracker.viewmodel.HabitViewModel
import com.habittracker.viewmodel.ReflectionViewModel

class ReflectionFragment : Fragment() {

    private val reflectionViewModel: ReflectionViewModel by viewModels()
    private val habitViewModel: HabitViewModel by viewModels()
    private lateinit var adapter: ReflectionAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyTextView: TextView
    private var habitsList = listOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_reflection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.reflectionsRecyclerView)
        emptyTextView = view.findViewById(R.id.emptyReflectionsText)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddReflection)

        // Set up RecyclerView
        adapter = ReflectionAdapter(habitsList) { reflection ->
            showDeleteReflectionDialog(reflection)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observe habits for the spinner
        habitViewModel.allActiveHabits.observe(viewLifecycleOwner) { habits ->
            habitsList = habits
            adapter.updateHabits(habits)
        }

        // Observe reflections
        reflectionViewModel.allReflections.observe(viewLifecycleOwner) { reflections ->
            adapter.submitList(reflections)
            if (reflections.isEmpty()) {
                emptyTextView.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyTextView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        fab.setOnClickListener {
            showAddReflectionDialog()
        }
    }

    private fun showAddReflectionDialog() {
        if (habitsList.isEmpty()) {
            Toast.makeText(requireContext(), "Please create a habit first!", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reflection, null)

        val typeGroup = dialogView.findViewById<RadioGroup>(R.id.reflectionTypeGroup)
        val habitSpinner = dialogView.findViewById<Spinner>(R.id.habitSpinner)
        val reflectionTextInput = dialogView.findViewById<TextInputEditText>(R.id.reflectionTextInput)
        val whatWorkedInput = dialogView.findViewById<TextInputEditText>(R.id.whatWorkedInput)
        val whatDidntWorkInput = dialogView.findViewById<TextInputEditText>(R.id.whatDidntWorkInput)
        val lessonsLearnedInput = dialogView.findViewById<TextInputEditText>(R.id.lessonsLearnedInput)
        val moodSeekBar = dialogView.findViewById<SeekBar>(R.id.moodSeekBar)

        // Set up habit spinner
        val habitNames = habitsList.map { it.name }
        habitSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, habitNames)

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.add_reflection))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.submit_reflection)) { _, _ ->
                val selectedHabit = habitsList[habitSpinner.selectedItemPosition]
                val reflectionType = if (typeGroup.checkedRadioButtonId == R.id.radioSuccess) {
                    "success"
                } else {
                    "failure"
                }

                val reflection = Reflection(
                    habitId = selectedHabit.id,
                    reflectionType = reflectionType,
                    reflectionText = reflectionTextInput.text.toString(),
                    whatWorked = whatWorkedInput.text.toString(),
                    whatDidntWork = whatDidntWorkInput.text.toString(),
                    lessonsLearned = lessonsLearnedInput.text.toString(),
                    mood = moodSeekBar.progress
                )

                reflectionViewModel.insertReflection(reflection)
                Toast.makeText(requireContext(), "Reflection saved!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showDeleteReflectionDialog(reflection: Reflection) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Reflection")
            .setMessage("Are you sure you want to delete this reflection?")
            .setPositiveButton("Delete") { _, _ ->
                reflectionViewModel.deleteReflection(reflection)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
