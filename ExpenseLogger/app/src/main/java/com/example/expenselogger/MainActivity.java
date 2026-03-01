package com.example.expenselogger;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView tvTotal;
    Button btnAdd;
    ListView listView;
    DBHelper dbHelper;

    ArrayList<String> list;
    ArrayList<Integer> idList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTotal = findViewById(R.id.tvTotal);
        btnAdd = findViewById(R.id.btnAdd);
        listView = findViewById(R.id.listView);

        dbHelper = new DBHelper(this);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddExpenseActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {

        list = new ArrayList<>();
        idList = new ArrayList<>();

        Cursor cursor = dbHelper.getAllExpenses();

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            double amount = cursor.getDouble(1);
            String category = cursor.getString(2);
            String date = cursor.getString(3);

            idList.add(id);
            list.add(category + " - ₹" + amount + " (" + date + ")");
        }

        cursor.close();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        tvTotal.setText("Total: ₹" + dbHelper.getTotal());

        listView.setOnItemLongClickListener((parent, view, position, id) -> {

            int expenseId = idList.get(position);

            new android.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete this expense?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        dbHelper.deleteExpense(expenseId);
                        loadData();
                    })
                    .setNegativeButton("No", null)
                    .show();

            return true;
        });
    }
}