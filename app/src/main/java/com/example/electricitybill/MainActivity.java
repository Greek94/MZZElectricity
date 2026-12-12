package com.example.electricitybill;

import android.content.Context;                         // BARU
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.inputmethod.InputMethodManager;     // BARU
import android.widget.Button;                           // BARU
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;                            // BARU
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    // Komponen paparan
    private Spinner spinnerMonth;
    private TextInputLayout inputLayoutUnit;
    private TextInputEditText editUnit;
    private SeekBar seekRebate;
    private TextView textRebateValue, textTotal, textFinal, textResultHint;

    private DataHelper dbHelper;                        // BARU

    // Keputusan kiraan terkini (null = tiada keputusan sah)
    private Integer currentUnit = null;
    private double currentTotal, currentFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);                // BARU: buka pangkalan data

        // 1. Bind
        spinnerMonth = findViewById(R.id.spinnerMonth);
        inputLayoutUnit = findViewById(R.id.inputLayoutUnit);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        textResultHint = findViewById(R.id.textResultHint);
        Button btnReset = findViewById(R.id.btnReset);  // BARU
        Button btnSave = findViewById(R.id.btnSave);    // BARU
        Button btnHistory = findViewById(R.id.btnHistory);

        // 2. Kira terus setiap kali pengguna menaip unit
        editUnit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override
            public void afterTextChanged(Editable s) {
                recalculate();
            }
        });

        // 3. Kira terus setiap kali slider rebate ditarik
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateValue.setText(getString(R.string.rebate_value, progress));
                recalculate();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        textRebateValue.setText(getString(R.string.rebate_value, seekRebate.getProgress()));

        // 4. BARU: butang Reset & Save
        btnReset.setOnClickListener(v -> resetForm());
        btnSave.setOnClickListener(v -> saveBill());
        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
    }

    /** Semak input dan kira semula. Dipanggil setiap kali unit atau rebate berubah. */
    private void recalculate() {
        String unitText = editUnit.getText() == null ? "" : editUnit.getText().toString().trim();

        if (TextUtils.isEmpty(unitText)) {
            inputLayoutUnit.setError(null);
            showNoResult(R.string.result_hint_empty);
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            unit = -1;
        }
        if (unit < BillCalculator.MIN_UNIT || unit > BillCalculator.MAX_UNIT) {
            inputLayoutUnit.setError(getString(R.string.error_unit_range));
            showNoResult(R.string.result_hint_invalid);
            return;
        }
        inputLayoutUnit.setError(null);

        int rebate = seekRebate.getProgress();
        currentUnit = unit;
        currentTotal = BillCalculator.calculateTotalCharges(unit);
        currentFinal = BillCalculator.calculateFinalCost(currentTotal, rebate);

        textTotal.setText(BillCalculator.formatRM(currentTotal));
        textFinal.setText(BillCalculator.formatRM(currentFinal));
        textResultHint.setText(R.string.result_hint_ready);
    }

    private void showNoResult(int hintRes) {
        currentUnit = null;
        textTotal.setText(R.string.no_value);
        textFinal.setText(R.string.no_value);
        textResultHint.setText(hintRes);
    }

    // ---------- BARU: Save ----------
    /** Simpan keputusan yang sedang dipapar ke SQLite. */
    private void saveBill() {
        // Tiada keputusan sah: jangan simpan, beri maklum balas
        if (currentUnit == null) {
            String unitText = editUnit.getText() == null ? "" : editUnit.getText().toString().trim();
            if (TextUtils.isEmpty(unitText)) {
                inputLayoutUnit.setError(getString(R.string.error_unit_empty));
            }
            Toast.makeText(this, R.string.msg_nothing_to_save, Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();
        long id = dbHelper.insertBill(month, currentUnit, currentTotal, rebate, currentFinal);

        if (id != -1) {
            Toast.makeText(this, getString(R.string.msg_saved, month), Toast.LENGTH_SHORT).show();
            hideKeyboard();
        } else {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- BARU: Reset ----------
    /** Kosongkan semua input dan keputusan. */
    private void resetForm() {
        spinnerMonth.setSelection(0);      // kembali ke January
        editUnit.setText("");              // TextWatcher akan panggil recalculate() -> keputusan "—"
        seekRebate.setProgress(0);         // 0%
        inputLayoutUnit.setError(null);
        hideKeyboard();
        Toast.makeText(this, R.string.msg_reset, Toast.LENGTH_SHORT).show();
    }

    // ---------- BARU: sorok papan kekunci ----------
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
    // ---------- Menu pada title bar (History & About) ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}