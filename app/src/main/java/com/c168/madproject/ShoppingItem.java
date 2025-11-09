package com.c168.madproject;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ShoppingItem {

    @SerializedName("title")
    private String title;

    @SerializedName("product_link")
    private String link;

    @SerializedName("price")
    private String price;

    @SerializedName("thumbnail")
    private String thumbnail;

    @SerializedName("source")
    private String source;

    @SerializedName("images")
    private List<String> images;

    // Getters
    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getPrice() {
        return price;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public String getSource() {
        return source;
    }

    public List<String> getImages() {
        return images;
    }
}
