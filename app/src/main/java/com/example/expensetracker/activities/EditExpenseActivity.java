package com.example.expensetracker.activities;
import android.widget.AdapterView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.expensetracker.R;
import com.example.expensetracker.database.DBHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditExpenseActivity extends AppCompatActivity {

    EditText etTitle, etAmount, etDate;
    Spinner spCategory;
    Button btnUpdate;

    DBHelper dbHelper;

    int expenseId;

    String[] categories = {
            "Food", "Transport", "Shopping",
            "Bills", "Entertainment", "Health", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spCategory = findViewById(R.id.spCategory);
        btnUpdate = findViewById(R.id.btnUpdate);

        DBHelper dbHelper = DBHelper.getInstance(this);

        // Spinner setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );
        spCategory.setAdapter(adapter);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spCategory.setPopupBackgroundResource(android.R.color.white);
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
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        // Get data from Intent
        expenseId = getIntent().getIntExtra("id", -1);

        String title = getIntent().getStringExtra("title");
        String amount = getIntent().getStringExtra("amount");
        String category = getIntent().getStringExtra("category");
        String date = getIntent().getStringExtra("date");

        etTitle.setText(title);
        etAmount.setText(amount);
        etDate.setText(date);

        // Set selected category in spinner
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                spCategory.setSelection(i);
                break;
            }
        }

        // DatePicker
        etDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            this,
                            (view, year, month, dayOfMonth) -> {

                                Calendar selectedDate = Calendar.getInstance();
                                selectedDate.set(year, month, dayOfMonth);

                                SimpleDateFormat sdf =
                                        new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                                etDate.setText(sdf.format(selectedDate.getTime()));
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );

            // Restrict future dates
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());

            datePickerDialog.show();
        });

        // Update Button
        btnUpdate.setOnClickListener(v -> {

            String updatedTitle = etTitle.getText().toString().trim();
            String updatedAmountStr = etAmount.getText().toString().trim();
            String updatedCategory = spCategory.getSelectedItem().toString();
            String updatedDate = etDate.getText().toString().trim();

            if (updatedTitle.isEmpty() || updatedAmountStr.isEmpty() || updatedDate.isEmpty()) {
                Toast.makeText(this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            double updatedAmount;

            try {
                updatedAmount = Double.parseDouble(updatedAmountStr);
            } catch (Exception e) {
                Toast.makeText(this,
                        "Invalid amount",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean updated = dbHelper.updateExpense(
                    expenseId,
                    updatedTitle,
                    updatedAmount,
                    updatedCategory,
                    updatedDate
            );

            if (updated) {
                Toast.makeText(this,
                        "Expense Updated",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,
                        "Update Failed",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
