package com.example.careercraft.models;

public class Resume {
    private int id;
    private String title;
    private String content;
    public Resume(){}
    public Resume(int id, String title, String content){ this.id=id; this.title=title; this.content=content; }
    // getters & setters
    public int getId(){ return id; }
    public String getTitle(){ return title; }
    public String getContent(){ return content; }
}
