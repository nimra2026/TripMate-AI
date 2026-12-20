
package com.example.tripmateai;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvCreateAccount;

    private SessionManager sessionManager;

    private static final String API_URL =
            "http://192.168.1.5:5000/api/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        if (sessionManager.isLoggedIn()) {
            showBiometricPrompt();
        }

        btnLogin.setOnClickListener(v -> loginUser());

        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    SignupActivity.class
            );
            startActivity(intent);
        });
    }

    // BIOMETRIC / DEVICE SCREEN LOCK
    private void showBiometricPrompt() {

        Executor executor = ContextCompat.getMainExecutor(this);

        BiometricPrompt biometricPrompt =
                new BiometricPrompt(
                        this,
                        executor,
                        new BiometricPrompt.AuthenticationCallback() {

                            @Override
                            public void onAuthenticationSucceeded(
                                    BiometricPrompt.AuthenticationResult result) {

                                super.onAuthenticationSucceeded(result);
                                openHomeScreen();
                            }

                            @Override
                            public void onAuthenticationError(
                                    int errorCode,
                                    CharSequence errString) {

                                super.onAuthenticationError(
                                        errorCode,
                                        errString
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Please login with your password.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                            @Override
                            public void onAuthenticationFailed() {

                                super.onAuthenticationFailed();

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Authentication not recognized.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                );

        BiometricPrompt.PromptInfo promptInfo =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("TripMate AI Authentication")
                        .setSubtitle("Verify your identity to continue")
                        .setDescription(
                                "Use fingerprint or your device screen lock."
                        )
                        .setDeviceCredentialAllowed(true)
                        .build();

        biometricPrompt.authenticate(promptInfo);
    }

    // LOGIN VALIDATION
    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("PLEASE WAIT...");

        new Thread(() -> {

            HttpURLConnection connection = null;
            boolean serverResponded = false;

            try {

                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("email", email);
                jsonObject.put("password", password);

                byte[] data = jsonObject.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(data);
                    outputStream.flush();
                }

                int responseCode = connection.getResponseCode();
                serverResponded = true;

                InputStream inputStream =
                        (responseCode >= 200 && responseCode < 400)
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {

                    try (BufferedReader reader =
                                 new BufferedReader(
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

                JSONObject responseObject =
                        new JSONObject(response.toString());

                String status =
                        responseObject.optString("status", "");

                if (responseCode >= 200
                        && responseCode < 300
                        && status.equalsIgnoreCase("success")) {

                    // Save credentials for offline login
                    sessionManager.saveOfflineCredential(email, password);

                    // Save active login session
                    sessionManager.saveLogin(email);

                    runOnUiThread(() -> {

                        resetLoginButton();

                        Toast.makeText(
                                LoginActivity.this,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();

                        openHomeScreen();
                    });

                } else {

                    String message = responseObject.optString(
                            "message",
                            "Invalid email or password."
                    );

                    runOnUiThread(() -> {

                        resetLoginButton();

                        Toast.makeText(
                                LoginActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            } catch (Exception e) {

                // OFFLINE LOGIN
                if (!serverResponded) {

                    boolean offlineValid =
                            sessionManager.verifyOfflineCredential(
                                    email,
                                    password
                            );

                    if (offlineValid) {

                        sessionManager.saveLogin(email);

                        runOnUiThread(() -> {

                            resetLoginButton();

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Offline login successful!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            openHomeScreen();
                        });

                    } else {

                        runOnUiThread(() -> {

                            resetLoginButton();

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Connection error or incorrect offline credentials.",
                                    Toast.LENGTH_LONG
                            ).show();
                        });
                    }

                } else {

                    runOnUiThread(() -> {

                        resetLoginButton();

                        Toast.makeText(
                                LoginActivity.this,
                                "Server response could not be processed.",
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // RESET LOGIN BUTTON
    private void resetLoginButton() {

        btnLogin.setEnabled(true);
        btnLogin.setText("LOGIN");
    }

    // OPEN HOME SCREEN
    private void openHomeScreen() {

        Intent intent = new Intent(
                LoginActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
