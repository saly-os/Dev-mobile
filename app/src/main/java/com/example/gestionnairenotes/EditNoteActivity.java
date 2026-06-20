package com.example.gestionnairenotes;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditNoteActivity extends AppCompatActivity {
    private View editRoot, selectedColorView;
    private TextView formTitleText;
    private EditText titleEditText, contentEditText;
    private Button saveButton, deleteButton;

    private DatabaseHelper databaseHelper;
    private int noteId = -1;
    private boolean favorite = false;
    private String selectedColor = "#219653";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        databaseHelper = new DatabaseHelper(this);

        editRoot = findViewById(R.id.editRoot);
        selectedColorView = findViewById(R.id.selectedColorView);
        formTitleText = findViewById(R.id.formTitleText);
        titleEditText = findViewById(R.id.titleEditText);
        contentEditText = findViewById(R.id.contentEditText);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);

        selectedColor = getIntent().getStringExtra("color") != null
                ? getIntent().getStringExtra("color")
                : "#219653";

        noteId = getIntent().getIntExtra("note_id", -1);

        setupColors();
        applyTheme();

        if (noteId != -1) {
            loadExistingNote();
        } else {
            formTitleText.setText("Nouvelle note");
            deleteButton.setVisibility(View.GONE);
            selectedColorView.setBackgroundColor(Color.parseColor(selectedColor));
        }

        saveButton.setOnClickListener(v -> saveNote());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void setupColors() {
        findViewById(R.id.editColorGreen).setOnClickListener(v -> chooseColor("#219653"));
        findViewById(R.id.editColorRed).setOnClickListener(v -> chooseColor("#EB5757"));
        findViewById(R.id.editColorBlue).setOnClickListener(v -> chooseColor("#2F80ED"));
        findViewById(R.id.editColorYellow).setOnClickListener(v -> chooseColor("#F2C94C"));
        findViewById(R.id.editColorOrange).setOnClickListener(v -> chooseColor("#F2994A"));
    }

    private void chooseColor(String color) {
        selectedColor = color;
        selectedColorView.setBackgroundColor(Color.parseColor(selectedColor));
    }

    private void loadExistingNote() {
        Note note = databaseHelper.getNoteById(noteId);

        if (note == null) {
            Toast.makeText(this, "Note introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        formTitleText.setText("Modifier note");
        titleEditText.setText(note.getTitle());
        contentEditText.setText(note.getContent());
        selectedColor = note.getColor();
        favorite = note.isFavorite();
        selectedColorView.setBackgroundColor(Color.parseColor(selectedColor));
        deleteButton.setVisibility(View.VISIBLE);
    }

    private void saveNote() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir le titre et le contenu", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        if (noteId == -1) {
            Note note = new Note(title, content, selectedColor, date, false);
            databaseHelper.addNote(note);
            Toast.makeText(this, "Note créée", Toast.LENGTH_SHORT).show();
        } else {
            Note note = new Note(noteId, title, content, selectedColor, date, favorite);
            databaseHelper.updateNote(note);
            Toast.makeText(this, "Note modifiée", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la note")
                .setMessage("Voulez-vous vraiment supprimer cette note ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    databaseHelper.deleteNote(noteId);
                    Toast.makeText(this, "Note supprimée", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void applyTheme() {
        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        boolean darkMode = preferences.getBoolean("dark_mode", false);

        if (darkMode) {
            editRoot.setBackgroundColor(Color.parseColor("#121212"));
            formTitleText.setTextColor(Color.WHITE);
            titleEditText.setTextColor(Color.WHITE);
            titleEditText.setHintTextColor(Color.LTGRAY);
            titleEditText.setBackgroundColor(Color.parseColor("#1E1E1E"));
            contentEditText.setTextColor(Color.WHITE);
            contentEditText.setHintTextColor(Color.LTGRAY);
            contentEditText.setBackgroundColor(Color.parseColor("#1E1E1E"));
        } else {
            editRoot.setBackgroundColor(Color.WHITE);
            formTitleText.setTextColor(Color.BLACK);
            titleEditText.setTextColor(Color.BLACK);
            titleEditText.setHintTextColor(Color.GRAY);
            titleEditText.setBackgroundColor(Color.parseColor("#EEEEEE"));
            contentEditText.setTextColor(Color.BLACK);
            contentEditText.setHintTextColor(Color.GRAY);
            contentEditText.setBackgroundColor(Color.parseColor("#EEEEEE"));
        }
    }
}