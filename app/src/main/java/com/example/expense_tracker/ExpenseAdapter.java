package com.example.expense_tracker;

import android.content.Context;
import android.view.*;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    ArrayList<Expense> list;
    Context context;

    OnDeleteListener deleteListener;

    public interface OnDeleteListener {
        void onDelete(Expense expense);
    }

    public ExpenseAdapter(Context context, ArrayList<Expense> list, OnDeleteListener listener) {
        this.context = context;
        this.list = list;
        this.deleteListener = listener;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, category, date, amount;

        public ViewHolder(View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.name);
            category = itemView.findViewById(R.id.category);
            date = itemView.findViewById(R.id.date);
            amount = itemView.findViewById(R.id.amount);

            // DELETE
            itemView.setOnLongClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    Expense e = list.get(pos);

                    deleteListener.onDelete(e); // 🔥 notify activity

                    list.remove(pos);
                    notifyItemRemoved(pos);
                }
                return true;
            });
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
        Expense e = list.get(position);

        holder.name.setText(e.name);
        holder.category.setText(e.category);
        holder.date.setText(e.date);
        holder.amount.setText("₹" + e.amount);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}