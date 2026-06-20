package com.example.gestionnairenotes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private LinearLayout mainRoot, notesContainer, colorPalette;
    private ScrollView notesScrollView;
    private TextView titleText, emptyText;
    private EditText searchEditText;
    private Button addButton, favoriteButton, sortButton, darkModeButton;

    private DatabaseHelper databaseHelper;
    private boolean showFavoritesOnly = false;
    private boolean darkMode = false;
    private String sortMode = "NEW_FIRST";
    private String searchText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        mainRoot = findViewById(R.id.mainRoot);
        notesContainer = findViewById(R.id.notesContainer);
        colorPalette = findViewById(R.id.colorPalette);
        notesScrollView = findViewById(R.id.notesScrollView);
        titleText = findViewById(R.id.titleText);
        emptyText = findViewById(R.id.emptyText);
        searchEditText = findViewById(R.id.searchEditText);
        addButton = findViewById(R.id.addButton);
        favoriteButton = findViewById(R.id.favoriteButton);
        sortButton = findViewById(R.id.sortButton);
        darkModeButton = findViewById(R.id.darkModeButton);

        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        darkMode = preferences.getBoolean("dark_mode", false);
        applyTheme();

        addButton.setOnClickListener(v -> {
            if (colorPalette.getVisibility() == View.VISIBLE) {
                colorPalette.setVisibility(View.GONE);
            } else {
                colorPalette.setVisibility(View.VISIBLE);
            }
        });

        findViewById(R.id.colorGreen).setOnClickListener(v -> openCreateScreen("#219653"));
        findViewById(R.id.colorRed).setOnClickListener(v -> openCreateScreen("#EB5757"));
        findViewById(R.id.colorBlue).setOnClickListener(v -> openCreateScreen("#2F80ED"));
        findViewById(R.id.colorYellow).setOnClickListener(v -> openCreateScreen("#F2C94C"));
        findViewById(R.id.colorOrange).setOnClickListener(v -> openCreateScreen("#F2994A"));

        favoriteButton.setOnClickListener(v -> {
            showFavoritesOnly = !showFavoritesOnly;
            favoriteButton.setText(showFavoritesOnly ? "Tous" : "Favoris");
            loadNotes();
        });

        sortButton.setOnClickListener(v -> showSortMenu());

        darkModeButton.setOnClickListener(v -> {
            darkMode = !darkMode;
            getSharedPreferences("settings", MODE_PRIVATE)
                    .edit()
                    .putBoolean("dark_mode", darkMode)
                    .apply();
            applyTheme();
            loadNotes();
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchText = s.toString();
                loadNotes();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void openCreateScreen(String color) {
        Intent intent = new Intent(this, EditNoteActivity.class);
        intent.putExtra("color", color);
        startActivity(intent);
        colorPalette.setVisibility(View.GONE);
    }

    private void loadNotes() {
        notesContainer.removeAllViews();

        ArrayList<Note> notes = databaseHelper.getNotes(searchText, showFavoritesOnly, sortMode);

        if (notes.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            notesScrollView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            notesScrollView.setVisibility(View.VISIBLE);
        }

        for (Note note : notes) {
            addNoteView(note);
        }
    }

    private void addNoteView(Note note) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 16, 20, 16);
        card.setBackgroundColor(Color.parseColor(note.getColor()));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(note.getTitle() + (note.isFavorite() ? "  ★" : "  ☆"));
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView date = new TextView(this);
        date.setText(note.getDate());
        date.setTextSize(12);
        date.setTextColor(Color.BLACK);

        TextView content = new TextView(this);
        content.setText(note.getContent());
        content.setTextSize(14);
        content.setTextColor(Color.BLACK);
        content.setMaxLines(2);

        card.addView(title);
        card.addView(date);
        card.addView(content);

        final int[] clickCount = {0};
        Handler handler = new Handler();

        card.setOnClickListener(v -> {
            clickCount[0]++;

            handler.postDelayed(() -> {
                if (clickCount[0] == 1) {
                    Intent intent = new Intent(this, EditNoteActivity.class);
                    intent.putExtra("note_id", note.getId());
                    startActivity(intent);
                } else if (clickCount[0] == 2) {
                    databaseHelper.toggleFavorite(note.getId(), !note.isFavorite());
                    Toast.makeText(this, "Favori modifié", Toast.LENGTH_SHORT).show();
                    loadNotes();
                }
                clickCount[0] = 0;
            }, 250);
        });

        notesContainer.addView(card);
    }

    private void showSortMenu() {
        PopupMenu popupMenu = new PopupMenu(this, sortButton);

        popupMenu.getMenu().add("Date récente");
        popupMenu.getMenu().add("Date ancienne");
        popupMenu.getMenu().add("Titre A-Z");
        popupMenu.getMenu().add("Titre Z-A");

        popupMenu.setOnMenuItemClickListener(item -> {
            String selected = item.getTitle().toString();

            if (selected.equals("Date récente")) {
                sortMode = "NEW_FIRST";
            } else if (selected.equals("Date ancienne")) {
                sortMode = "OLD_FIRST";
            } else if (selected.equals("Titre A-Z")) {
                sortMode = "TITLE_ASC";
            } else {
                sortMode = "TITLE_DESC";
            }

            loadNotes();
            return true;
        });

        popupMenu.show();
    }

    private void applyTheme() {
        if (darkMode) {
            mainRoot.setBackgroundColor(Color.parseColor("#121212"));
            titleText.setTextColor(Color.WHITE);
            emptyText.setTextColor(Color.LTGRAY);
            searchEditText.setTextColor(Color.WHITE);
            searchEditText.setHintTextColor(Color.LTGRAY);
            searchEditText.setBackgroundColor(Color.parseColor("#1E1E1E"));
            darkModeButton.setText("Clair");
        } else {
            mainRoot.setBackgroundColor(Color.WHITE);
            titleText.setTextColor(Color.BLACK);
            emptyText.setTextColor(Color.parseColor("#828282"));
            searchEditText.setTextColor(Color.BLACK);
            searchEditText.setHintTextColor(Color.GRAY);
            searchEditText.setBackgroundColor(Color.parseColor("#EEEEEE"));
            darkModeButton.setText("Sombre");
        }
    }
}