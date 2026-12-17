package com.kokankatta.menu.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FoodItemRequest {

    private String id;

    @NotBlank(message = "Dish name is required")
    @Size(max = 120, message = "Dish name must not exceed 120 characters")
    private String name;

    @Size(max = 120, message = "Marathi name must not exceed 120 characters")
    private String marathiName;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotBlank(message = "Category is required")
    @Pattern(regexp = "^(THALI|CURRY|BREAD|DRINK|SWEET)$", message = "Category must be THALI, CURRY, BREAD, DRINK, or SWEET")
    private String category;

    @NotBlank(message = "Meal type is required")
    @Pattern(regexp = "^(LUNCH|DINNER|BOTH)$", message = "Meal type must be LUNCH, DINNER, or BOTH")
    private String mealType;

    @Positive(message = "Price must be greater than zero")
    private double priceInr;

    private boolean vegetarian;

    private boolean available = true;

    @Min(value = 0, message = "Remaining count cannot be negative")
    private Integer remainingCount;

    @Size(max = 40, message = "Cutoff time must not exceed 40 characters")
    private String cutoffTime;

    @Size(max = 1000, message = "Image URL is too long")
    private String imageUrl;

    private List<String> tags;
}
