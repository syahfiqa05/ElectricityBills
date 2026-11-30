package com.example.electricitybill;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    DataHelper dbHelper;

    TextView textViewMonth, textViewUnits, textViewTotal;
    TextView textViewRebate, textViewFinal;
    Button buttonBack, buttonDelete, buttonEdit;

    long billId;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);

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

        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnits = findViewById(R.id.textViewUnits);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonBack = findViewById(R.id.buttonBack);
        buttonEdit = findViewById(R.id.buttonEdit);

        buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        ViewBillActivity.this,
                        UpdateBillActivity.class
                );

                intent.putExtra("bill_id", billId);

                startActivity(intent);
            }
        });

        buttonDelete = findViewById(R.id.buttonDelete);

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });

        // Get the ID sent by HistoryActivity.
        billId = getIntent().getLongExtra("bill_id", -1);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        if (billId == -1) {
            Toast.makeText(
                    this,
                    "No bill selected.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1) {
            loadBill();
        }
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

                    long totalSen = (totalMillis + 5) / 10;

                    textViewMonth.setText(
                            "Month: " + months[month]
                    );

                    textViewUnits.setText(
                            "Electricity used: " + units + " kWh"
                    );

                    textViewTotal.setText(
                            "Total charges: " + formatMoney(totalSen)
                    );

                    textViewRebate.setText(
                            "Rebate: " + rebate + "%"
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
                    "Unable to load bill details.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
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

    private void confirmDelete() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Delete Bill");
        builder.setMessage("Are you sure you want to delete this bill?");

        builder.setNegativeButton("Cancel", null);

        builder.setPositiveButton(
                "Delete",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        try {
                            SQLiteDatabase db =
                                    dbHelper.getWritableDatabase();

                            int deletedRows = db.delete(
                                    "bills",
                                    "id = ?",
                                    new String[]{String.valueOf(billId)}
                            );

                            if (deletedRows > 0) {
                                Toast.makeText(
                                        ViewBillActivity.this,
                                        "Bill deleted successfully.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();
                            } else {
                                Toast.makeText(
                                        ViewBillActivity.this,
                                        "Bill not found.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } catch (SQLiteException e) {
                            Toast.makeText(
                                    ViewBillActivity.this,
                                    "Unable to delete bill.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );

        builder.show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}