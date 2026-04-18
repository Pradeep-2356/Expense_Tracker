package com.example.expense_tracker;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fab;
    EditText searchBar;
    TextView totalText;
    Switch themeSwitch;

    ArrayList<Expense> list, filteredList;
    ExpenseAdapter adapter;

    double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fab = findViewById(R.id.fab);
        searchBar = findViewById(R.id.searchBar);
        totalText = findViewById(R.id.totalText);
        themeSwitch = findViewById(R.id.themeSwitch);

        list = new ArrayList<>();
        filteredList = new ArrayList<>();

        // 🔄 Restore data after theme change
        if (savedInstanceState != null) {
            list = (ArrayList<Expense>) savedInstanceState.getSerializable("data");
            total = savedInstanceState.getDouble("total");

            if (list == null) list = new ArrayList<>();
        }

        adapter = new ExpenseAdapter(this, filteredList, expense -> {
            list.remove(expense);
            total -= expense.amount;
            totalText.setText("Total: ₹" + total);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 🔄 Refresh UI
        filter("");
        totalText.setText("Total: ₹" + total);

        // 🌙 Dark Mode Toggle
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // ➕ Add Expense
        fab.setOnClickListener(v -> showAddDialog());

        // 🔍 Search
        searchBar.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
        });
    }

    // 💾 Save data before activity restart
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putSerializable("data", list);
        outState.putDouble("total", total);
    }

    private void showAddDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20,20,20,20);

        EditText name = new EditText(this);
        name.setHint("Name");

        EditText amount = new EditText(this);
        amount.setHint("Amount");

        Spinner category = new Spinner(this);
        String[] categories = {"Food", "Travel", "Shopping"};
        category.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        layout.addView(name);
        layout.addView(amount);
        layout.addView(category);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Add Expense")
                .setView(layout)
                .setPositiveButton("Add", (d, w) -> {

                    if (amount.getText().toString().isEmpty()) {
                        Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String date = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                            Locale.getDefault()).format(new Date());

                    double amt = Double.parseDouble(amount.getText().toString());

                    Expense e = new Expense(
                            name.getText().toString(),
                            category.getSelectedItem().toString(),
                            date,
                            amt
                    );

                    list.add(e);

                    total += amt;
                    totalText.setText("Total: ₹" + total);

                    filter(searchBar.getText().toString());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void filter(String text) {
        filteredList.clear();

        for (Expense e : list) {
            if (e.name.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(e);
            }
        }

        adapter.notifyDataSetChanged();
    }
}