package co.edu.unipiloto.stopwatch;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {


    private int seconds = 0;
    private boolean running = false;
    private boolean wasRunning = false;


    private static final String KEY_SECONDS = "seconds";
    private static final String KEY_RUNNING = "running";
    private static final String KEY_WAS_RUNNING = "wasRunning";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Restaurar estado si existe
        if (savedInstanceState != null) {
            seconds = savedInstanceState.getInt(KEY_SECONDS, 0);
            running = savedInstanceState.getBoolean(KEY_RUNNING, false);
            wasRunning = savedInstanceState.getBoolean(KEY_WAS_RUNNING, false);
        }

        TextView timeView = findViewById(R.id.time_view);
        Button start = findViewById(R.id.button_start);
        Button stop = findViewById(R.id.button_stop);
        Button reset = findViewById(R.id.button_reset);

        start.setOnClickListener(v -> running = true);
        stop.setOnClickListener(v -> running = false);
        reset.setOnClickListener(v -> {
            running = false;
            seconds = 0;
        });

        runTimer(timeView);
    }

    private void runTimer(TextView timeView) {
        Handler handler = new Handler(Looper.getMainLooper());

        handler.post(new Runnable() {
            @Override
            public void run() {
                int hours = seconds / 3600;
                int minutes = (seconds % 3600) / 60;
                int secs = seconds % 60;

                String time = String.format(Locale.getDefault(),
                        "%d:%02d:%02d", hours, minutes, secs);
                timeView.setText(time);

                if (running) {
                    seconds++;
                }
                // reprograma el mismo Runnable para dentro de 1 segundo
                handler.postDelayed(this, 1000);
            }
        });
    }

    // Guarda el estado antes de destrucción/recreación
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SECONDS, seconds);
        outState.putBoolean(KEY_RUNNING, running);
        outState.putBoolean(KEY_WAS_RUNNING, wasRunning);
    }

    // Pausas y reanudaciones -> reflejan el ciclo de vida
    @Override
    protected void onPause() {
        super.onPause();
        wasRunning = running;
        running = false; // se pausa cuando la Activity ya no está al frente
    }

    @Override
    protected void onResume() {
        super.onResume();
        // si estaba corriendo antes de pausar, continúa
        if (wasRunning) running = true;
    }
}