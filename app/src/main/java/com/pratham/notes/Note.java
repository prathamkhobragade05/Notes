package com.pratham.notes;

public class Note {
    public int id;
    public String title,timestamp,note;

    public Note(int id, String title, String timestamp, String note) {
        this.id=id;
        this.title=title;
        this.timestamp=timestamp;
        this.note=note;
    }
    public Note(){

    }
    public int getId(){return id;}
    public void setId(int id){this.id=id;}

    public String getTitle() {return title;}

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
