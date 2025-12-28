package com.example.testinggithub;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private List<Sensor> sensorList;
    private Sensor selectedSensor;

    private ListView sensorListView;
    private TextView sensorDataValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sensorListView = findViewById(R.id.sensorListView);
        sensorDataValue = findViewById(R.id.sensorDataValue);

        // Initialize SensorManager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Get all available sensors
        sensorList = sensorManager.getSensorList(Sensor.TYPE_ALL);

        // Create list of sensor names for display
        ArrayList<String> sensorNames = new ArrayList<>();
        for (Sensor sensor : sensorList) {
            sensorNames.add(sensor.getName() + " (" + sensor.getVendor() + ")");
        }

        // Set adapter for ListView
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                sensorNames
        );
        sensorListView.setAdapter(adapter);

        // Handle sensor selection
        sensorListView.setOnItemClickListener((parent, view, position, id) -> {
            selectedSensor = sensorList.get(position);
            sensorDataValue.setText("Listening to " + selectedSensor.getName());

            // Register listener for selected sensor
            sensorManager.unregisterListener(this);
            sensorManager.registerListener(
                    this,
                    selectedSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor == selectedSensor) {

            StringBuilder data = new StringBuilder();

            for (int i = 0; i < event.values.length; i++) {
                data.append("Value ").append(i).append(": ")
                        .append(event.values[i]).append("\n");
            }

            sensorDataValue.setText(data.toString());
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not required for this lab
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (selectedSensor != null) {
            sensorManager.registerListener(
                    this,
                    selectedSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}