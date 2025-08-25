package com.pratham.notes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    static DatabaseHelper dbHelper;
    public static boolean NEWNOTE=false;

    RecyclerView listView;
    public static ArrayList<Note> noteArrayList = new ArrayList<>();
    NotesAdapter notesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        TextView newNote = findViewById(R.id.newNote);

        newNote.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NewNote.class);
            startActivity(intent);
            NEWNOTE=true;
//            finish();
        });

        loadNotes();  // Load notes from DB
    }

    private void loadNotes() {
        listView = findViewById(R.id.list);
        StaggeredGridLayoutManager layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        listView.setLayoutManager(layoutManager);

        noteArrayList = dbHelper.getAllNotes();  // Fetch notes

        notesAdapter = new NotesAdapter(this, noteArrayList);
        listView.setAdapter(notesAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh notes when returning from NewNote activity
        loadNotes();
    }
}
