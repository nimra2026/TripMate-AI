package com.example.tripmateai;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EmergencyActivity extends AppCompatActivity {

    private static final String PREF_NAME = "EmergencyContacts";
    private static final int REQUEST_CALL_PERMISSION = 1001;
    private static final long EMERGENCY_TIME = 2 * 60 * 1000;

    private Button btnSOS, btnStopAlarm, btnSaveContact;
    private Button btnCallContact, btnDeleteContact;

    private EditText etContactName, etContactNumber;

    private TextView tvSavedContact, tvCountdown, tvAlarmStatus;

    private SharedPreferences preferences;

    private CountDownTimer countDownTimer;
    private Handler handler;
    private ToneGenerator toneGenerator;

    private boolean alarmActive = false;
    private boolean pendingSOS = false;

    private final Runnable alarmRunnable = new Runnable() {
        @Override
        public void run() {
            if (alarmActive && toneGenerator != null) {
                toneGenerator.startTone(
                        ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                        1000
                );
                handler.postDelayed(this, 1500);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        handler = new Handler(Looper.getMainLooper());

        initializeViews();
        loadContact();

        btnSOS.setOnClickListener(v -> ensurePermissionThenActivateSOS());

        btnStopAlarm.setOnClickListener(v -> showStopPinDialog());

        btnSaveContact.setOnClickListener(v -> saveContact());

        btnCallContact.setOnClickListener(v -> callSavedContact());

        btnDeleteContact.setOnClickListener(v -> deleteContact());
    }

    private void initializeViews() {
        btnSOS = findViewById(R.id.btnSOS);
        btnStopAlarm = findViewById(R.id.btnStopAlarm);
        btnSaveContact = findViewById(R.id.btnSaveContact);
        btnCallContact = findViewById(R.id.btnCallContact);
        btnDeleteContact = findViewById(R.id.btnDeleteContact);

        etContactName = findViewById(R.id.etContactName);
        etContactNumber = findViewById(R.id.etContactNumber);

        tvSavedContact = findViewById(R.id.tvSavedContact);
        tvCountdown = findViewById(R.id.tvCountdown);
        tvAlarmStatus = findViewById(R.id.tvAlarmStatus);
    }

    // Check permission BEFORE starting SOS countdown
    private void ensurePermissionThenActivateSOS() {

        String number = preferences.getString("contact_number", "");

        if (number.isEmpty()) {
            Toast.makeText(this,
                    "Please save an emergency contact first.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (alarmActive) {
            Toast.makeText(this,
                    "SOS alarm is already active.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED) {

            activateSOS();

        } else {

            pendingSOS = true;

            new AlertDialog.Builder(this)
                    .setTitle("Call Permission")
                    .setMessage("TripMate AI needs phone-call permission so it can call your saved emergency contact when the SOS countdown finishes.")
                    .setPositiveButton("Allow", (dialog, which) -> {
                        ActivityCompat.requestPermissions(
                                this,
                                new String[]{Manifest.permission.CALL_PHONE},
                                REQUEST_CALL_PERMISSION
                        );
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {
                        pendingSOS = false;
                    })
                    .show();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults
        );

        if (requestCode == REQUEST_CALL_PERMISSION) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if (pendingSOS) {
                    pendingSOS = false;
                    activateSOS();
                }

            } else {
                pendingSOS = false;

                Toast.makeText(this,
                        "Call permission is required for automatic SOS calling.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void activateSOS() {

        String savedPin = preferences.getString("emergency_pin_hash", "");

        if (savedPin.isEmpty()) {
            showCreatePinDialog();
        } else {
            startEmergencyAlarm();
        }
    }

    private void showCreatePinDialog() {

        EditText pinInput = new EditText(this);
        pinInput.setHint("Create 4 to 8 digit PIN");
        pinInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create Emergency PIN")
                .setMessage("Create a PIN to stop the SOS alarm.")
                .setView(pinInput)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", (d, w) -> {})
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String pin = pinInput.getText().toString().trim();

                        if (pin.length() < 4 || pin.length() > 8) {
                            pinInput.setError("PIN must be 4 to 8 digits");
                            return;
                        }

                        preferences.edit()
                                .putString("emergency_pin_hash", hashPin(pin))
                                .apply();

                        dialog.dismiss();
                        startEmergencyAlarm();
                    });
        });

        dialog.show();
    }

    private void startEmergencyAlarm() {

        if (alarmActive) return;

        alarmActive = true;

        tvAlarmStatus.setText("SOS ACTIVE! Emergency countdown started.");
        tvAlarmStatus.setTextColor(Color.RED);

        btnSOS.setEnabled(false);

        tvCountdown.setText("02:00");

        try {
            toneGenerator = new ToneGenerator(
                    AudioManager.STREAM_ALARM,
                    100
            );

            handler.post(alarmRunnable);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Alarm sound could not start.",
                    Toast.LENGTH_SHORT).show();
        }

        countDownTimer = new CountDownTimer(EMERGENCY_TIME, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;

                tvCountdown.setText(
                        String.format("%02d:%02d", minutes, seconds)
                );
            }

            @Override
            public void onFinish() {

                tvCountdown.setText("00:00");

                if (alarmActive) {
                    handleEmergencyTimeout();
                }
            }

        }.start();
    }

    private void showStopPinDialog() {

        if (!alarmActive) {
            Toast.makeText(this,
                    "No active SOS alarm.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        EditText pinInput = new EditText(this);
        pinInput.setHint("Enter emergency PIN");
        pinInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );

        new AlertDialog.Builder(this)
                .setTitle("Stop Emergency Alarm")
                .setMessage("Enter your PIN to stop the alarm.")
                .setView(pinInput)
                .setPositiveButton("Stop", (dialog, which) -> {

                    String enteredPin = pinInput.getText().toString();

                    String savedHash = preferences.getString(
                            "emergency_pin_hash", ""
                    );

                    if (hashPin(enteredPin).equals(savedHash)) {
                        stopEmergencyAlarm();
                    } else {
                        Toast.makeText(this,
                                "Incorrect PIN!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void stopEmergencyAlarm() {

        if (!alarmActive) return;

        alarmActive = false;

        stopAlarmResources();

        tvCountdown.setText("02:00");
        tvAlarmStatus.setText("SOS alarm stopped.");
        tvAlarmStatus.setTextColor(Color.parseColor("#526B59"));

        btnSOS.setEnabled(true);
    }

    private void stopAlarmResources() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }

        handler.removeCallbacks(alarmRunnable);

        if (toneGenerator != null) {
            toneGenerator.stopTone();
            toneGenerator.release();
            toneGenerator = null;
        }
    }

    // Called automatically when the 2-minute countdown finishes
    private void handleEmergencyTimeout() {

        if (!alarmActive) return;

        String savedNumber = preferences.getString(
                "contact_number", ""
        );

        alarmActive = false;
        stopAlarmResources();

        btnSOS.setEnabled(true);

        if (savedNumber.isEmpty()) {
            tvCountdown.setText("00:00");
            tvAlarmStatus.setText("No emergency contact is saved.");

            new AlertDialog.Builder(this)
                    .setTitle("Emergency Contact Missing")
                    .setMessage("Please save an emergency contact.")
                    .setPositiveButton("OK", null)
                    .show();

            return;
        }

        tvCountdown.setText("00:00");
        tvAlarmStatus.setText("SOS countdown completed. Calling saved contact...");

        makeDirectCall(savedNumber);
    }

    private void makeDirectCall(String number) {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
        ) != PackageManager.PERMISSION_GRANTED) {

            tvAlarmStatus.setText("Call permission is not available.");

            Toast.makeText(this,
                    "Please grant phone-call permission in app settings.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {
            Intent callIntent = new Intent(
                    Intent.ACTION_CALL,
                    Uri.parse("tel:" + Uri.encode(number))
            );

            startActivity(callIntent);

        } catch (SecurityException e) {

            tvAlarmStatus.setText("Unable to place emergency call.");

            Toast.makeText(this,
                    "Phone call permission error.",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {

            tvAlarmStatus.setText("Unable to start the call.");

            Toast.makeText(this,
                    "Calling is not available on this device.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void saveContact() {

        String name = etContactName.getText().toString().trim();
        String number = etContactNumber.getText().toString().trim();

        if (name.isEmpty() || number.isEmpty()) {
            Toast.makeText(this,
                    "Enter contact name and phone number.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        preferences.edit()
                .putString("contact_name", name)
                .putString("contact_number", number)
                .apply();

        loadContact();

        Toast.makeText(this,
                "Emergency contact saved.",
                Toast.LENGTH_SHORT).show();
    }

    private void loadContact() {

        String name = preferences.getString("contact_name", "");
        String number = preferences.getString("contact_number", "");

        if (name.isEmpty() || number.isEmpty()) {
            tvSavedContact.setText("No contact saved");
        } else {
            tvSavedContact.setText(
                    "Saved Contact: " + name + "\nPhone: " + number
            );

            etContactName.setText(name);
            etContactNumber.setText(number);
        }
    }

    private void callSavedContact() {

        String number = preferences.getString("contact_number", "");

        if (number.isEmpty()) {
            Toast.makeText(this,
                    "No contact saved.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Manual call opens the normal phone dialer
        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + Uri.encode(number))
        );

        startActivity(intent);
    }

    private void deleteContact() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete the saved emergency contact?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    preferences.edit()
                            .remove("contact_name")
                            .remove("contact_number")
                            .apply();

                    etContactName.setText("");
                    etContactNumber.setText("");

                    loadContact();

                    Toast.makeText(this,
                            "Contact deleted.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String hashPin(String pin) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    pin.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b & 0xff));
            }

            return result.toString();

        } catch (Exception e) {
            return "";
        }
    }

    @Override
    protected void onDestroy() {

        if (alarmActive) {
            alarmActive = false;
            stopAlarmResources();
        }

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}