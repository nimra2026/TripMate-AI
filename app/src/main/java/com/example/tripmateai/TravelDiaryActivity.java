
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class TravelDiaryActivity extends Activity {

    private LinearLayout diaryLayout;
    private EditText titleInput, destinationInput, dateInput, notesInput;
    private SharedPreferences preferences;

    private final int darkGreen = Color.rgb(23, 63, 53);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("TravelDiary", MODE_PRIVATE);

        ScrollView scrollView = new ScrollView(this);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(22, 25, 22, 25);
        main.setBackgroundColor(Color.rgb(248, 245, 236));

        scrollView.addView(main);

        TextView heading = new TextView(this);
        heading.setText("📔 My Travel Diary");
        heading.setTextSize(27);
        heading.setTextColor(darkGreen);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);

        main.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Save your travel memories and experiences");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 12, 0, 25);

        main.addView(subtitle);

        addLabel(main, "Trip Title");

        titleInput = createInput("Enter trip title");
        main.addView(titleInput);

        addLabel(main, "Destination");

        destinationInput = createInput("Enter destination");
        main.addView(destinationInput);

        addLabel(main, "Travel Date");

        dateInput = createInput("Example: 14 December 2026");
        main.addView(dateInput);

        addLabel(main, "Your Memories");

        notesInput = createInput("Write about your travel experience...");
        notesInput.setMinLines(4);
        notesInput.setGravity(Gravity.TOP);
        notesInput.setSingleLine(false);
        main.addView(notesInput);

        Button saveButton = new Button(this);
        saveButton.setText("SAVE TRAVEL MEMORY");
        saveButton.setTextColor(Color.WHITE);
        saveButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(darkGreen)
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        buttonParams.setMargins(0, 20, 0, 20);
        main.addView(saveButton, buttonParams);

        TextView savedHeading = new TextView(this);
        savedHeading.setText("📚 My Saved Trips");
        savedHeading.setTextSize(21);
        savedHeading.setTextColor(darkGreen);
        savedHeading.setTypeface(null, Typeface.BOLD);
        savedHeading.setPadding(0, 15, 0, 15);

        main.addView(savedHeading);

        diaryLayout = new LinearLayout(this);
        diaryLayout.setOrientation(LinearLayout.VERTICAL);
        main.addView(diaryLayout);

        saveButton.setOnClickListener(v -> saveMemory());

        loadMemories();

        setContentView(scrollView);
    }

    private void addLabel(LinearLayout layout, String text) {

        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(16);
        label.setTypeface(null, Typeface.BOLD);
        label.setTextColor(darkGreen);
        label.setPadding(0, 12, 0, 5);

        layout.addView(label);
    }

    private EditText createInput(String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(15);
        input.setPadding(12, 10, 12, 10);
        input.setBackgroundColor(Color.WHITE);

        return input;
    }

    private void saveMemory() {

        String title = titleInput.getText().toString().trim();
        String destination = destinationInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String notes = notesInput.getText().toString().trim();

        if (title.isEmpty() || destination.isEmpty()
                || date.isEmpty() || notes.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            JSONArray memories = new JSONArray(
                    preferences.getString("memories", "[]")
            );

            JSONObject memory = new JSONObject();

            memory.put("title", title);
            memory.put("destination", destination);
            memory.put("date", date);
            memory.put("notes", notes);

            memories.put(memory);

            preferences.edit()
                    .putString("memories", memories.toString())
                    .apply();

            titleInput.setText("");
            destinationInput.setText("");
            dateInput.setText("");
            notesInput.setText("");

            loadMemories();

            Toast.makeText(
                    this,
                    "Travel memory saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to save memory",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void loadMemories() {

        diaryLayout.removeAllViews();

        try {

            JSONArray memories = new JSONArray(
                    preferences.getString("memories", "[]")
            );

            if (memories.length() == 0) {

                TextView empty = new TextView(this);
                empty.setText("No travel memories saved yet.");
                empty.setTextSize(15);
                empty.setTextColor(Color.GRAY);

                diaryLayout.addView(empty);
                return;
            }

            for (int i = memories.length() - 1; i >= 0; i--) {

                JSONObject memory = memories.getJSONObject(i);

                final int index = i;

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(16, 15, 16, 15);
                card.setBackgroundColor(Color.WHITE);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 0, 0, 15);

                diaryLayout.addView(card, params);

                TextView tripTitle = new TextView(this);
                tripTitle.setText("✈ " + memory.optString("title"));
                tripTitle.setTextSize(19);
                tripTitle.setTypeface(null, Typeface.BOLD);
                tripTitle.setTextColor(darkGreen);

                card.addView(tripTitle);

                addCardText(card,
                        "📍 " + memory.optString("destination"));

                addCardText(card,
                        "📅 " + memory.optString("date"));

                addCardText(card,
                        "📝 " + memory.optString("notes"));

                Button deleteButton = new Button(this);
                deleteButton.setText("DELETE MEMORY");
                deleteButton.setTextColor(Color.WHITE);
                deleteButton.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                Color.rgb(170, 55, 55)
                        )
                );

                card.addView(deleteButton);

                deleteButton.setOnClickListener(v ->
                        deleteMemory(index)
                );
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to load saved memories",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void addCardText(LinearLayout card, String text) {

        TextView detail = new TextView(this);
        detail.setText(text);
        detail.setTextSize(15);
        detail.setTextColor(Color.DKGRAY);
        detail.setPadding(0, 8, 0, 8);

        card.addView(detail);
    }

    private void deleteMemory(int index) {

        try {

            JSONArray oldMemories = new JSONArray(
                    preferences.getString("memories", "[]")
            );

            JSONArray newMemories = new JSONArray();

            for (int i = 0; i < oldMemories.length(); i++) {

                if (i != index) {
                    newMemories.put(oldMemories.getJSONObject(i));
                }
            }

            preferences.edit()
                    .putString("memories", newMemories.toString())
                    .apply();

            loadMemories();

            Toast.makeText(
                    this,
                    "Travel memory deleted",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to delete memory",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
