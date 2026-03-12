package com.example.expensetracker.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.database.DBHelper;
import com.example.expensetracker.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    EditText etTitle, etAmount, etDate;
    Spinner spCategory;
    Button btnSave;

    DBHelper dbHelper;
    SessionManager sessionManager;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);

        dbHelper = DBHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        String username = sessionManager.getUsername();
        userId = dbHelper.getUserId(username);

        setupSpinner();
        setupDatePicker();
        setupSaveButton();
    }

    private void setupSpinner() {

        List<String> categoryList = new ArrayList<>();

        categoryList.add("Choose Expense Category");
        categoryList.add("Food");
        categoryList.add("Transport");
        categoryList.add("Shopping");
        categoryList.add("Bills");
        categoryList.add("Entertainment");
        categoryList.add("Other");

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categoryList
                );

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        spCategory.setAdapter(adapter);
        spCategory.setSelection(0);
        spCategory.setPopupBackgroundResource(android.R.color.white);

        // Force selected item black & bold
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TextView selectedText = (TextView) parent.getChildAt(0);
                if (selectedText != null) {
                    selectedText.setTextColor(Color.BLACK);
                    selectedText.setTypeface(null, Typeface.BOLD);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void setupDatePicker() {

        etDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(this,
                            (view, selectedYear, selectedMonth, selectedDay) -> {

                                Calendar selectedDate = Calendar.getInstance();
                                selectedDate.set(selectedYear, selectedMonth, selectedDay);

                                SimpleDateFormat sdf =
                                        new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                                etDate.setText(sdf.format(selectedDate.getTime()));
                            },
                            year, month, day);

            // Prevent future dates
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

            datePickerDialog.show();
        });
    }

    private void setupSaveButton() {

        btnSave.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();

            if (TextUtils.isEmpty(title) ||
                    TextUtils.isEmpty(amountStr) ||
                    TextUtils.isEmpty(date)) {

                Toast.makeText(this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (category.equals("Choose Expense Category")) {
                Toast.makeText(this,
                        "Please select a category",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);

            boolean inserted = dbHelper.addExpense(
                    title,
                    amount,
                    category,
                    date,
                    userId
            );

            if (inserted) {
                Toast.makeText(this,
                        "Expense Added Successfully",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,
                        "Error Adding Expense",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
