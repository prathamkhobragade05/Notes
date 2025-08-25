package com.pratham.notes;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private Context context;
    private ArrayList<Note> noteList;

    public NotesAdapter(Context context, ArrayList<Note> noteList) {
        this.context = context;
        this.noteList = noteList;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        holder.titleText.setText(note.getTitle());
        holder.timestampText.setText(note.getTimestamp());
        holder.notesText.setText(note.getNote());
                                                                //-----------note click
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(context, NewNote.class);
                intent.putExtra("NOTEID",note.getId());
                intent.putExtra("TITLE",note.getTitle());
                intent.putExtra("TIMESTAMP",note.getTimestamp());
                intent.putExtra("NOTE",note.getNote());
                context.startActivity(intent);
            }
        });
                                                        //-----------note long click
        holder.itemView.setOnLongClickListener(v -> {
            View bottomSheetView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet, null);

            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
            bottomSheetDialog.setContentView(bottomSheetView);
            LinearLayout delete = bottomSheetView.findViewById(R.id.delete);

            try{
                int notePosition = holder.getAdapterPosition();
                delete.setOnClickListener(view -> {
                    MainActivity.dbHelper.deleteNote(note.getId());  //-------------note delete form database
                    noteList.remove(notePosition);      //-------------note remove from recyclerview

                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, noteList.size());

                    bottomSheetDialog.dismiss();
                });
                bottomSheetDialog.show();
            }catch (Exception ignored){

            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, timestampText, notesText;
        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.title);
            timestampText = itemView.findViewById(R.id.timestamp);
            notesText = itemView.findViewById(R.id.note);
        }
    }
}
