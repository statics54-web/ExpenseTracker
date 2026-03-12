package com.example.expensetracker.activities;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.database.DBHelper;
import com.example.expensetracker.session.SessionManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private PieChart pieChart;
    private LinearLayout legendLayout;
    private TextView tvTotal;

    private Button btnDaily, btnWeekly, btnMonthly, btnYearly;

    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        pieChart = findViewById(R.id.pieChart);
        legendLayout = findViewById(R.id.legendLayout);
        tvTotal = findViewById(R.id.tvTotalAmount);

        btnDaily = findViewById(R.id.btnDaily);
        btnWeekly = findViewById(R.id.btnWeekly);
        btnMonthly = findViewById(R.id.btnMonthly);
        btnYearly = findViewById(R.id.btnYearly);

        // ✅ Correct Initialization
        dbHelper = DBHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        String username = sessionManager.getUsername();
        userId = dbHelper.getUserId(username);

        btnDaily.setOnClickListener(v -> loadChart("DAILY"));
        btnWeekly.setOnClickListener(v -> loadChart("WEEKLY"));
        btnMonthly.setOnClickListener(v -> loadChart("MONTHLY"));
        btnYearly.setOnClickListener(v -> loadChart("YEARLY"));

        loadChart("MONTHLY");
    }

    private void loadChart(String type) {

        new Thread(() -> {

            ArrayList<PieEntry> entries = new ArrayList<>();
            HashMap<String, Float> map = new HashMap<>();

            Cursor cursor = dbHelper.getAllExpenses(userId);
            if (cursor == null) return;

            SimpleDateFormat sdf =
                    new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

            Calendar now = Calendar.getInstance();

            if (cursor.moveToFirst()) {
                do {
                    try {

                        String dateStr = cursor.getString(
                                cursor.getColumnIndexOrThrow(DBHelper.DATE));
                        String category = cursor.getString(
                                cursor.getColumnIndexOrThrow(DBHelper.CATEGORY));
                        float amount = (float) cursor.getDouble(
                                cursor.getColumnIndexOrThrow(DBHelper.AMOUNT));

                        Calendar expenseCal = Calendar.getInstance();
                        expenseCal.setTime(sdf.parse(dateStr));

                        boolean include = false;

                        switch (type) {
                            case "DAILY":
                                include = isSameDay(now, expenseCal);
                                break;

                            case "WEEKLY":
                                include = isSameWeek(now, expenseCal);
                                break;

                            case "MONTHLY":
                                include = now.get(Calendar.MONTH) ==
                                        expenseCal.get(Calendar.MONTH) &&
                                        now.get(Calendar.YEAR) ==
                                                expenseCal.get(Calendar.YEAR);
                                break;

                            case "YEARLY":
                                include = now.get(Calendar.YEAR) ==
                                        expenseCal.get(Calendar.YEAR);
                                break;
                        }

                        if (include) {
                            map.put(category,
                                    map.getOrDefault(category, 0f) + amount);
                        }

                    } catch (Exception ignored) {}

                } while (cursor.moveToNext());
            }

            cursor.close();

            for (String category : map.keySet()) {
                entries.add(new PieEntry(map.get(category), category));
            }

            runOnUiThread(() -> {
                if (entries.isEmpty()) {
                    showEmptyChart(type);
                } else {
                    setupChart(entries, type);
                }
            });

        }).start();
    }

    private void setupChart(ArrayList<PieEntry> entries, String type) {

        legendLayout.removeAllViews();

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(14f);
        data.setValueTextColor(Color.WHITE);

        pieChart.setUsePercentValues(true);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setCenterText(type);
        pieChart.setCenterTextSize(18f);
        pieChart.getLegend().setEnabled(false);
        pieChart.invalidate();

        float total = 0f;
        for (PieEntry e : entries) total += e.getValue();

        tvTotal.setText("Total: ₹ " + total);

        addLegends(entries, dataSet.getColors());
    }

    private void showEmptyChart(String type) {

        legendLayout.removeAllViews();

        ArrayList<PieEntry> entries = new ArrayList<>();

        // Add dummy value so chart circle appears
        entries.add(new PieEntry(1f, ""));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(Color.LTGRAY);
        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);

        pieChart.setUsePercentValues(false);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setCenterText(type);
        pieChart.setCenterTextSize(18f);
        pieChart.getLegend().setEnabled(false);
        pieChart.invalidate();

        tvTotal.setText("Total: ₹ 0");
    }

    private void addLegends(ArrayList<PieEntry> entries, List<Integer> colors) {

        for (int i = 0; i < entries.size(); i++) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 12, 0, 12);

            TextView colorBox = new TextView(this);
            colorBox.setBackgroundColor(colors.get(i % colors.size())); // ✅ FIX
            colorBox.setWidth(40);
            colorBox.setHeight(40);

            TextView text = new TextView(this);
            text.setText("  " + entries.get(i).getLabel() +
                    " - ₹ " + entries.get(i).getValue());
            text.setTextSize(16f);
            text.setTypeface(null, Typeface.BOLD);
            text.setTextColor(Color.BLACK);

            row.addView(colorBox);
            row.addView(text);

            legendLayout.addView(row);
        }
    }

    private boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }

    private boolean isSameWeek(Calendar now, Calendar expense) {
        return now.get(Calendar.WEEK_OF_YEAR) ==
                expense.get(Calendar.WEEK_OF_YEAR)
                && now.get(Calendar.YEAR) ==
                expense.get(Calendar.YEAR);
    }
}