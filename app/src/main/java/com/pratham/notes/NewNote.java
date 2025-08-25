package com.pratham.notes;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NewNote extends AppCompatActivity {
    boolean save=false;
    boolean Edit= false;
    int noteId;
    EditText title, note;
    TextView timestamp;
    TextView back,option;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_note);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        option=findViewById(R.id.save);
        back=findViewById(R.id.back);
        title=findViewById(R.id.title);
        timestamp=findViewById(R.id.timestamp);
        note=findViewById(R.id.note);

        if(MainActivity.NEWNOTE){
            newNote();
            MainActivity.NEWNOTE=false;
        }else{
            noteDisplay();
        }
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NewNote.this, MainActivity.class);
                // Clear all previous activities
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

    }
    private void newNote(){
        title.setEnabled(true);
        note.setEnabled(true);
        if(Edit){
            Toast.makeText(this, "edit note", Toast.LENGTH_SHORT).show();

        }
        note.setSelection(note.getText().length());

        option.setText("✓");        //save icon
        note.requestFocus();

        // Show keyboard
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(note, InputMethodManager.SHOW_IMPLICIT);

        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy  hh:mm a", Locale.getDefault());
        String formattedDate = sdf.format(date);
        if(!Edit){
            timestamp.setText(formattedDate);
        }

        option.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String Title, Timestamp, Note;
                Title= title.getText().toString();
                Timestamp= timestamp.getText().toString();
                Note= note.getText().toString().strip();

                if(Title.isEmpty()){
                    String tempTitle = Note.replace("\n", " ");
                    // Split into words
                    String[] words = tempTitle.split(" ");

                    // Get first 5 words
                    StringBuilder result = new StringBuilder();
                    for (int i = 0; i < 3; i++) {
                        result.append(words[i]).append(" ");
                    }
                    Title=result.toString().trim();
                }

                Intent intent;
                if(Edit){
                    MainActivity.dbHelper.deleteNote(noteId);
                    Timestamp=formattedDate;
                    intent = getIntent();
                    intent.putExtra("NOTEID",noteId+1);
                    intent.putExtra("TITLE",Title);
                    intent.putExtra("TIMESTAMP",Timestamp);
                    intent.putExtra("NOTE",Note);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                }else{
                    intent = new Intent(NewNote.this, MainActivity.class);
                    // Clear all previous activities
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                }

                MainActivity.dbHelper.insertNote(Title, Timestamp, Note);
                overridePendingTransition(0, 0);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
    }

    private void noteDisplay(){
        title.setEnabled(false);
        note.setEnabled(false);

        noteId= getIntent().getIntExtra("NOTEID",-1);
        title.setText(getIntent().getStringExtra("TITLE"));
        timestamp.setText(getIntent().getStringExtra("TIMESTAMP"));
        note.setText(getIntent().getStringExtra("NOTE"));
        option.setText("⋮");        //options icon
        option.setTypeface(null, Typeface.BOLD);

        option.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(NewNote.this, v);
                popup.getMenuInflater().inflate(R.menu.option, popup.getMenu());
                popup.setOnMenuItemClickListener(item -> {
                    int id=item.getItemId();
                    if (id==R.id.edit){
//---------------    Show keyboard
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.showSoftInput(note, InputMethodManager.SHOW_IMPLICIT);
                        Edit=true;
                        newNote();
                        return true;
                    }else if(id==R.id.delete){
                        MainActivity.dbHelper.deleteNote(noteId);
                        Intent intent= new Intent(NewNote.this,MainActivity.class);
                        // Clear all previous activities
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                        return true;
                    }else{
                        return false;
                    }
                });
                popup.show();

            }
        });
    }

}