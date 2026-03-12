package com.example.expensetracker.adapter;
import com.example.expensetracker.MainActivity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.activities.EditExpenseActivity;
import com.example.expensetracker.database.DBHelper;
import com.example.expensetracker.model.Expense;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private List<Expense> expenseList;
    private Context context;
    private DBHelper dbHelper;

    public ExpenseAdapter(Context context, List<Expense> expenseList) {
        this.context = context;
        this.expenseList = expenseList;
        this.dbHelper = DBHelper.getInstance(context);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvCategory, tvAmount, tvDate;
        Button btnEdit, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Expense expense = expenseList.get(holder.getAdapterPosition());

        holder.tvTitle.setText(expense.getTitle());
        holder.tvCategory.setText(expense.getCategory());
        holder.tvAmount.setText("₹ " + expense.getAmount());
        holder.tvDate.setText(expense.getDate());

        // DELETE LOGIC
        holder.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        dbHelper.deleteExpense(expense.getId());

                        expenseList.remove(holder.getAdapterPosition());
                        notifyItemRemoved(holder.getAdapterPosition());
                        notifyItemRangeChanged(holder.getAdapterPosition(), expenseList.size());

                        // 🔥 Refresh total in MainActivity
                        if (context instanceof MainActivity) {
                            ((MainActivity) context).refreshData();
                        }

                    })
                    .setNegativeButton("No", null)
                    .show();
        });


        // EDIT LOGIC
        holder.btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(context, EditExpenseActivity.class);

            intent.putExtra("id", expense.getId());
            intent.putExtra("title", expense.getTitle());
            intent.putExtra("amount", expense.getAmount());
            intent.putExtra("category", expense.getCategory());
            intent.putExtra("date", expense.getDate());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }
}
