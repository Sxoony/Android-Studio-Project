package com.example.itmba2_b33project.models;

public class Memory {

    private String title;
    private String note;
    private String imagePath;   // Path or URI to the saved photo
    private String audioPath;   // Path or URI to the saved audio (optional)
private int userId;
    public Memory(String title, String note, String imagePath, String audioPath,int userId) {
        this.title = title;
        this.note=note;
        this.imagePath = imagePath;
        this.audioPath = audioPath;
        this.userId=userId;
    }



    // Getters
    public String getTitle() {
        return title;
    }
public int getUserId(){return userId;}
public String getNote(){return note;}
    public String getImagePath() {
        return imagePath;
    }

    public String getAudioPath() {
        return audioPath;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }
public void setUserId(int userId){this.userId=userId;}
public void setNote(String note){this.note = note; }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
}
