package com.example.electricitybill;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.AdapterView;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    DataHelper dbHelper;
    ListView listViewBills;
    TextView textViewEmpty;
    Button buttonBack;

    ArrayList<String> billList;
    ArrayList<Long> billIds;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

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

        listViewBills = findViewById(R.id.listViewBills);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        buttonBack = findViewById(R.id.buttonBack);

        // Show this message when the list has no records.
        listViewBills.setEmptyView(textViewEmpty);

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonBack.setVisibility(View.GONE);

        BottomNavigationHelper.setup(
                this,
                BottomNavigationHelper.HISTORY
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Reload whenever this screen becomes visible.
        RefreshList();
    }

    public void RefreshList() {

        billList = new ArrayList<>();
        billIds = new ArrayList<>();


        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            String sql = "SELECT id, month, final_sen FROM bills " +
                    "ORDER BY month ASC, id DESC";

            try (Cursor cursor = db.rawQuery(sql, null)) {

                while (cursor.moveToNext()) {

                    long id = cursor.getLong(0);
                    int month = cursor.getInt(1);
                    long finalSen = cursor.getLong(2);

                    String finalCost = String.format(
                            Locale.US,
                            "RM %d.%02d",
                            finalSen / 100,
                            finalSen % 100
                    );

                    billList.add(
                            months[month] + "\n" + finalCost
                    );

                    // Store the ID at the same position as its display row.
                    billIds.add(id);
                }
            }

        } catch (SQLiteException e) {
            Toast.makeText(
                    this,
                    "Unable to load saved bills.",
                    Toast.LENGTH_LONG
            ).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        long selectedBillId = billIds.get(position);

                        Intent intent = new Intent(
                                HistoryActivity.this,
                                ViewBillActivity.class
                        );

                        intent.putExtra("bill_id", selectedBillId);

                        startActivity(intent);
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}