package com.kokankatta.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    @NotBlank(message = "Meal slot is required")
    @Pattern(regexp = "^(LUNCH|DINNER)$", message = "Meal slot must be LUNCH or DINNER")
    private String mealSlot;

    @Pattern(regexp = "^(\\d{4}-\\d{2}-\\d{2})?$", message = "Order date must be YYYY-MM-DD")
    private String orderDate;

    @NotEmpty(message = "At least one food item is required")
    @Valid
    private List<OrderItemInput> items;

    @Size(max = 300, message = "Notes must not exceed 300 characters")
    private String notes;

    @Getter
    @Setter
    public static class OrderItemInput {
        @NotBlank(message = "Food item ID is required")
        private String foodItemId;

        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 20, message = "Quantity must not exceed 20")
        private int quantity;
    }
}
