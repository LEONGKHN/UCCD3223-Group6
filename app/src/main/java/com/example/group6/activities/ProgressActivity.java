package com.example.group6.activities;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group6.R;
import com.example.group6.database.DatabaseHelper;
import com.example.group6.database.HabitLog;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProgressActivity extends AppCompatActivity {

    private BarChart barChart;
    private PieChart pieChart;
    private TextView tvTotalStats;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarProgress);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences prefs = getSharedPreferences("WellnessPrefs", MODE_PRIVATE);
        String currentUsername = prefs.getString("current_username", "default_user");

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);
        tvTotalStats = findViewById(R.id.tvTotalStats);
        dbHelper = new DatabaseHelper(this, currentUsername);

        setupCharts();
    }

    private void setupCharts() {
        List<HabitLog> logs = dbHelper.getAllLogs();
        int water = 0, breakTime = 0, stretch = 0;

        for (HabitLog log : logs) {
            switch (log.getActivityType()) {
                case "Water": water++; break;
                case "Break": breakTime++; break;
                case "Stretch": stretch++; break;
            }
        }

        tvTotalStats.setText(String.format(Locale.getDefault(), 
                "💧 Total Water: %d\n☕ Total Breaks: %d\n🧘 Total Stretches: %d", 
                water, breakTime, stretch));

        // --- Bar Chart ---
        ArrayList<BarEntry> barEntries = new ArrayList<>();
        barEntries.add(new BarEntry(0, water));
        barEntries.add(new BarEntry(1, breakTime));
        barEntries.add(new BarEntry(2, stretch));

        BarDataSet barDataSet = new BarDataSet(barEntries, "Habits Count");
        barDataSet.setColors(new int[]{Color.parseColor("#2196F3"), Color.parseColor("#4CAF50"), Color.parseColor("#FF9800")});
        barDataSet.setValueTextSize(12f);
        
        BarData barData = new BarData(barDataSet);
        barChart.setData(barData);
        
        String[] labels = new String[]{"Water", "Break", "Stretch"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1500);
        barChart.invalidate();

        // --- Pie Chart ---
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        if (water > 0) pieEntries.add(new PieEntry(water, "Water"));
        if (breakTime > 0) pieEntries.add(new PieEntry(breakTime, "Break"));
        if (stretch > 0) pieEntries.add(new PieEntry(stretch, "Stretch"));

        PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
        pieDataSet.setColors(new int[]{Color.parseColor("#BBDEFB"), Color.parseColor("#C8E6C9"), Color.parseColor("#FFE0B2")});
        pieDataSet.setSliceSpace(3f);
        pieDataSet.setSelectionShift(5f);

        PieData pieData = new PieData(pieDataSet);
        pieData.setValueTextSize(14f);
        pieData.setValueTextColor(Color.DKGRAY);
        
        pieChart.setData(pieData);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setCenterText("Habit Mix");
        pieChart.setCenterTextSize(16f);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.animateXY(1500, 1500);
        pieChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
