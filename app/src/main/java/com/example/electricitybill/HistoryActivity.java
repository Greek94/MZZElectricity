package com.example.electricitybill;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import android.content.Intent;

/** Senarai bil yang disimpan: papar Month dan Final Cost sahaja. */
public class HistoryActivity extends AppCompatActivity {

    private ListView listBills;
    private DataHelper dbHelper;
    private List<Bill> bills = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DataHelper(this);
        listBills = findViewById(R.id.listBills);
        TextView textEmpty = findViewById(R.id.textEmpty);
        listBills.setEmptyView(textEmpty);   // papar mesej bila tiada rekod

        // Klik item -> buka halaman detail, hantar id rekod
        listBills.setOnItemClickListener((parent, view, position, rowId) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ID, bills.get(position).id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();   // muat semula setiap kali halaman ini dipaparkan
    }

    private void refreshList() {
        bills = dbHelper.getAllBills();

        // Tukar setiap Bill kepada satu baris teks: "March  —  RM 155.01"
        List<String> rows = new ArrayList<>();
        for (Bill b : bills) {
            rows.add(b.month + "  —  " + BillCalculator.formatRM(b.finalCost));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, rows);
        listBills.setAdapter(adapter);
    }
}