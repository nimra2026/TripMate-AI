
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AIRecommendationActivity extends Activity {

    private static final String API_URL =
            "http://10.64.214.192:5000/api/ai/recommend";

    private EditText budgetInput;
    private TextView resultText;
    private Button recommendButton;

    private CheckBox nature, adventure, family,
            relaxation, mountains, lakes;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        buildScreen();
    }

    private void buildScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(Color.rgb(248, 245, 236));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 25);

        scrollView.addView(root);
        setContentView(scrollView);

        TextView title = new TextView(this);
        title.setText("TRIPMATE AI");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(23, 63, 53));
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("AI Smart Destination Recommendations");
        subtitle.setTextSize(19);
        subtitle.setTextColor(Color.rgb(49, 91, 77));
        subtitle.setTypeface(null, Typeface.BOLD);
        subtitle.setPadding(0, 15, 0, 8);
        root.addView(subtitle);

        TextView description = new TextView(this);
        description.setText(
                "Select your travel interests and enter your budget. " +
                        "Our custom AI engine will suggest destinations in Pakistan."
        );
        description.setTextSize(14);
        description.setTextColor(Color.DKGRAY);
        root.addView(description);

        TextView interestTitle = new TextView(this);
        interestTitle.setText("Select Your Interests");
        interestTitle.setTextSize(18);
        interestTitle.setTextColor(Color.rgb(23, 63, 53));
        interestTitle.setTypeface(null, Typeface.BOLD);
        interestTitle.setPadding(0, 25, 0, 10);
        root.addView(interestTitle);

        nature = addCheckBox("Nature");
        adventure = addCheckBox("Adventure");
        family = addCheckBox("Family");
        relaxation = addCheckBox("Relaxation");
        mountains = addCheckBox("Mountains");
        lakes = addCheckBox("Lakes");

        TextView budgetTitle = new TextView(this);
        budgetTitle.setText("Your Total Budget (PKR)");
        budgetTitle.setTextSize(17);
        budgetTitle.setTextColor(Color.rgb(23, 63, 53));
        budgetTitle.setTypeface(null, Typeface.BOLD);
        budgetTitle.setPadding(0, 20, 0, 8);
        root.addView(budgetTitle);

        budgetInput = new EditText(this);
        budgetInput.setHint("Example: 30000");
        budgetInput.setInputType(2);
        budgetInput.setSingleLine(true);
        budgetInput.setTextColor(Color.BLACK);
        budgetInput.setPadding(15, 12, 15, 12);
        budgetInput.setBackgroundColor(Color.WHITE);
        root.addView(budgetInput,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 55));

        recommendButton = new Button(this);
        recommendButton.setText("Get AI Recommendations");
        recommendButton.setTextColor(Color.WHITE);
        recommendButton.setAllCaps(false);
        recommendButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(23, 63, 53)));
        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 58);
        buttonParams.topMargin = 20;
        root.addView(recommendButton, buttonParams);

        TextView resultTitle = new TextView(this);
        resultTitle.setText("Your AI Recommendations");
        resultTitle.setTextSize(20);
        resultTitle.setTextColor(Color.rgb(23, 63, 53));
        resultTitle.setTypeface(null, Typeface.BOLD);
        resultTitle.setPadding(0, 25, 0, 10);
        root.addView(resultTitle);

        resultText = new TextView(this);
        resultText.setText("Your recommended destinations will appear here.");
        resultText.setTextSize(15);
        resultText.setTextColor(Color.DKGRAY);
        resultText.setPadding(15, 15, 15, 15);
        resultText.setBackgroundColor(Color.WHITE);
        root.addView(resultText);

        recommendButton.setOnClickListener(v -> getRecommendations());
    }

    private CheckBox addCheckBox(String label) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(label);
        checkBox.setTextSize(16);
        checkBox.setTextColor(Color.rgb(48, 58, 50));
        root.addView(checkBox);
        return checkBox;
    }

    private void getRecommendations() {

        String budgetText = budgetInput.getText().toString().trim();

        if (budgetText.isEmpty()) {
            budgetInput.setError("Please enter your budget");
            return;
        }

        double budget;

        try {
            budget = Double.parseDouble(budgetText);

            if (budget <= 0 || budget > 100000000) {
                budgetInput.setError("Enter a valid budget");
                return;
            }

        } catch (NumberFormatException e) {
            budgetInput.setError("Enter a valid number");
            return;
        }

        JSONArray interests = new JSONArray();

        if (nature.isChecked()) interests.put("Nature");
        if (adventure.isChecked()) interests.put("Adventure");
        if (family.isChecked()) interests.put("Family");
        if (relaxation.isChecked()) interests.put("Relaxation");
        if (mountains.isChecked()) interests.put("Mountains");
        if (lakes.isChecked()) interests.put("Lakes");

        if (interests.length() == 0) {
            Toast.makeText(this,
                    "Please select at least one interest",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        recommendButton.setEnabled(false);
        recommendButton.setText("Finding destinations...");
        resultText.setText("AI is analyzing your travel preferences...");

        final double selectedBudget = budget;

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type", "application/json");

                JSONObject requestData = new JSONObject();
                requestData.put("interests", interests);
                requestData.put("budget", selectedBudget);

                byte[] body = requestData.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body);
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream =
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                inputStream, StandardCharsets.UTF_8));

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                if (responseCode == 200 &&
                        jsonResponse.optString("status").equals("success")) {

                    JSONArray recommendations =
                            jsonResponse.getJSONArray("recommendations");

                    StringBuilder output = new StringBuilder();

                    if (recommendations.length() == 0) {
                        output.append(
                                "No destinations found within your budget. " +
                                        "Try increasing your budget."
                        );
                    } else {
                        for (int i = 0; i < recommendations.length(); i++) {

                            JSONObject item =
                                    recommendations.getJSONObject(i);

                            output.append("\n")
                                    .append(i + 1).append(". ")
                                    .append(item.optString("name"))
                                    .append("\n");

                            output.append("Estimated Budget: PKR ")
                                    .append(item.optInt("estimated_budget"))
                                    .append("\n");

                            output.append("Interest Match: ")
                                    .append(item.optDouble("match_score"))
                                    .append("%\n");

                            output.append("About: ")
                                    .append(item.optString("description"))
                                    .append("\n");

                            output.append("--------------------------\n");
                        }
                    }

                    showResult(output.toString());

                } else {
                    showResult(jsonResponse.optString(
                            "message", "Recommendation request failed."));
                }

            } catch (Exception e) {
                showResult(
                        "Could not connect to TripMate AI backend.\n\n" +
                                "Please check that Flask is running and your phone " +
                                "and computer are connected to the same Wi-Fi.\n\n" +
                                "Error: " + e.getMessage()
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> {
                    recommendButton.setEnabled(true);
                    recommendButton.setText("Get AI Recommendations");
                });
            }
        });
    }

    private void showResult(String message) {
        runOnUiThread(() -> resultText.setText(message));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
