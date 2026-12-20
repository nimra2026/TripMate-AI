
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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

public class SignupActivity extends Activity {

    private EditText etName, etSignupEmail;
    private EditText etSignupPassword, etConfirmPassword;

    private Button btnCreateAccount;
    private TextView tvBackToLogin;

    private static final String API_URL =
            "http://192.168.1.8:5000/api/register";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etName = findViewById(R.id.etName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        if (etName == null || etSignupEmail == null ||
                etSignupPassword == null || etConfirmPassword == null ||
                btnCreateAccount == null || tvBackToLogin == null) {

            Toast.makeText(this,
                    "Signup layout error. Check XML IDs.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        btnCreateAccount.setOnClickListener(v -> createAccount());

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void createAccount() {

        String name = etName.getText().toString().trim();

        String email = etSignupEmail.getText().toString()
                .trim().toLowerCase();

        String password = etSignupPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            etName.setError("Enter your name");
            etName.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etSignupEmail.setError("Enter a valid email");
            etSignupEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etSignupPassword.setError(
                    "Password must contain at least 6 characters"
            );
            etSignupPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        btnCreateAccount.setEnabled(false);
        btnCreateAccount.setText("Creating Account...");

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
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                JSONObject json = new JSONObject();
                json.put("name", name);
                json.put("email", email);
                json.put("password", password);

                byte[] data = json.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(data);
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream =
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    inputStream,
                                    StandardCharsets.UTF_8
                            ))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                JSONObject result =
                        new JSONObject(response.toString());

                boolean success =
                        result.optString("status").equals("success");

                String message = result.optString(
                        "message",
                        "Account creation failed"
                );

                runOnUiThread(() -> {

                    btnCreateAccount.setEnabled(true);
                    btnCreateAccount.setText("Create Account");

                    if (success) {

                        Toast.makeText(
                                SignupActivity.this,
                                "Account created successfully!",
                                Toast.LENGTH_LONG
                        ).show();

                        Intent intent = new Intent(
                                SignupActivity.this,
                                LoginActivity.class
                        );

                        intent.putExtra("email", email);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(
                                SignupActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    btnCreateAccount.setEnabled(true);
                    btnCreateAccount.setText("Create Account");

                    Toast.makeText(
                            SignupActivity.this,
                            "Connection error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
