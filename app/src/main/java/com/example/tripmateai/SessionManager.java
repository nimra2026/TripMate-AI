
package com.example.tripmateai;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SessionManager {

    private static final String PREF_NAME = "TripMateSession";

    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";

    private static final String KEY_OFFLINE_EMAIL = "offline_email";
    private static final String KEY_OFFLINE_SALT = "offline_salt";
    private static final String KEY_OFFLINE_HASH = "offline_hash";

    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private final SharedPreferences preferences;

    public SessionManager(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // SAVE ACTIVE LOGIN SESSION
    public void saveLogin(String email) {

        preferences.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    // CHECK LOGIN SESSION
    public boolean isLoggedIn() {

        return preferences.getBoolean(
                KEY_IS_LOGGED_IN,
                false
        );
    }

    // GET USER EMAIL
    public String getEmail() {

        return preferences.getString(
                KEY_USER_EMAIL,
                ""
        );
    }

    // SAVE OFFLINE CREDENTIAL VERIFIER
    public void saveOfflineCredential(
            String email,
            String password
    ) throws Exception {

        byte[] salt = new byte[SALT_LENGTH];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);

        byte[] hash = generateHash(password, salt);

        preferences.edit()
                .putString(KEY_OFFLINE_EMAIL, email)
                .putString(KEY_OFFLINE_SALT, bytesToHex(salt))
                .putString(KEY_OFFLINE_HASH, bytesToHex(hash))
                .apply();
    }

    // VERIFY OFFLINE LOGIN
    public boolean verifyOfflineCredential(
            String email,
            String password
    ) {

        try {

            String savedEmail = preferences.getString(
                    KEY_OFFLINE_EMAIL,
                    ""
            );

            String savedSalt = preferences.getString(
                    KEY_OFFLINE_SALT,
                    ""
            );

            String savedHash = preferences.getString(
                    KEY_OFFLINE_HASH,
                    ""
            );

            if (savedEmail.isEmpty()
                    || savedSalt.isEmpty()
                    || savedHash.isEmpty()) {

                return false;
            }

            if (!savedEmail.equalsIgnoreCase(email)) {
                return false;
            }

            byte[] salt = hexToBytes(savedSalt);
            byte[] storedHash = hexToBytes(savedHash);

            byte[] enteredHash = generateHash(password, salt);

            return MessageDigest.isEqual(
                    storedHash,
                    enteredHash
            );

        } catch (Exception e) {

            return false;
        }
    }

    // GENERATE PASSWORD HASH
    private byte[] generateHash(
            String password,
            byte[] salt
    ) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA1"
                    );

            return factory.generateSecret(spec).getEncoded();

        } finally {

            spec.clearPassword();
        }
    }

    // CONVERT BYTES TO HEX
    private String bytesToHex(byte[] bytes) {

        StringBuilder result = new StringBuilder();

        for (byte b : bytes) {

            result.append(
                    String.format("%02x", b & 0xff)
            );
        }

        return result.toString();
    }

    // CONVERT HEX TO BYTES
    private byte[] hexToBytes(String hex) {

        int length = hex.length();

        if (length % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex");
        }

        byte[] data = new byte[length / 2];

        for (int i = 0; i < length; i += 2) {

            data[i / 2] = (byte) (
                    (Character.digit(hex.charAt(i), 16) << 4)
                            + Character.digit(hex.charAt(i + 1), 16)
            );
        }

        return data;
    }

    // LOGOUT
    public void logout() {

        preferences.edit()
                .remove(KEY_IS_LOGGED_IN)
                .remove(KEY_USER_EMAIL)
                .apply();
    }

    // CLEAR SAVED OFFLINE CREDENTIAL
    public void clearOfflineCredential() {

        preferences.edit()
                .remove(KEY_OFFLINE_EMAIL)
                .remove(KEY_OFFLINE_SALT)
                .remove(KEY_OFFLINE_HASH)
                .apply();
    }
}
