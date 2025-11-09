package com.c168.madproject;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ShoppingResponse {

    @SerializedName("shopping_results")
    private List<ShoppingItem> shoppingResults;

    public List<ShoppingItem> getShoppingResults() {
        return shoppingResults;
    }
}
