package com.example.electricitybill;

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
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // STEP 1: Declare the View objects.
    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textViewRebate, textViewTotal, textViewFinal;
    Button buttonCalculate;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    DataHelper dbHelper;

    Button buttonSave;

    // Values from the most recent successful calculation.
    long calculatedTotalMillis;
    long calculatedFinalSen;
    int calculatedUnits;
    int calculatedRebate;
    boolean calculationValid = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        dbHelper = new DataHelper(this);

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

        // STEP 2: Connect the objects to their XML components.
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonCalculate = findViewById(R.id.buttonCalculate);

        buttonSave = findViewById(R.id.buttonSave);

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        // Fill the month dropdown using an ArrayAdapter.
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Update the label when the rebate slider changes.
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

        // STEP 3: Use the objects when Calculate is clicked.
        buttonCalculate.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        calculateBill();
                    }
                }
        );

        Button buttonHistory = findViewById(R.id.buttonHistory);

        Button buttonAbout = findViewById(R.id.buttonAbout);

        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class
                );

                startActivity(intent);
            }
        });

        buttonHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(
                        MainActivity.this,
                        HistoryActivity.class
                );

                startActivity(intent);
            }
        });

        BottomNavigationHelper.setup(
                this,
                BottomNavigationHelper.CALCULATOR
        );
    }

    public void calculateBill() {

        calculationValid = false;

        // Clear the previous result before checking new input.
        textViewTotal.setText("Total charges: RM —");
        textViewFinal.setText("Final cost: RM —");

        String input = editTextUnits.getText().toString().trim();

        if (input.isEmpty()) {
            editTextUnits.setError("Please enter electricity usage.");
            editTextUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editTextUnits.setError(
                    "Please enter a whole number from 1 to 1000."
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

        // Calculate the progressive electricity charges.
        // Use thousandths of RM to keep the tariff arithmetic exact.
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

        int rebate = seekBarRebate.getProgress();

        // Round the displayed amounts to the nearest sen.
        long totalSen = (totalMillis + 5) / 10;
        long finalSen = (totalMillis * (100 - rebate) + 500) / 1000;

        // Remember the values so they can be saved.
        calculatedUnits = units;
        calculatedRebate = rebate;
        calculatedTotalMillis = totalMillis;
        calculatedFinalSen = finalSen;
        calculationValid = true;

        textViewTotal.setText(
                "Total charges: " + formatMoney(totalSen)
        );

        textViewFinal.setText(
                "Final cost: " + formatMoney(finalSen)
        );

        Toast.makeText(
                this,
                "Calculation completed",
                Toast.LENGTH_SHORT
        ).show();
    }

    public void saveBill() {

        // Recalculate using the current input before saving.
        calculateBill();

        // Stop if the input failed validation.
        if (!calculationValid) {
            return;
        }

        // January = 0, February = 1, ... December = 11.
        int month = spinnerMonth.getSelectedItemPosition();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", calculatedUnits);
        values.put("rebate", calculatedRebate);
        values.put("total_millis", calculatedTotalMillis);
        values.put("final_sen", calculatedFinalSen);

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            long result = db.insert("bills", null, values);

            if (result != -1) {
                Toast.makeText(
                        this,
                        "Bill saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(
                        this,
                        "Unable to save bill. Please try again.",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (SQLiteException e) {
            Toast.makeText(
                    this,
                    "Database error. Could not save the bill.",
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
}