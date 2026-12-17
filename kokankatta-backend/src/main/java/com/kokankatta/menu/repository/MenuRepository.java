package com.kokankatta.menu.repository;

import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;

import java.util.List;
import java.util.Optional;

public interface MenuRepository {

    List<DailyMenu> findDailyMenusByDate(String isoDate);

    List<FoodItem> findAvailableFoodItems();

    List<FoodItem> findAllFoodItems();

    Optional<FoodItem> findFoodItemById(String id);

    void saveFoodItem(FoodItem item);

    void saveDailyMenu(DailyMenu menu);
}
