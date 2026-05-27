package org.example.dto;

public class PostRequest {
    private String content;
    private String images;

    @Override
    public String toString() {
        return "PostRequest{" +
                "content='" + content + '\'' +
                ", images='" + images + '\'' +
                ", location='" + location + '\'' +
                '}';
    }

    private String location;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
