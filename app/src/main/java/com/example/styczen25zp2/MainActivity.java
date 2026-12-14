package com.example.styczen25zp2;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int MIN_WASH_PROGRAM = 1;
    private static final int MAX_WASH_PROGRAM = 11;
    private static final long SIMULATION_INTERVAL_MS = 1500L;
    private static final long ONE_SECOND_MS = 1000L;

    private static final long[] PROGRAM_DURATIONS_SECONDS = {
            0L,
            900L,
            1800L,
            2700L,
            3600L,
            4500L,
            5400L,
            6300L,
            7200L,
            8100L,
            9000L,
            10800L
    };

    private EditText washNumberEditText;
    private Button confirmWashButton;
    private TextView washStatusTextView;
    private TextView washRemainingTimeTextView;

    private Button toggleVacuumButton;
    private TextView vacuumPowerStateTextView;
    private TextView vacuumStatusTextView;

    private CountDownTimer washerCountDownTimer;
    private boolean isVacuumRunning = false;
    private int batteryLevel = 100;
    private int cleaningMinutes = 0;

    private final Handler simulationHandler = new Handler(Looper.getMainLooper());
    private final Runnable vacuumSimulationRunnable = new Runnable() {
        @Override
        public void run() {
            if (isVacuumRunning) {
                cleaningMinutes++;
                batteryLevel = Math.max(0, batteryLevel - 2);
                updateVacuumStatusText();
                simulationHandler.postDelayed(this, SIMULATION_INTERVAL_MS);
            } else if (batteryLevel < 100) {
                batteryLevel = Math.min(100, batteryLevel + 5);
                updateVacuumStatusText();
                simulationHandler.postDelayed(this, SIMULATION_INTERVAL_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupWasherListener();
        setupVacuumListener();
    }

    private void initializeViews() {
        washNumberEditText = findViewById(R.id.washNumberEditText);
        confirmWashButton = findViewById(R.id.confirmWashButton);
        washStatusTextView = findViewById(R.id.washStatusTextView);
        washRemainingTimeTextView = findViewById(R.id.washRemainingTimeTextView);

        toggleVacuumButton = findViewById(R.id.toggleVacuumButton);
        vacuumPowerStateTextView = findViewById(R.id.vacuumPowerStateTextView);
        vacuumStatusTextView = findViewById(R.id.vacuumStatusTextView);
    }

    private void setupWasherListener() {
        confirmWashButton.setOnClickListener(view -> {
            String rawInput = washNumberEditText.getText().toString().trim();
            if (rawInput.isEmpty()) {
                return;
            }

            try {
                int washNumber = Integer.parseInt(rawInput);
                if (washNumber >= MIN_WASH_PROGRAM && washNumber <= MAX_WASH_PROGRAM) {
                    washStatusTextView.setText("Numer prania: " + washNumber);
                    startWasherCountdown(PROGRAM_DURATIONS_SECONDS[washNumber] * ONE_SECOND_MS);
                }
            } catch (NumberFormatException ignored) {
            }
        });
    }

    private void startWasherCountdown(long durationMillis) {
        if (washerCountDownTimer != null) {
            washerCountDownTimer.cancel();
        }

        updateRemainingTimeLabel(durationMillis);

        washerCountDownTimer = new CountDownTimer(durationMillis, ONE_SECOND_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateRemainingTimeLabel(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                washRemainingTimeTextView.setText("Pralka skończy za: 00:00:00 (zakończono)");
            }
        }.start();
    }

    private void updateRemainingTimeLabel(long millisUntilFinished) {
        long totalSeconds = Math.max(0L, millisUntilFinished / ONE_SECOND_MS);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;

        String formattedTime = String.format(
                Locale.getDefault(),
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );
        washRemainingTimeTextView.setText("Pralka skończy za: " + formattedTime);
    }

    private void setupVacuumListener() {
        toggleVacuumButton.setOnClickListener(view -> {
            isVacuumRunning = !isVacuumRunning;

            if (isVacuumRunning) {
                toggleVacuumButton.setText("Wyłącz");
                vacuumPowerStateTextView.setText("Odkurzacz włączony");
            } else {
                toggleVacuumButton.setText("Włącz");
                vacuumPowerStateTextView.setText("Odkurzacz wyłączony");
            }

            updateVacuumStatusText();
            simulationHandler.removeCallbacks(vacuumSimulationRunnable);
            simulationHandler.postDelayed(vacuumSimulationRunnable, SIMULATION_INTERVAL_MS);
        });
    }

    private void updateVacuumStatusText() {
        if (!isVacuumRunning && batteryLevel >= 100 && cleaningMinutes == 0) {
            vacuumStatusTextView.setText("Status: naładowany");
            return;
        }

        String stateDescription = isVacuumRunning ? "sprząta" : "ładowanie";
        vacuumStatusTextView.setText(
                "Status: " + stateDescription + " | Bateria: " + batteryLevel + "% | Czas: " + cleaningMinutes + " min"
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (washerCountDownTimer != null) {
            washerCountDownTimer.cancel();
        }
        simulationHandler.removeCallbacks(vacuumSimulationRunnable);
    }
}