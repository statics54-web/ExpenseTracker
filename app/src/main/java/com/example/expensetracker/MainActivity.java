package com.example.expensetracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.activities.AddExpenseActivity;
import com.example.expensetracker.activities.DashboardActivity;
import com.example.expensetracker.activities.LoginActivity;
import com.example.expensetracker.adapter.ExpenseAdapter;
import com.example.expensetracker.database.DBHelper;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView tvTotal;
    Spinner spMonthFilter;
    RecyclerView recyclerView;

    ExpenseAdapter adapter;
    List<Expense> expenseList;

    DBHelper dbHelper;
    SessionManager sessionManager;

    Button btnAdd, btnLogout, btnDashboard;

    String selectedMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        recyclerView = findViewById(R.id.recyclerExpenses);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);
        btnDashboard = findViewById(R.id.btnDashboard);
        tvTotal = findViewById(R.id.tvTotal);
        spMonthFilter = findViewById(R.id.spMonthFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Correct DBHelper Initialization
        dbHelper = DBHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        setupMonthFilter();

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        btnDashboard.setOnClickListener(v ->
                startActivity(new Intent(this, DashboardActivity.class))
        );
        String username = sessionManager.getUsername();

        if (username == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpensesByMonth();
        updateTotalByMonth();
    }

    // ================= MONTH FILTER =================

    private void setupMonthFilter() {

        ArrayList<String> months = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf =
                new SimpleDateFormat("MMM yyyy", Locale.getDefault());

        for (int i = 0; i < 12; i++) {
            months.add(sdf.format(calendar.getTime()));
            calendar.add(Calendar.MONTH, -1);
        }

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_black,
                months
        );

        monthAdapter.setDropDownViewResource(R.layout.spinner_dropdown_black);
        spMonthFilter.setAdapter(monthAdapter);

        selectedMonth = months.get(0);

        spMonthFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               android.view.View view,
                                               int position,
                                               long id) {

                        selectedMonth = months.get(position);
                        loadExpensesByMonth();
                        updateTotalByMonth();
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) { }
                });
    }

    // ================= LOAD EXPENSES =================

    private void loadExpensesByMonth() {

        new Thread(() -> {

            List<Expense> tempList = new ArrayList<>();

            String username = sessionManager.getUsername();
            if (username == null) return;

            int userId = dbHelper.getUserId(username);

            Cursor cursor = dbHelper.getExpensesByMonth(userId, selectedMonth);

            if (cursor != null && cursor.moveToFirst()) {
                do {

                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.EXPENSE_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.TITLE));
                    double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.AMOUNT));
                    String category = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.CATEGORY));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.DATE));

                    tempList.add(new Expense(
                            id,
                            title,
                            String.valueOf(amount),
                            category,
                            date
                    ));

                } while (cursor.moveToNext());
            }

            if (cursor != null)
                cursor.close();

            runOnUiThread(() -> {
                expenseList = tempList;
                adapter = new ExpenseAdapter(MainActivity.this, expenseList);
                recyclerView.setAdapter(adapter);
            });

        }).start();
    }

    // ================= UPDATE TOTAL =================

    private void updateTotalByMonth() {

        new Thread(() -> {

            String username = sessionManager.getUsername();
            if (username == null) return;

            int userId = dbHelper.getUserId(username);
            double total = dbHelper.getTotalForMonth(userId, selectedMonth);

            runOnUiThread(() ->
                    tvTotal.setText("Total (" + selectedMonth + "): ₹ " + total)
            );

        }).start();
    }

    public void refreshData() {
        loadExpensesByMonth();
        updateTotalByMonth();
    }
}