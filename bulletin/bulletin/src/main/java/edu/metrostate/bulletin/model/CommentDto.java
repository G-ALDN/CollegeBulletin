package edu.metrostate.bulletin.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

public class CommentDto {
    private Long contentId;
    private String author;
    private String text;
    private String createdDate;
    private String status;

    public CommentDto(Long contentId, String author, String text, String createdDate, String status) {
        this.contentId = contentId;
        this.author = author;
        this.text = text;
        this.createdDate = createdDate;
        this.status = status;
    }
    public Long getContentId() {
        return contentId;
    }
    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }
    public String getAuthor() {
        return author;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public String getText() {
        return text;
    }
    public void setText(String text) {
        this.text = text;
    }
    public String getCreatedDate() {
        return createdDate;
    }
    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;

    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
