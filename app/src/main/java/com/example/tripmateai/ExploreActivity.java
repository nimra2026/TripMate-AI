
package com.example.tripmateai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ExploreActivity extends Activity {

    LinearLayout list;
    EditText searchInput;
    TextView countText;

    SharedPreferences preferencesStore;

    boolean favouritesOnly = false;
    String selectedCategory = "All";

    ArrayList<Destination> destinations = new ArrayList<>();

    String[] categories = {
            "All", "Mountains", "Valleys",
            "Lakes", "Adventure", "Historical"
    };

    static class Destination {

        String name;
        String category;
        String description;
        String bestTime;
        String attractions;
        String nearby;

        Destination(String name, String category,
                    String description, String bestTime,
                    String attractions, String nearby) {

            this.name = name;
            this.category = category;
            this.description = description;
            this.bestTime = bestTime;
            this.attractions = attractions;
            this.nearby = nearby;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferencesStore = getSharedPreferences(
                "TripMateFavourites", MODE_PRIVATE);

        addDestinations();
        createScreen();
        showDestinations();
    }

    private void addDestinations() {

        destinations.add(new Destination(
                "Murree", "Mountains",
                "A popular hill station known for its beautiful scenery.",
                "May to September",
                "Mall Road, Kashmir Point, Pindi Point",
                "Patriata, Bhurban"
        ));

        destinations.add(new Destination(
                "Hunza Valley", "Valleys",
                "A beautiful valley famous for mountain views and culture.",
                "April to October",
                "Baltit Fort, Altit Fort, Attabad Lake",
                "Passu Cones, Gulmit"
        ));

        destinations.add(new Destination(
                "Skardu", "Lakes",
                "A scenic destination surrounded by mountains and lakes.",
                "May to September",
                "Shangrila Lake, Upper Kachura Lake, Shigar Fort",
                "Khaplu, Deosai"
        ));

        destinations.add(new Destination(
                "Swat Valley", "Valleys",
                "Known for green landscapes, rivers and waterfalls.",
                "April to October",
                "Malam Jabba, Fizagat Park, Bahrain",
                "Kalam, Mahodand Lake"
        ));

        destinations.add(new Destination(
                "Neelum Valley", "Valleys",
                "A beautiful valley with rivers, forests and mountains.",
                "May to September",
                "Keran, Sharda, Arang Kel",
                "Ratti Gali Lake, Kel"
        ));

        destinations.add(new Destination(
                "Fairy Meadows", "Adventure",
                "A famous mountain destination with views of Nanga Parbat.",
                "June to September",
                "Fairy Meadows, Nanga Parbat viewpoints",
                "Raikot Bridge, Tato"
        ));

        destinations.add(new Destination(
                "Naran Kaghan", "Valleys",
                "A popular tourist area with rivers, mountains and lakes.",
                "May to September",
                "Saif-ul-Malook Lake, Lulusar Lake, Babusar Top",
                "Jalkhad, Batakundi"
        ));

        destinations.add(new Destination(
                "Shogran Siri Paye", "Mountains",
                "A peaceful mountain destination with green meadows.",
                "May to September",
                "Siri Paye Meadows, Shogran",
                "Kiwai Waterfall, Kaghan"
        ));

        destinations.add(new Destination(
                "Malam Jabba", "Adventure",
                "A mountain resort known for winter sports and scenery.",
                "December to March for snow activities; summer for sightseeing",
                "Ski Resort, Chairlift, scenic viewpoints",
                "Swat Valley, Mingora"
        ));

        destinations.add(new Destination(
                "Panjpeer Rocks", "Adventure",
                "A scenic rocky landscape and viewpoint in Punjab.",
                "March to October",
                "Panjpeer Rocks, mountain viewpoints",
                "Kahuta, Kotli Sattian"
        ));
    }

    private void createScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 25, 20, 15);
        root.setBackgroundColor(Color.rgb(248, 247, 243));

        TextView title = new TextView(this);
        title.setText("Explore Pakistan");
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(64, 87, 71));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Discover beautiful destinations");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(0, 5, 0, 12);
        root.addView(subtitle);

        searchInput = new EditText(this);
        searchInput.setHint("Search destinations...");
        searchInput.setSingleLine(true);
        searchInput.setPadding(15, 10, 15, 10);

        root.addView(searchInput);

        HorizontalScrollView categoryScroll =
                new HorizontalScrollView(this);

        LinearLayout categoryLayout =
                new LinearLayout(this);

        categoryLayout.setOrientation(LinearLayout.HORIZONTAL);

        for (String category : categories) {

            Button button = new Button(this);
            button.setText(category);
            button.setAllCaps(false);
            button.setTextSize(12);

            button.setOnClickListener(v -> {
                selectedCategory = category;
                showDestinations();
            });

            categoryLayout.addView(button);
        }

        categoryScroll.addView(categoryLayout);
        root.addView(categoryScroll);

        Button favouriteButton = new Button(this);
        favouriteButton.setText("Show My Favourites");
        favouriteButton.setAllCaps(false);

        favouriteButton.setOnClickListener(v -> {

            favouritesOnly = !favouritesOnly;

            if (favouritesOnly) {
                favouriteButton.setText("Show All Destinations");
            } else {
                favouriteButton.setText("Show My Favourites");
            }

            showDestinations();
        });

        root.addView(favouriteButton);

        countText = new TextView(this);
        countText.setTextSize(14);
        countText.setTextColor(Color.DKGRAY);
        countText.setPadding(0, 8, 0, 8);
        root.addView(countText);

        ScrollView scrollView = new ScrollView(this);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 10, 0, 15);

        scrollView.addView(list);

        root.addView(scrollView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0, 1
                ));

        Button back = new Button(this);
        back.setText("Back to Home");
        back.setAllCaps(false);
        back.setOnClickListener(v -> finish());

        root.addView(back);

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                showDestinations();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        setContentView(root);
    }

    private void showDestinations() {

        list.removeAllViews();

        String query = searchInput.getText()
                .toString().trim().toLowerCase();

        int count = 0;

        for (Destination place : destinations) {

            boolean matchesSearch =
                    place.name.toLowerCase().contains(query);

            boolean matchesCategory =
                    selectedCategory.equals("All") ||
                            place.category.equals(selectedCategory);

            boolean isFavourite = isFavourite(place.name);

            boolean matchesFavourite =
                    !favouritesOnly || isFavourite;

            if (matchesSearch && matchesCategory &&
                    matchesFavourite) {

                addDestinationCard(place, isFavourite);
                count++;
            }
        }

        countText.setText(
                count + " destinations found"
        );

        if (count == 0) {

            TextView empty = new TextView(this);
            empty.setText("No destinations found.");
            empty.setTextSize(17);
            empty.setPadding(10, 30, 10, 30);

            list.addView(empty);
        }
    }

    private void addDestinationCard(
            Destination place, boolean favourite) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 15, 18, 15);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(18);
        background.setStroke(1, Color.rgb(220, 220, 220));

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 7, 0, 12);

        TextView name = new TextView(this);
        name.setText(place.name);
        name.setTextSize(20);
        name.setTypeface(null, Typeface.BOLD);
        name.setTextColor(Color.rgb(64, 87, 71));

        card.addView(name);

        TextView category = new TextView(this);
        category.setText("Category: " + place.category);
        category.setTextSize(13);
        category.setTextColor(Color.DKGRAY);
        category.setPadding(0, 5, 0, 8);

        card.addView(category);

        TextView description = new TextView(this);
        description.setText(place.description);
        description.setTextSize(14);
        description.setTextColor(Color.DKGRAY);

        card.addView(description);

        Button details = new Button(this);
        details.setText("View Details");
        details.setAllCaps(false);

        details.setOnClickListener(v ->
                showDetails(place));

        card.addView(details);

        Button favouriteButton = new Button(this);
        favouriteButton.setText(
                favourite ? "Remove from Favourites"
                        : "Add to Favourites"
        );

        favouriteButton.setAllCaps(false);

        favouriteButton.setOnClickListener(v -> {

            toggleFavourite(place.name);
            showDestinations();

        });

        card.addView(favouriteButton);

        list.addView(card, cardParams);
    }

    private void showDetails(Destination place) {

        String details =
                "DESTINATION: " + place.name +
                        "\n\nABOUT\n" + place.description +
                        "\n\nBEST TIME TO VISIT\n" + place.bestTime +
                        "\n\nPOPULAR ATTRACTIONS\n" + place.attractions +
                        "\n\nNEARBY PLACES\n" + place.nearby;

        new android.app.AlertDialog.Builder(this)
                .setTitle(place.name + " Details")
                .setMessage(details)
                .setPositiveButton("Open Google Maps",
                        (dialog, which) -> openMaps(place.name))
                .setNegativeButton("Close", null)
                .show();
    }

    private boolean isFavourite(String name) {

        Set<String> saved = preferencesStore.getStringSet(
                "favourites", new HashSet<>());

        return saved.contains(name);
    }

    private void toggleFavourite(String name) {

        Set<String> saved = new HashSet<>(
                preferencesStore.getStringSet(
                        "favourites", new HashSet<>()));

        if (saved.contains(name)) {
            saved.remove(name);
        } else {
            saved.add(name);
        }

        preferencesStore.edit()
                .putStringSet("favourites", saved)
                .apply();

        Toast.makeText(this,
                saved.contains(name)
                        ? "Added to Favourites"
                        : "Removed from Favourites",
                Toast.LENGTH_SHORT).show();
    }

    private void openMaps(String place) {

        String query = place + ", Pakistan";

        Uri uri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query="
                        + Uri.encode(query)
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        startActivity(intent);
    }
}
