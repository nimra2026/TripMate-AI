
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.app.AlertDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText searchDestination;
    private SessionManager sessionManager;

    private String selectedDestination = "Murree, Pakistan";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        searchDestination = findViewById(R.id.searchDestination);

        // Destination Buttons
        setupDestination(R.id.btnPanjpeer,
                "Panjpeer Rocks, Kotli Sattian, Pakistan");

        setupDestination(R.id.btnMurree, "Murree, Pakistan");
        setupDestination(R.id.btnHunza, "Hunza Valley, Pakistan");
        setupDestination(R.id.btnSkardu, "Skardu, Pakistan");
        setupDestination(R.id.btnFairy, "Fairy Meadows, Pakistan");
        setupDestination(R.id.btnNeelum, "Neelum Valley, Pakistan");
        setupDestination(R.id.btnSwat, "Swat Valley, Pakistan");
        setupDestination(R.id.btnNaran, "Naran Kaghan, Pakistan");
        setupDestination(R.id.btnShogran, "Shogran Siri Paye, Pakistan");
        setupDestination(R.id.btnMalam, "Malam Jabba, Pakistan");

        // Search Destination
        if (searchDestination != null) {
            searchDestination.setOnEditorActionListener(
                    (v, actionId, event) -> {

                        String destination =
                                searchDestination.getText().toString().trim();

                        if (destination.isEmpty()) {
                            showMessage("Please enter a destination");
                        } else {
                            selectedDestination = destination + ", Pakistan";
                            openMaps(selectedDestination);
                        }

                        return true;
                    });
        }

        // Bottom Navigation
        TextView navHome = findViewById(R.id.navHome);
        TextView navExplore = findViewById(R.id.navExplore);
        TextView navPlanner = findViewById(R.id.navPlanner);
        TextView navBookings = findViewById(R.id.navBookings);

        if (navHome != null) {
            navHome.setOnClickListener(v ->
                    showMessage("You are on Home"));
        }

        if (navExplore != null) {
            navExplore.setOnClickListener(v ->
                    startActivity(new Intent(this, ExploreActivity.class)));
        }

        if (navPlanner != null) {
            navPlanner.setOnClickListener(v ->
                    startActivity(new Intent(this, PlannerActivity.class)));
        }

        if (navBookings != null) {
            navBookings.setOnClickListener(v ->
                    startActivity(new Intent(this, BookingsActivity.class)));
        }

        // Reviews Button
        Button reviewButton = findViewById(R.id.btnReviews);

        if (reviewButton != null) {
            reviewButton.setOnClickListener(v ->
                    startActivity(new Intent(this, ReviewActivity.class)));
        }

        // AI Recommendations Button
        Button aiButton = findViewById(R.id.btnAIRecommendations);

        if (aiButton != null) {
            aiButton.setOnClickListener(v ->
                    startActivity(new Intent(
                            this, AIRecommendationActivity.class)));
        }

        // Weather Button
        Button weatherButton = findViewById(R.id.btnWeather);

        if (weatherButton != null) {
            weatherButton.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MainActivity.this,
                        WeatherActivity.class
                );

                intent.putExtra("destination", selectedDestination);
                startActivity(intent);
            });
        }

        // Emergency Help Button
        Button emergencyButton = findViewById(R.id.btnEmergency);

        if (emergencyButton != null) {
            emergencyButton.setOnClickListener(v ->
                    startActivity(new Intent(
                            this, EmergencyActivity.class)));
        }

        // Travel Diary Button
        Button diaryButton = findViewById(R.id.btnTravelDiary);

        if (diaryButton != null) {
            diaryButton.setOnClickListener(v ->
                    startActivity(new Intent(
                            this, TravelDiaryActivity.class)));
        }

        // Logout Button
        Button logoutButton = findViewById(R.id.btnLogout);

        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> confirmLogout());
        }
    }

    // Logout Confirmation
    private void confirmLogout() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logoutUser())
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    // Clear Session and Return to Login
    private void logoutUser() {

        sessionManager.logout();

        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    // Destination Setup
    private void setupDestination(int buttonId, String destination) {

        Button button = findViewById(buttonId);

        if (button != null) {
            button.setOnClickListener(v -> {
                selectedDestination = destination;
                showMessage("Selected: " + destination);
                openMaps(destination);
            });
        }
    }

    // Open Google Maps
    private void openMaps(String destination) {

        Uri uri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=" +
                        Uri.encode(destination)
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        try {
            startActivity(intent);
        } catch (Exception e) {
            showMessage("Unable to open Google Maps");
        }
    }

    // Show Toast Message
    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
