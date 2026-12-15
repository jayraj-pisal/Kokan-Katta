package com.kokankatta.menu.service;

import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.menu.dto.TodayMenuResponse;
import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;
import com.kokankatta.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final FirestoreService firestoreService;

    public TodayMenuResponse getTodayMenu() {
        String today = DateTimeUtils.todayIsoString();
        boolean connected = firestoreService.isAvailable();

        List<DailyMenu> menus = connected ? menuRepository.findDailyMenusByDate(today) : List.of();
        List<FoodItem> items = connected ? menuRepository.findAvailableFoodItems() : List.of();

        return TodayMenuResponse.builder()
                .date(today)
                .firestoreConnected(connected)
                .menus(menus)
                .items(items)
                .build();
    }
}
