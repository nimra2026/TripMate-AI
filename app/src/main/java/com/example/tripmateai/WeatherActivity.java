
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

public class WeatherActivity extends Activity {

    private Spinner destinationSpinner;
    private Button checkWeatherButton;
    private LinearLayout resultLayout;
    private ProgressBar progressBar;

    // Change this IP to your computer's current IPv4 address.
    private static final String API_URL =
            "http://192.168.1.8:5000/api/weather?city=";

    private final String[] destinations = {
            "Select Destination",
            "Murree",
            "Hunza Valley",
            "Skardu",
            "Swat Valley",
            "Naran Kaghan",
            "Neelum Valley",
            "Fairy Meadows",
            "Malam Jabba",
            "Panjpeer Rocks",
            "Shogran Siri Paye"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(25, 30, 25, 30);
        mainLayout.setBackgroundColor(Color.rgb(248, 245, 236));

        scrollView.addView(mainLayout);

        TextView title = new TextView(this);
        title.setText("🌦 Weather & Travel");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(23, 63, 53));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        mainLayout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Check live weather information for your destination");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 15, 0, 25);
        mainLayout.addView(subtitle);

        TextView selectLabel = new TextView(this);
        selectLabel.setText("Select Your Destination");
        selectLabel.setTextSize(17);
        selectLabel.setTextColor(Color.rgb(23, 63, 53));
        selectLabel.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(selectLabel);

        destinationSpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                destinations
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        destinationSpinner.setAdapter(adapter);
        mainLayout.addView(destinationSpinner);

        // Get destination from MainActivity
        String selected = getIntent().getStringExtra("destination");

        if (selected != null && !selected.trim().isEmpty()) {
            int position = findDestinationPosition(selected);

            if (position > 0) {
                destinationSpinner.setSelection(position);
            }
        }

        checkWeatherButton = new Button(this);
        checkWeatherButton.setText("CHECK LIVE WEATHER");
        checkWeatherButton.setTextColor(Color.WHITE);

        checkWeatherButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(23, 63, 53)
                )
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        55
                );

        buttonParams.setMargins(0, 25, 0, 15);
        mainLayout.addView(checkWeatherButton, buttonParams);

        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.GONE);
        mainLayout.addView(progressBar);

        resultLayout = new LinearLayout(this);
        resultLayout.setOrientation(LinearLayout.VERTICAL);
        resultLayout.setPadding(20, 20, 20, 20);
        resultLayout.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams resultParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        resultParams.setMargins(0, 20, 0, 0);
        mainLayout.addView(resultLayout, resultParams);

        setContentView(scrollView);

        checkWeatherButton.setOnClickListener(v -> {

            int position =
                    destinationSpinner.getSelectedItemPosition();

            if (position == 0) {
                Toast.makeText(
                        this,
                        "Please select a destination",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            fetchWeather(destinations[position]);
        });
    }

    private int findDestinationPosition(String selected) {

        String value = selected.toLowerCase(Locale.ROOT);

        if (value.contains("kotli sattian")) return 9;
        if (value.contains("panjpeer")) return 9;
        if (value.contains("murree")) return 1;
        if (value.contains("hunza")) return 2;
        if (value.contains("skardu")) return 3;
        if (value.contains("swat")) return 4;
        if (value.contains("naran")) return 5;
        if (value.contains("neelum")) return 6;
        if (value.contains("fairy")) return 7;
        if (value.contains("malam")) return 8;
        if (value.contains("shogran")) return 10;

        return 0;
    }

    private void fetchWeather(String destination) {

        resultLayout.removeAllViews();

        progressBar.setVisibility(View.VISIBLE);
        checkWeatherButton.setEnabled(false);
        checkWeatherButton.setText("FETCHING WEATHER...");

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                String encodedCity = URLEncoder.encode(
                        destination,
                        "UTF-8"
                );

                URL url = new URL(API_URL + encodedCity);

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                int responseCode = connection.getResponseCode();

                java.io.InputStream stream =
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                if (stream == null) {
                    throw new Exception(
                            "Server error: HTTP " + responseCode
                    );
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, "UTF-8")
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(response.toString());

                if (responseCode < 200 || responseCode >= 300) {
                    throw new Exception(
                            json.optString(
                                    "message",
                                    "HTTP error " + responseCode
                            )
                    );
                }

                if (!"success".equalsIgnoreCase(
                        json.optString("status"))) {

                    throw new Exception(
                            json.optString(
                                    "message",
                                    "Weather data unavailable"
                            )
                    );
                }

                JSONObject current = json.optJSONObject("current");

                if (current == null) {
                    throw new Exception(
                            "Invalid API response: current data missing"
                    );
                }

                String location = json.optString(
                        "location", destination
                );

                String country = json.optString("country", "");

                double temperature =
                        current.optDouble("temperature", 0);

                double feelsLike =
                        current.optDouble("feels_like", 0);

                double humidity =
                        current.optDouble("humidity", 0);

                double windSpeed =
                        current.optDouble("wind_speed", 0);

                double precipitation =
                        current.optDouble("precipitation", 0);

                String condition =
                        current.optString("condition", "Unknown");

                String weatherTime =
                        current.optString("time", "Not available");

                runOnUiThread(() -> {

                    resetButton();

                    displayWeather(
                            location,
                            country,
                            temperature,
                            feelsLike,
                            humidity,
                            windSpeed,
                            precipitation,
                            condition,
                            weatherTime
                    );
                });

            } catch (Exception e) {

                String errorMessage = e.getMessage();

                runOnUiThread(() -> {

                    resetButton();

                    showError(
                            errorMessage == null
                                    ? "Unable to connect to weather service"
                                    : errorMessage
                    );
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    private void resetButton() {
        progressBar.setVisibility(View.GONE);
        checkWeatherButton.setEnabled(true);
        checkWeatherButton.setText("CHECK LIVE WEATHER");
    }

    private void displayWeather(
            String location,
            String country,
            double temperature,
            double feelsLike,
            double humidity,
            double windSpeed,
            double precipitation,
            String condition,
            String weatherTime
    ) {

        resultLayout.removeAllViews();

        TextView heading = new TextView(this);
        heading.setText("📍 " + location + ", " + country);
        heading.setTextSize(22);
        heading.setTextColor(Color.rgb(23, 63, 53));
        heading.setTypeface(null, Typeface.BOLD);
        resultLayout.addView(heading);

        TextView liveLabel = new TextView(this);
        liveLabel.setText("● LIVE WEATHER DATA");
        liveLabel.setTextSize(13);
        liveLabel.setTextColor(Color.rgb(35, 135, 75));
        liveLabel.setPadding(0, 12, 0, 15);
        resultLayout.addView(liveLabel);

        TextView tempText = new TextView(this);
        tempText.setText(
                String.format(Locale.US, "%.1f°C", temperature)
        );
        tempText.setTextSize(42);
        tempText.setTextColor(Color.rgb(23, 63, 53));
        tempText.setTypeface(null, Typeface.BOLD);
        tempText.setGravity(Gravity.CENTER);
        resultLayout.addView(tempText);

        TextView conditionText = new TextView(this);
        conditionText.setText(condition);
        conditionText.setTextSize(20);
        conditionText.setTextColor(Color.DKGRAY);
        conditionText.setGravity(Gravity.CENTER);
        conditionText.setPadding(0, 5, 0, 20);
        resultLayout.addView(conditionText);

        addWeatherRow(
                "🌡 Feels Like",
                String.format(Locale.US, "%.1f°C", feelsLike)
        );

        addWeatherRow(
                "💧 Humidity",
                String.format(Locale.US, "%.0f%%", humidity)
        );

        addWeatherRow(
                "💨 Wind Speed",
                String.format(Locale.US, "%.1f km/h", windSpeed)
        );

        addWeatherRow(
                "🌧 Precipitation",
                String.format(Locale.US, "%.1f mm", precipitation)
        );

        addWeatherRow("🕒 Weather Time", weatherTime);

        TextView travelTip = new TextView(this);
        travelTip.setText(
                "\n✈ Travel Tip\n\n" +
                        "Check local weather conditions before starting " +
                        "your journey. Weather can change during mountain travel."
        );
        travelTip.setTextSize(15);
        travelTip.setTextColor(Color.DKGRAY);
        travelTip.setPadding(0, 15, 0, 5);
        resultLayout.addView(travelTip);
    }

    private void addWeatherRow(String label, String value) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 12, 0, 12);

        TextView left = new TextView(this);
        left.setText(label);
        left.setTextSize(15);
        left.setTextColor(Color.DKGRAY);

        TextView right = new TextView(this);
        right.setText(value);
        right.setTextSize(15);
        right.setTextColor(Color.rgb(23, 63, 53));
        right.setTypeface(null, Typeface.BOLD);
        right.setGravity(Gravity.END);

        row.addView(
                left,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        row.addView(
                right,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        resultLayout.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(230, 230, 230));

        resultLayout.addView(
                divider,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                )
        );
    }

    private void showError(String message) {

        resultLayout.removeAllViews();

        TextView error = new TextView(this);

        error.setText(
                "⚠ Weather Unavailable\n\n" +
                        message +
                        "\n\nPlease check your internet connection and try again."
        );

        error.setTextSize(16);
        error.setTextColor(Color.RED);
        error.setPadding(10, 15, 10, 15);

        resultLayout.addView(error);
    }
}
