package com.example.motiontracker;

import com.example.motiontracker.R;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView txtX, txtY, txtZ;
    private float x, y, z;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtX = findViewById(R.id.txtX);
        txtY = findViewById(R.id.txtY);
        txtZ = findViewById(R.id.txtZ);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        Button btnVer = findViewById(R.id.btnVer);

        dbHelper = new DatabaseHelper(this);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        btnRegistrar.setOnClickListener(v -> {
            long result = dbHelper.insertReading(x, y, z, System.currentTimeMillis());
            if (result != -1)
                Toast.makeText(this, "Lectura guardada", Toast.LENGTH_SHORT).show();
            else
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        });

        btnVer.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        x = event.values[0];
        y = event.values[1];
        z = event.values[2];
        txtX.setText(String.format("X: %.2f", x));
        txtY.setText(String.format("Y: %.2f", y));
        txtZ.setText(String.format("Z: %.2f", z));
    }

    @Override
    public void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
