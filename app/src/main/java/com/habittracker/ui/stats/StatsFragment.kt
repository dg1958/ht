package com.habittracker.ui.stats

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.tabs.TabLayout
import com.habittracker.R
import com.habittracker.data.model.Score
import com.habittracker.utils.ScoringSystem
import com.habittracker.viewmodel.StatsViewModel
import java.text.SimpleDateFormat
import java.util.*

class StatsFragment : Fragment() {

    private val viewModel: StatsViewModel by viewModels()
    private lateinit var chart: LineChart
    private lateinit var levelTextView: TextView
    private lateinit var totalPointsTextView: TextView
    private lateinit var achievementsTextView: TextView
    private lateinit var timeRangeTabs: TabLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        chart = view.findViewById(R.id.pointsChart)
        levelTextView = view.findViewById(R.id.levelTextView)
        totalPointsTextView = view.findViewById(R.id.totalPointsTextView)
        achievementsTextView = view.findViewById(R.id.achievementsTextView)
        timeRangeTabs = view.findViewById(R.id.timeRangeTabs)

        setupChart()

        // Observe data
        viewModel.currentLevel.observe(viewLifecycleOwner) { level ->
            levelTextView.text = getString(R.string.current_level, level ?: 1)
        }

        viewModel.totalAllTimePoints.observe(viewLifecycleOwner) { points ->
            val totalPoints = points ?: 0
            totalPointsTextView.text = "Total Points: $totalPoints"
            updateAchievements(totalPoints)
        }

        // Load initial data (weekly)
        viewModel.loadWeeklyStats()
        viewModel.weeklyScores.observe(viewLifecycleOwner) { scores ->
            updateChart(scores)
        }

        // Tab selection
        timeRangeTabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        viewModel.loadWeeklyStats()
                        viewModel.weeklyScores.observe(viewLifecycleOwner) { updateChart(it) }
                    }
                    1 -> {
                        viewModel.loadMonthlyStats()
                        viewModel.monthlyScores.observe(viewLifecycleOwner) { updateChart(it) }
                    }
                    2 -> {
                        viewModel.allScores.observe(viewLifecycleOwner) { updateChart(it) }
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupChart() {
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)
        chart.setDrawGridBackground(false)

        // X axis setup
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.valueFormatter = object : ValueFormatter() {
            private val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
            override fun getFormattedValue(value: Float): String {
                return dateFormat.format(Date(value.toLong()))
            }
        }

        // Y axis setup
        chart.axisLeft.setDrawGridLines(true)
        chart.axisRight.isEnabled = false
        chart.legend.isEnabled = true
    }

    private fun updateChart(scores: List<Score>) {
        if (scores.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        val entries = mutableListOf<Entry>()
        var cumulativePoints = 0

        scores.sortedBy { it.date }.forEach { score ->
            cumulativePoints += score.totalPoints
            entries.add(Entry(score.date.toFloat(), cumulativePoints.toFloat()))
        }

        val dataSet = LineDataSet(entries, "Points Over Time").apply {
            color = Color.parseColor("#6200EE")
            setCircleColor(Color.parseColor("#6200EE"))
            lineWidth = 2f
            circleRadius = 4f
            setDrawCircleHole(false)
            valueTextSize = 9f
            setDrawFilled(true)
            fillColor = Color.parseColor("#BBDEFB")
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        chart.data = LineData(dataSet)
        chart.animateX(1000)
        chart.invalidate()
    }

    private fun updateAchievements(totalPoints: Int) {
        // This is a placeholder - would be better to track actual completions and streaks
        val achievements = ScoringSystem.checkAchievements(
            totalPoints = totalPoints,
            streak = 0, // Would need to track this properly
            habitsCompleted = totalPoints / 10 // Rough estimate
        )

        if (achievements.isEmpty()) {
            achievementsTextView.text = "Complete habits to unlock achievements!"
        } else {
            achievementsTextView.text = "🏆 " + achievements.joinToString("\n🏆 ")
        }
    }
}
