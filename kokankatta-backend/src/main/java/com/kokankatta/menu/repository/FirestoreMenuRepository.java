package com.kokankatta.menu.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FirestoreMenuRepository implements MenuRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<DailyMenu> findDailyMenusByDate(String isoDate) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.DAILY_MENUS)
                .whereEqualTo("menuDate", isoDate)
                .whereEqualTo("published", true);
        return firestoreService.query(query, DailyMenu.class);
    }

    @Override
    public List<FoodItem> findAvailableFoodItems() {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.FOOD_ITEMS)
                .whereEqualTo("available", true);
        return firestoreService.query(query, FoodItem.class);
    }

    @Override
    public List<FoodItem> findAllFoodItems() {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        return firestoreService.query(
                firestoreService.collection(FirestoreCollections.FOOD_ITEMS),
                FoodItem.class
        );
    }

    @Override
    public Optional<FoodItem> findFoodItemById(String id) {
        if (!firestoreService.isAvailable()) {
            return Optional.empty();
        }
        return firestoreService.findById(FirestoreCollections.FOOD_ITEMS, id, FoodItem.class);
    }

    @Override
    public void saveFoodItem(FoodItem item) {
        firestoreService.save(FirestoreCollections.FOOD_ITEMS, item.getId(), item);
    }

    @Override
    public void saveDailyMenu(DailyMenu menu) {
        firestoreService.save(FirestoreCollections.DAILY_MENUS, menu.getId(), menu);
    }
}
