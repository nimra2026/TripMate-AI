
package com.example.tripmateai;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

import java.util.ArrayList;

public class ReviewActivity extends Activity {

    Spinner categorySpinner, ratingSpinner;
    EditText placeInput, reviewInput;
    TextView reviewsText;

    SharedPreferences preferences;
    ArrayList<String> reviews;

    LinearLayout reviewsContainer;

    String[] categories = {
            "Hotel",
            "Destination",
            "Transport"
    };

    String[] ratings = {
            "⭐ 1 - Poor",
            "⭐⭐ 2 - Fair",
            "⭐⭐⭐ 3 - Good",
            "⭐⭐⭐⭐ 4 - Very Good",
            "⭐⭐⭐⭐⭐ 5 - Excellent"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(
                "TripMateReviews", MODE_PRIVATE);

        reviews = new ArrayList<>();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 20);
        root.setBackgroundColor(Color.rgb(248, 247, 243));

        ScrollView scroll = new ScrollView(this);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("Ratings & Reviews");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(64, 87, 71));
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Share your travel experience with others.");
        subtitle.setTextSize(15);
        subtitle.setPadding(0, 6, 0, 20);
        content.addView(subtitle);

        addHeading(content, "Select Category");

        categorySpinner = addSpinner(content, categories);

        addHeading(content, "Hotel / Destination Name");

        placeInput = addInput(
                content, "Enter hotel or destination name");

        addHeading(content, "Give Your Rating");

        ratingSpinner = addSpinner(content, ratings);

        addHeading(content, "Write Your Review");

        reviewInput = new EditText(this);
        reviewInput.setHint("Write your experience here...");
        reviewInput.setMinLines(4);
        reviewInput.setGravity(
                android.view.Gravity.TOP | android.view.Gravity.START);
        reviewInput.setPadding(15, 12, 15, 12);

        content.addView(reviewInput);

        Button submitButton = new Button(this);
        submitButton.setText("Submit Review");
        submitButton.setAllCaps(false);
        content.addView(submitButton);

        addHeading(content, "Customer Reviews");

        reviewsContainer = new LinearLayout(this);
        reviewsContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(reviewsContainer);

        Button backButton = new Button(this);
        backButton.setText("Back to Home");
        backButton.setAllCaps(false);
        content.addView(backButton);

        submitButton.setOnClickListener(v -> submitReview());

        backButton.setOnClickListener(v -> finish());

        scroll.addView(content);
        root.addView(scroll);
        setContentView(root);

        displayReviews();
    }

    private void addHeading(LinearLayout layout, String text) {

        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextSize(18);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(Color.rgb(64, 87, 71));
        heading.setPadding(0, 17, 0, 8);

        layout.addView(heading);
    }

    private EditText addInput(
            LinearLayout layout, String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setPadding(15, 12, 15, 12);

        layout.addView(input);

        return input;
    }

    private Spinner addSpinner(
            LinearLayout layout, String[] options) {

        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        options);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinner.setAdapter(adapter);
        layout.addView(spinner);

        return spinner;
    }

    private void submitReview() {

        String place = placeInput.getText().toString().trim();

        String review = reviewInput.getText().toString().trim();

        if (place.isEmpty() || review.isEmpty()) {

            Toast.makeText(this,
                    "Please enter place name and review",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (review.length() < 5) {

            Toast.makeText(this,
                    "Please write a longer review",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String category =
                categorySpinner.getSelectedItem().toString();

        int rating = ratingSpinner.getSelectedItemPosition() + 1;

        String stars = getStars(rating);

        String reviewId = "RV" + System.currentTimeMillis();

        String reviewData =
                "ID: " + reviewId
                        + "\nCategory: " + category
                        + "\nPlace: " + place
                        + "\nRating: " + stars
                        + "\nReview: " + review;

        String oldData = preferences.getString(
                "reviews_list", "");

        String newData = reviewData
                + "\n------------------------------\n"
                + oldData;

        preferences.edit()
                .putString("reviews_list", newData)
                .apply();

        placeInput.setText("");
        reviewInput.setText("");

        ratingSpinner.setSelection(4);

        displayReviews();

        Toast.makeText(this,
                "Review submitted successfully!",
                Toast.LENGTH_LONG).show();
    }

    private String getStars(int rating) {

        StringBuilder stars = new StringBuilder();

        for (int i = 0; i < rating; i++) {
            stars.append("⭐");
        }

        return stars.toString();
    }

    private void displayReviews() {

        reviewsContainer.removeAllViews();

        String data = preferences.getString(
                "reviews_list", "");

        if (data.isEmpty()) {

            TextView empty = new TextView(this);
            empty.setText("No reviews available yet.");
            empty.setTextSize(15);

            reviewsContainer.addView(empty);

            return;
        }

        String[] items = data.split(
                "\\n------------------------------\\n");

        for (String item : items) {

            if (item.trim().isEmpty()) {
                continue;
            }

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(15, 15, 15, 15);
            card.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);

            params.setMargins(0, 8, 0, 8);

            TextView reviewText = new TextView(this);
            reviewText.setText(item);
            reviewText.setTextSize(15);
            reviewText.setTextColor(Color.DKGRAY);

            card.addView(reviewText);

            Button deleteButton = new Button(this);
            deleteButton.setText("Delete Review");
            deleteButton.setAllCaps(false);

            String currentItem = item;

            deleteButton.setOnClickListener(v -> {

                new AlertDialog.Builder(this)
                        .setTitle("Delete Review")
                        .setMessage("Are you sure you want to delete this review?")
                        .setNegativeButton("No", null)
                        .setPositiveButton("Yes", (dialog, which) -> {

                            deleteReview(currentItem);

                        })
                        .show();
            });

            card.addView(deleteButton);

            reviewsContainer.addView(card, params);
        }
    }

    private void deleteReview(String selectedReview) {

        String data = preferences.getString(
                "reviews_list", "");

        String[] items = data.split(
                "\\n------------------------------\\n");

        StringBuilder updatedData = new StringBuilder();

        for (String item : items) {

            if (!item.trim().equals(selectedReview.trim())
                    && !item.trim().isEmpty()) {

                updatedData.append(item)
                        .append("\n------------------------------\n");
            }
        }

        preferences.edit()
                .putString("reviews_list", updatedData.toString())
                .apply();

        displayReviews();

        Toast.makeText(this,
                "Review deleted successfully",
                Toast.LENGTH_SHORT).show();
    }
}

