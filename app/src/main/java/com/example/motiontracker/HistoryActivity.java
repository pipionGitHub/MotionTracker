package com.example.motiontracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView txtHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        txtHistorial = findViewById(R.id.txtHistorial);
        Button btnEnviar = findViewById(R.id.btnEnviar);
        dbHelper = new DatabaseHelper(this);

        mostrarHistorial();

        btnEnviar.setOnClickListener(v -> {
            Intent i = new Intent(this, DataUploadService.class);
            ContextCompat.startForegroundService(this, i);
        });
    }

    private void mostrarHistorial() {
        Cursor cursor = dbHelper.getAllReadings();
        StringBuilder builder = new StringBuilder();
        while (cursor.moveToNext()) {
            builder.append("ID: ").append(cursor.getInt(0))
                    .append(" | X: ").append(cursor.getFloat(1))
                    .append(" Y: ").append(cursor.getFloat(2))
                    .append(" Z: ").append(cursor.getFloat(3))
                    .append("\n");
        }
        txtHistorial.setText(builder.toString());
        cursor.close();
    }
}
