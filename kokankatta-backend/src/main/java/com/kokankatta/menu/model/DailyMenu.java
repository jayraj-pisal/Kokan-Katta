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
public class DailyMenu {

    private String id;
    private String menuDate;
    private String mealSlot;
    private String title;
    private String notes;
    private boolean published;
    private List<String> foodItemIds;
    private String updatedByUid;
    private String updatedAt;
}
