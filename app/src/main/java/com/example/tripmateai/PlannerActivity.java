
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.text.NumberFormat;
import java.util.Locale;

public class PlannerActivity extends Activity {

    EditText destinationInput, daysInput, budgetInput, personsInput;
    Spinner travelerSpinner, preferenceSpinner;
    TextView result;

    String[] travelers = {
            "Solo", "Friends", "Family", "Couple"
    };

    String[] preferences = {
            "Nature", "Adventure", "Historical Places", "Relaxation"
    };

    private static final long HOTEL_RATE = 4500;
    private static final long TRANSPORT_RATE = 3000;
    private static final long FOOD_RATE = 1200;
    private static final long ACTIVITY_RATE = 800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 20);
        root.setBackgroundColor(Color.rgb(248, 247, 243));

        ScrollView scroll = new ScrollView(this);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("AI Trip Planner");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(64, 87, 71));
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Create your personalized travel itinerary");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(0, 5, 0, 20);
        content.addView(subtitle);

        destinationInput = addInput(content,
                "Enter destination (e.g. Murree)");

        daysInput = addInput(content,
                "Number of travel days");
        daysInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        budgetInput = addInput(content,
                "Your total budget in PKR");
        budgetInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        personsInput = addInput(content,
                "Number of travelers");
        personsInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        addLabel(content, "Who is travelling?");
        travelerSpinner = addSpinner(content, travelers);

        addLabel(content, "Choose your travel preference");
        preferenceSpinner = addSpinner(content, preferences);

        Button generate = new Button(this);
        generate.setText("Generate My Trip Plan");
        generate.setAllCaps(false);
        generate.setTextSize(16);
        generate.setTextColor(Color.WHITE);
        generate.setBackgroundColor(Color.rgb(64, 87, 71));

        content.addView(generate);

        result = new TextView(this);
        result.setTextSize(16);
        result.setTextColor(Color.rgb(48, 58, 50));
        result.setPadding(15, 20, 15, 20);
        result.setLineSpacing(7, 1);

        GradientDrawable resultBackground = new GradientDrawable();
        resultBackground.setColor(Color.WHITE);
        resultBackground.setCornerRadius(18);
        result.setBackground(resultBackground);

        content.addView(result);

        generate.setOnClickListener(v -> generatePlan());

        Button back = new Button(this);
        back.setText("Back to Home");
        back.setAllCaps(false);
        back.setOnClickListener(v -> finish());
        content.addView(back);

        scroll.addView(content);
        root.addView(scroll);

        setContentView(root);
    }

    private void addLabel(LinearLayout layout, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(16);
        label.setTypeface(null, Typeface.BOLD);
        label.setTextColor(Color.rgb(64, 87, 71));
        label.setPadding(0, 15, 0, 5);
        layout.addView(label);
    }

    private Spinner addSpinner(LinearLayout layout, String[] options) {
        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                options
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
        layout.addView(spinner);

        return spinner;
    }

    private EditText addInput(LinearLayout layout, String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setPadding(15, 12, 15, 12);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);
        layout.addView(input, params);

        return input;
    }

    private String formatPKR(long amount) {
        return NumberFormat.getNumberInstance(Locale.US)
                .format(amount);
    }

    private void generatePlan() {

        String destination =
                destinationInput.getText().toString().trim();

        String daysText =
                daysInput.getText().toString().trim();

        String budgetText =
                budgetInput.getText().toString().trim();

        String personsText =
                personsInput.getText().toString().trim();

        if (destination.isEmpty() ||
                daysText.isEmpty() ||
                budgetText.isEmpty() ||
                personsText.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            int days = Integer.parseInt(daysText);
            long budget = Long.parseLong(budgetText);
            int persons = Integer.parseInt(personsText);

            if (days < 1 || days > 15 ||
                    budget <= 0 ||
                    persons < 1 || persons > 50) {

                Toast.makeText(this,
                        "Enter valid days, budget and travelers",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String traveler =
                    travelerSpinner.getSelectedItem().toString();

            String preference =
                    preferenceSpinner.getSelectedItem().toString();

            // Estimated expense calculation

            int nights = Math.max(days - 1, 0);
            int rooms = (persons + 1) / 2;

            long hotel = (long) rooms * HOTEL_RATE * nights;

            long transport =
                    (long) persons * TRANSPORT_RATE;

            long food =
                    (long) persons * FOOD_RATE * days;

            long activities =
                    (long) persons * ACTIVITY_RATE * days;

            long totalExpense =
                    hotel + transport + food + activities;

            long remainingBudget = budget - totalExpense;

            StringBuilder plan = new StringBuilder();

            plan.append("YOUR PERSONALIZED TRIP PLAN\n\n");

            plan.append("Destination: ")
                    .append(destination).append("\n");

            plan.append("Duration: ")
                    .append(days).append(" days\n");

            plan.append("Travelers: ")
                    .append(persons).append(" persons\n");

            plan.append("Travel Type: ")
                    .append(traveler).append("\n");

            plan.append("Preference: ")
                    .append(preference).append("\n\n");

            plan.append("YOUR DAY-WISE ITINERARY\n\n");

            for (int i = 1; i <= days; i++) {

                plan.append("DAY ").append(i).append("\n");

                if (i == 1) {

                    plan.append("• Arrival at ")
                            .append(destination).append("\n");

                    plan.append("• Hotel check-in and rest\n");
                    plan.append("• Explore nearby places\n");

                } else if (i == days) {

                    plan.append("• Breakfast and free time\n");
                    plan.append("• Visit local markets\n");
                    plan.append("• Return journey\n");

                } else {

                    addActivities(plan, preference, traveler);
                }

                plan.append("\n");
            }

            plan.append("ESTIMATED EXPENSE BREAKDOWN\n\n");

            plan.append("Hotel: PKR ")
                    .append(formatPKR(hotel)).append("\n");

            plan.append("Transport: PKR ")
                    .append(formatPKR(transport)).append("\n");

            plan.append("Food: PKR ")
                    .append(formatPKR(food)).append("\n");

            plan.append("Activities: PKR ")
                    .append(formatPKR(activities)).append("\n");

            plan.append("------------------------------\n");

            plan.append("TOTAL ESTIMATED EXPENSE: PKR ")
                    .append(formatPKR(totalExpense)).append("\n\n");

            plan.append("YOUR TOTAL BUDGET: PKR ")
                    .append(formatPKR(budget)).append("\n");

            if (remainingBudget >= 0) {

                plan.append("REMAINING BUDGET: PKR ")
                        .append(formatPKR(remainingBudget));

            } else {

                plan.append("BUDGET EXCEEDED BY: PKR ")
                        .append(formatPKR(-remainingBudget));
            }

            plan.append("\n\nTRAVEL TIPS\n\n");

            plan.append("• Check weather before travelling.\n");
            plan.append("• Confirm hotel and transport availability.\n");
            plan.append("• Keep important documents with you.\n");
            plan.append("• Follow local safety guidelines.\n");

            plan.append("\nIMPORTANT NOTE\n");
            plan.append("These are approximate demo estimates, ");
            plan.append("not live market prices. Actual expenses ");
            plan.append("may vary by destination, season and availability.");

            result.setText(plan.toString());

            result.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {

            Toast.makeText(this,
                    "Please enter valid numbers",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void addActivities(
            StringBuilder plan,
            String preference,
            String traveler) {

        switch (preference) {

            case "Nature":
                plan.append("• Explore natural attractions\n");
                plan.append("• Enjoy scenic viewpoints\n");
                plan.append("• Photography and sightseeing\n");
                break;

            case "Adventure":
                plan.append("• Explore outdoor attractions\n");
                plan.append("• Enjoy suitable adventure activities\n");
                plan.append("• Discover new places\n");
                break;

            case "Historical Places":
                plan.append("• Visit historical landmarks\n");
                plan.append("• Explore cultural attractions\n");
                plan.append("• Learn about local history\n");
                break;

            case "Relaxation":
                plan.append("• Enjoy a peaceful morning\n");
                plan.append("• Explore relaxing locations\n");
                plan.append("• Spend leisure time\n");
                break;
        }

        if (traveler.equals("Family")) {
            plan.append("• Enjoy family-friendly activities\n");
        } else if (traveler.equals("Friends")) {
            plan.append("• Enjoy group sightseeing\n");
        } else if (traveler.equals("Couple")) {
            plan.append("• Explore peaceful scenic spots\n");
        } else {
            plan.append("• Enjoy independent exploration\n");
        }
    }
}
