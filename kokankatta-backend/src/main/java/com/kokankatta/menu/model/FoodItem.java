package com.kokankatta.menu.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodItem {

    private String id;
    private String name;
    private String marathiName;
    private String description;
    private String category;
    private String mealType;
    private double priceInr;
    private boolean vegetarian;
    private boolean available;
    private String imageUrl;
    private String updatedAt;
}
