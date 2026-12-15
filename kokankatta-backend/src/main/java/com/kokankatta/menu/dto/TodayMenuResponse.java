package com.kokankatta.menu.dto;

import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TodayMenuResponse {

    private final String date;
    private final boolean firestoreConnected;
    private final List<DailyMenu> menus;
    private final List<FoodItem> items;
}
