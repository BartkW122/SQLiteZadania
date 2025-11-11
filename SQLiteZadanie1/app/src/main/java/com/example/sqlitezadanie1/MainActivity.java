package com.example.sqlitezadanie1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText noteInput,noteTitleInput,noteIdInput;
    private Button saveButton,delateButton,editButton;
    private TextView notesDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicjalizacja DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        noteInput = findViewById(R.id.noteInput);
        noteTitleInput = findViewById(R.id.noteTitleInput);
        noteIdInput =  findViewById(R.id.noteIdInput);
        saveButton = findViewById(R.id.saveButton);
        delateButton = findViewById(R.id.delateButton);
        editButton = findViewById(R.id.editButton);
        notesDisplay = findViewById(R.id.notesDisplay);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNote();
            }
        });

        delateButton.setOnClickListener(v->{
            delateNote();
        });

        editButton.setOnClickListener(v->{
            editNote();
        });
        // Wyświetl notatki przy starcie
        loadNotes();
    }
    private  void editNote(){
        String noteIdText = noteIdInput.getText().toString();
        String noteText = noteInput.getText().toString();
        String noteTitleText = noteTitleInput.getText().toString();

        if(noteIdText.isEmpty()){
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        if(!noteText.isEmpty() && noteTitleText.isEmpty()){
            values.put(DatabaseHelper.COLUMN_NOTE,noteText);
            db.update(DatabaseHelper.TABLE_NOTES,values,DatabaseHelper.COLUMN_ID + " = ?", new String[]{noteIdText});
        }

        if(!noteTitleText.isEmpty() && noteText.isEmpty()){
            values.put(DatabaseHelper.COLUMN_TITLE,noteTitleText);
            db.update(DatabaseHelper.TABLE_NOTES,values,DatabaseHelper.COLUMN_ID + " = ?", new String[]{noteIdText});
        }

        if(!noteText.isEmpty() && ! noteTitleText.isEmpty()){
            values.put(DatabaseHelper.COLUMN_NOTE,noteText);
            values.put(DatabaseHelper.COLUMN_TITLE,noteTitleText);
            db.update(DatabaseHelper.TABLE_NOTES,values,DatabaseHelper.COLUMN_ID + " = ?", new String[]{noteIdText});
        }

        noteInput.setText("");
        noteTitleInput.setText("");
        noteIdInput.setText("");
        loadNotes();
    }

    private  void delateNote(){
        String noteIdText = noteIdInput.getText().toString();

        if(noteIdText.isEmpty()){
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete(DatabaseHelper.TABLE_NOTES,DatabaseHelper.COLUMN_ID + " = ?", new String[]{noteIdText});

        noteIdInput.setText("");
        noteInput.setText("");
        noteTitleInput.setText("");
        loadNotes();
    }

    private void addNote() {
        String noteText = noteInput.getText().toString();
        String noteTitleText = noteTitleInput.getText().toString();
        if (noteText.isEmpty() || noteTitleText.isEmpty()) {
            return;
        }

        // Uzyskanie dostępu do bazy danych w trybie zapisu
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Użycie ContentValues do bezpiecznego wstawiania danych
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOTE, noteText);
        values.put(DatabaseHelper.COLUMN_TITLE, noteTitleText);


        // Wstawienie nowego wiersza
        db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        db.close();

        // Wyczyść pole i odśwież listę
        noteInput.setText("");
        noteTitleInput.setText("");
        loadNotes();
    }

    private void loadNotes() {
        // Uzyskanie dostępu do bazy danych w trybie odczytu
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Zapytanie, które pobierze wszystkie dane z tabeli
        String[] projection = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_NOTE,DatabaseHelper.COLUMN_TITLE};
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_NOTES,
                projection,
                null, null, null, null, null
        );

        StringBuilder notes = new StringBuilder();
        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            String note = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE));
            String noteTitle = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
            notes.append(id).append(" -> ").append(noteTitle).append(" , ").append(note).append("\n");
        }
        cursor.close();
        db.close();

        notesDisplay.setText(notes.toString());
    }
}