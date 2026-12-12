package com.example.electricitybill;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Papar detail satu bil, dan benarkan Edit (Update) atau Delete. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "bill_id";

    private long billId;
    private DataHelper dbHelper;

    private TextView textMonth, textUnit, textTotal, textRebate, textFinal, textRebateValue;
    private Spinner spinnerMonth;
    private TextInputLayout inputLayoutUnit;
    private TextInputEditText editUnit;
    private SeekBar seekRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DataHelper(this);
        billId = getIntent().getLongExtra(EXTRA_ID, -1);   // id dari senarai

        textMonth = findViewById(R.id.textMonth);
        textUnit = findViewById(R.id.textUnit);
        textTotal = findViewById(R.id.textTotal);
        textRebate = findViewById(R.id.textRebate);
        textFinal = findViewById(R.id.textFinal);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        inputLayoutUnit = findViewById(R.id.inputLayoutUnit);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateValue.setText(getString(R.string.rebate_value, progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());

        loadBill();
    }

    /** READ: baca rekod dari SQLite dan isi ke paparan + borang edit. */
    private void loadBill() {
        Bill bill = dbHelper.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Kad detail
        textMonth.setText(bill.month);
        textUnit.setText(getString(R.string.unit_value, bill.unit));
        textTotal.setText(BillCalculator.formatRM(bill.totalCharges));
        textRebate.setText(getString(R.string.rebate_value, bill.rebate));
        textFinal.setText(BillCalculator.formatRM(bill.finalCost));

        // Borang edit diisi dengan nilai sedia ada
        @SuppressWarnings("unchecked")
        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerMonth.getAdapter();
        spinnerMonth.setSelection(adapter.getPosition(bill.month));
        editUnit.setText(String.valueOf(bill.unit));
        seekRebate.setProgress(bill.rebate);
        textRebateValue.setText(getString(R.string.rebate_value, bill.rebate));
    }

    /** UPDATE: semak input, kira semula, simpan perubahan. */
    private void updateBill() {
        String unitText = editUnit.getText() == null ? "" : editUnit.getText().toString().trim();
        if (TextUtils.isEmpty(unitText)) {
            inputLayoutUnit.setError(getString(R.string.error_unit_empty));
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
            return;
        }
        inputLayoutUnit.setError(null);

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekRebate.getProgress();
        double total = BillCalculator.calculateTotalCharges(unit);   // kira semula
        double finalCost = BillCalculator.calculateFinalCost(total, rebate);

        dbHelper.updateBill(billId, month, unit, total, rebate, finalCost);
        Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        loadBill();   // segarkan kad detail
    }

    /** DELETE: minta pengesahan dulu. */
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();   // kembali ke senarai
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}