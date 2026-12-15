package com.kokankatta.menu.repository;

import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;

import java.util.List;

public interface MenuRepository {

    List<DailyMenu> findDailyMenusByDate(String isoDate);

    List<FoodItem> findAvailableFoodItems();
}
