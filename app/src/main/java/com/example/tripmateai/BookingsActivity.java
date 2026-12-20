
package com.example.tripmateai;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;

public class BookingsActivity extends Activity {

    EditText nameInput, destinationInput, dateInput;
    EditText personsInput, checkInInput, checkOutInput;

    Spinner bookingTypeSpinner, hotelSpinner;
    Spinner roomSpinner, transportSpinner;

    TextView fareText, savedBookings;

    SharedPreferences preferences;

    ArrayList<String> bookingList = new ArrayList<>();

    String[] bookingTypes = {"Hotel Booking", "Transport Booking"};
    String[] hotels = {
            "Pearl Continental",
            "Serena Hotel",
            "Hotel One",
            "Local Guest House"
    };

    String[] rooms = {
            "Standard Room",
            "Deluxe Room",
            "Family Room"
    };

    String[] transportTypes = {
            "Bus",
            "Train",
            "Car Rental"
    };

    int estimatedFare = 0;

    LinearLayout hotelSection, transportSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences(
                "TripMateBookings", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 20);
        root.setBackgroundColor(Color.rgb(248, 247, 243));

        ScrollView scroll = new ScrollView(this);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("Hotel & Transport Booking");
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(64, 87, 71));
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Book your travel services easily");
        subtitle.setTextSize(15);
        subtitle.setPadding(0, 6, 0, 18);
        content.addView(subtitle);

        addHeading(content, "Personal Information");

        nameInput = addInput(content, "Your full name");
        destinationInput = addInput(content, "Travel destination");

        personsInput = addInput(content, "Number of persons");
        personsInput.setInputType(2);

        addHeading(content, "Select Booking Type");

        bookingTypeSpinner = addSpinner(content, bookingTypes);

        hotelSection = new LinearLayout(this);
        hotelSection.setOrientation(LinearLayout.VERTICAL);

        addHeading(hotelSection, "Hotel Details");

        hotelSpinner = addSpinner(hotelSection, hotels);
        roomSpinner = addSpinner(hotelSection, rooms);

        checkInInput = addInput(
                hotelSection, "Check-in date (DD-MM-YYYY)");

        checkOutInput = addInput(
                hotelSection, "Check-out date (DD-MM-YYYY)");

        content.addView(hotelSection);

        transportSection = new LinearLayout(this);
        transportSection.setOrientation(LinearLayout.VERTICAL);

        addHeading(transportSection, "Transport Details");

        transportSpinner = addSpinner(
                transportSection, transportTypes);

        dateInput = addInput(
                transportSection, "Travel date (DD-MM-YYYY)");

        content.addView(transportSection);

        TextView fareHeading = new TextView(this);
        fareHeading.setText("Estimated Booking Fare");
        fareHeading.setTextSize(19);
        fareHeading.setTypeface(null, Typeface.BOLD);
        fareHeading.setTextColor(Color.rgb(64, 87, 71));
        fareHeading.setPadding(0, 20, 0, 5);
        content.addView(fareHeading);

        fareText = new TextView(this);
        fareText.setTextSize(17);
        fareText.setTextColor(Color.DKGRAY);
        content.addView(fareText);

        Button calculateButton = new Button(this);
        calculateButton.setText("Calculate Estimated Fare");
        calculateButton.setAllCaps(false);
        content.addView(calculateButton);

        Button submitButton = new Button(this);
        submitButton.setText("Confirm Booking");
        submitButton.setAllCaps(false);
        content.addView(submitButton);

        addHeading(content, "My Booking History");

        savedBookings = new TextView(this);
        savedBookings.setTextSize(15);
        savedBookings.setTextColor(Color.DKGRAY);
        content.addView(savedBookings);

        Button backButton = new Button(this);
        backButton.setText("Back to Home");
        backButton.setAllCaps(false);
        content.addView(backButton);

        bookingTypeSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (position == 0) {
                            hotelSection.setVisibility(View.VISIBLE);
                            transportSection.setVisibility(View.GONE);
                        } else {
                            hotelSection.setVisibility(View.GONE);
                            transportSection.setVisibility(View.VISIBLE);
                        }

                        estimatedFare = 0;
                        fareText.setText("Calculate fare to see estimate.");
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        calculateButton.setOnClickListener(v -> calculateFare());

        submitButton.setOnClickListener(v -> confirmBooking());

        backButton.setOnClickListener(v -> finish());

        scroll.addView(content);
        root.addView(scroll);
        setContentView(root);

        displayBookings();
    }

    private void addHeading(LinearLayout layout, String text) {

        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextSize(19);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(Color.rgb(64, 87, 71));
        heading.setPadding(0, 18, 0, 8);

        layout.addView(heading);
    }

    private EditText addInput(LinearLayout layout, String hint) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setPadding(15, 12, 15, 12);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 6, 0, 6);

        layout.addView(input, params);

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

    private void calculateFare() {

        String personsValue = personsInput.getText().toString().trim();

        if (personsValue.isEmpty()) {
            Toast.makeText(this,
                    "Enter number of persons first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int persons;

        try {
            persons = Integer.parseInt(personsValue);

            if (persons < 1 || persons > 100) {
                Toast.makeText(this,
                        "Enter persons between 1 and 100",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Invalid number of persons",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (bookingTypeSpinner.getSelectedItemPosition() == 0) {

            String checkIn = checkInInput.getText().toString().trim();
            String checkOut = checkOutInput.getText().toString().trim();

            if (checkIn.isEmpty() || checkOut.isEmpty()) {
                Toast.makeText(this,
                        "Enter check-in and check-out dates",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Demo estimate: one night per person.
            // Actual hotel rates are not connected.
            int roomCount = (persons + 1) / 2;
            estimatedFare = roomCount * 4500;

        } else {

            if (dateInput.getText().toString().trim().isEmpty()) {
                Toast.makeText(this,
                        "Enter travel date",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String transport = transportSpinner.getSelectedItem().toString();

            if (transport.equals("Bus")) {
                estimatedFare = persons * 1800;
            } else if (transport.equals("Train")) {
                estimatedFare = persons * 2500;
            } else {
                estimatedFare = persons * 5000;
            }
        }

        fareText.setText(
                "Estimated Total: PKR " + estimatedFare
                        + "\n\nNote: This is a sample estimate, not a live fare.");
    }

    private void confirmBooking() {

        String name = nameInput.getText().toString().trim();
        String destination = destinationInput.getText().toString().trim();
        String persons = personsInput.getText().toString().trim();

        if (name.isEmpty() || destination.isEmpty() || persons.isEmpty()) {
            Toast.makeText(this,
                    "Please fill all personal information",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (estimatedFare <= 0) {
            Toast.makeText(this,
                    "Please calculate fare first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String type = bookingTypeSpinner.getSelectedItem().toString();

        String details;

        if (type.equals("Hotel Booking")) {

            String checkIn = checkInInput.getText().toString().trim();
            String checkOut = checkOutInput.getText().toString().trim();

            if (checkIn.isEmpty() || checkOut.isEmpty()) {
                Toast.makeText(this,
                        "Enter hotel check-in and check-out dates",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            details = "Hotel: " + hotelSpinner.getSelectedItem()
                    + "\nRoom: " + roomSpinner.getSelectedItem()
                    + "\nCheck-in: " + checkIn
                    + "\nCheck-out: " + checkOut;

        } else {

            String travelDate = dateInput.getText().toString().trim();

            if (travelDate.isEmpty()) {
                Toast.makeText(this,
                        "Enter travel date",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            details = "Transport: " + transportSpinner.getSelectedItem()
                    + "\nTravel Date: " + travelDate;
        }

        String bookingId = "TM" + System.currentTimeMillis();

        String booking =
                "Booking ID: " + bookingId
                        + "\nType: " + type
                        + "\nName: " + name
                        + "\nDestination: " + destination
                        + "\nPersons: " + persons
                        + "\n" + details
                        + "\nEstimated Fare: PKR " + estimatedFare
                        + "\nStatus: Booking Request Saved"
                        + "\n------------------------------";

        String oldData = preferences.getString("booking_list", "");

        preferences.edit()
                .putString("booking_list", booking + "\n" + oldData)
                .apply();

        displayBookings();

        new AlertDialog.Builder(this)
                .setTitle("Booking Request Saved!")
                .setMessage(
                        "Your booking request has been saved successfully."
                                + "\n\nBooking ID: " + bookingId
                                + "\nEstimated Fare: PKR " + estimatedFare
                                + "\n\nThis is a demo request, not a confirmed hotel or transport reservation.")
                .setPositiveButton("OK", (dialog, which) -> {
                    nameInput.setText("");
                    destinationInput.setText("");
                    personsInput.setText("");
                    checkInInput.setText("");
                    checkOutInput.setText("");
                    dateInput.setText("");

                    estimatedFare = 0;
                    fareText.setText("Calculate fare to see estimate.");
                })
                .show();
    }

    private void displayBookings() {

        String data = preferences.getString("booking_list", "");

        if (data.isEmpty()) {
            savedBookings.setText("No bookings available yet.");
        } else {
            savedBookings.setText(data);
        }
    }
}
