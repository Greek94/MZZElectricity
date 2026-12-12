package com.example.electricitybill;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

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

    // Keputusan kiraan terkini (null = tiada keputusan sah)
    private Integer currentUnit = null;
    private double currentTotal, currentFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Bind: sambungkan pemboleh ubah Java dengan komponen dalam XML
        spinnerMonth = findViewById(R.id.spinnerMonth);
        inputLayoutUnit = findViewById(R.id.inputLayoutUnit);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        textResultHint = findViewById(R.id.textResultHint);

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

        // Papar nilai awal slider ("0%")
        textRebateValue.setText(getString(R.string.rebate_value, seekRebate.getProgress()));
    }

    /** Semak input dan kira semula. Dipanggil setiap kali unit atau rebate berubah. */
    private void recalculate() {
        String unitText = editUnit.getText() == null ? "" : editUnit.getText().toString().trim();

        // (a) Kosong: tiada ralat, cuma kosongkan keputusan
        if (TextUtils.isEmpty(unitText)) {
            inputLayoutUnit.setError(null);
            showNoResult(R.string.result_hint_empty);
            return;
        }

        // (b) Di luar julat 1 - 1000: papar ralat di bawah kotak input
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

        // (c) Sah: kira dan papar di halaman yang sama
        int rebate = seekRebate.getProgress();
        currentUnit = unit;
        currentTotal = BillCalculator.calculateTotalCharges(unit);
        currentFinal = BillCalculator.calculateFinalCost(currentTotal, rebate);

        textTotal.setText(BillCalculator.formatRM(currentTotal));
        textFinal.setText(BillCalculator.formatRM(currentFinal));
        textResultHint.setText(R.string.result_hint_ready);
    }

    /** Kosongkan keputusan dan papar notis yang sesuai. */
    private void showNoResult(int hintRes) {
        currentUnit = null;
        textTotal.setText(R.string.no_value);
        textFinal.setText(R.string.no_value);
        textResultHint.setText(hintRes);
    }
}