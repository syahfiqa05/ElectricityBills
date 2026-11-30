package com.example.electricitybill;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.ContentValues;

import java.util.Locale;

public class UpdateBillActivity extends AppCompatActivity {

    DataHelper dbHelper;
    long billId;

    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textViewRebate, textViewTotal, textViewFinal;
    Button buttonUpdate, buttonBack;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_bill);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        textViewRebate.setText(
                                "Rebate: " + progress + "%"
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateBill();
            }
        });

        billId = getIntent().getLongExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "No bill selected.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        loadBill();
    }

    private void loadBill() {

        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            String sql = "SELECT month, units, rebate, " +
                    "total_millis, final_sen FROM bills WHERE id = ?";

            String[] arguments = {String.valueOf(billId)};

            try (Cursor cursor = db.rawQuery(sql, arguments)) {

                if (cursor.moveToFirst()) {

                    int month = cursor.getInt(0);
                    int units = cursor.getInt(1);
                    int rebate = cursor.getInt(2);
                    long totalMillis = cursor.getLong(3);
                    long finalSen = cursor.getLong(4);

                    spinnerMonth.setSelection(month);
                    editTextUnits.setText(String.valueOf(units));
                    seekBarRebate.setProgress(rebate);
                    textViewRebate.setText("Rebate: " + rebate + "%");

                    long totalSen = (totalMillis + 5) / 10;

                    textViewTotal.setText(
                            "Total charges: " + formatMoney(totalSen)
                    );

                    textViewFinal.setText(
                            "Final cost: " + formatMoney(finalSen)
                    );

                } else {
                    Toast.makeText(
                            this,
                            "Bill not found.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                }
            }

        } catch (SQLiteException e) {
            Toast.makeText(
                    this,
                    "Unable to load bill.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
        }
    }

    private void updateBill() {

        String input = editTextUnits.getText().toString().trim();

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editTextUnits.setError(
                    "Enter a whole number from 1 to 1000."
            );
            editTextUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            editTextUnits.setError(
                    "Electricity usage must be between 1 and 1000 kWh."
            );
            editTextUnits.requestFocus();
            return;
        }

        editTextUnits.setError(null);

        int month = spinnerMonth.getSelectedItemPosition();
        int rebate = seekBarRebate.getProgress();

        // Recalculate the charges using the edited usage.
        long totalMillis;

        if (units <= 200) {
            totalMillis = units * 218L;

        } else if (units <= 300) {
            totalMillis = (200 * 218L)
                    + ((units - 200) * 334L);

        } else if (units <= 600) {
            totalMillis = (200 * 218L)
                    + (100 * 334L)
                    + ((units - 300) * 516L);

        } else {
            totalMillis = (200 * 218L)
                    + (100 * 334L)
                    + (300 * 516L)
                    + ((units - 600) * 546L);
        }

        long totalSen = (totalMillis + 5) / 10;
        long finalSen =
                (totalMillis * (100 - rebate) + 500) / 1000;

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_millis", totalMillis);
        values.put("final_sen", finalSen);

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            int updatedRows = db.update(
                    "bills",
                    values,
                    "id = ?",
                    new String[]{String.valueOf(billId)}
            );

            if (updatedRows > 0) {

                textViewTotal.setText(
                        "Total charges: " + formatMoney(totalSen)
                );

                textViewFinal.setText(
                        "Final cost: " + formatMoney(finalSen)
                );

                Toast.makeText(
                        this,
                        "Bill updated successfully!",
                        Toast.LENGTH_SHORT
                ).show();

            } else {
                Toast.makeText(
                        this,
                        "Bill not found.",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (SQLiteException e) {
            Toast.makeText(
                    this,
                    "Unable to update bill.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String formatMoney(long sen) {
        return String.format(
                Locale.US,
                "RM %d.%02d",
                sen / 100,
                sen % 100
        );
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}