package com.sameem.backgroundtaskwithhandler;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button startTaskButton;
    private ProgressBar progressBar;
    private TextView statusTextView;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        startTaskButton = findViewById(R.id.startTaskButton);
        progressBar = findViewById(R.id.progressBar);
        statusTextView = findViewById(R.id.statusTextView);

        // Initialize Handler on main thread
        mainHandler = new Handler(Looper.getMainLooper());

        // Initially hide progress bar
        progressBar.setVisibility(View.GONE);

        // Set button click listener
        startTaskButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startBackgroundTask();
            }
        });
    }

    private void startBackgroundTask() {
        // Disable button to prevent multiple clicks
        startTaskButton.setEnabled(false);
        
        // Show progress bar and update status
        progressBar.setProgress(0);
        progressBar.setVisibility(View.VISIBLE);
        statusTextView.setText(R.string.task_running);

        // Start background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // task (5 seconds) with progress updates
                    for (int i = 0; i <= 100; i++) {
                        Thread.sleep(50); // 50ms * 100 = 5000ms (5 seconds)
                        
                        final int progress = i;
                        // Update progress bar using Handler
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                progressBar.setProgress(progress);
                            }
                        });
                    }

                    // Use Handler to update UI from background thread
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            // Update UI on main thread
                            progressBar.setVisibility(View.GONE);
                            statusTextView.setText(R.string.task_completed);
                            startTaskButton.setEnabled(true);
                        }
                    });

                } catch (InterruptedException e) {
                    e.printStackTrace();
                    
                    // Handle interruption - update UI via Handler
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            statusTextView.setText(R.string.task_interrupted);
                            startTaskButton.setEnabled(true);
                        }
                    });
                }
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove any pending callbacks to prevent memory leaks
        if (mainHandler != null) {
            mainHandler.removeCallbacksAndMessages(null);
        }
    }
}

