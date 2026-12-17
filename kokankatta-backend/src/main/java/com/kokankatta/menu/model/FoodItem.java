package com.kokankatta.menu.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
    private Integer remainingCount;
    private String cutoffTime;
    private String imageUrl;
    private List<String> tags;
    private String updatedAt;
}
