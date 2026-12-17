package com.kokankatta.menu.service;

import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.exception.ResourceNotFoundException;
import com.kokankatta.common.util.DateTimeUtils;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.menu.dto.FoodItemRequest;
import com.kokankatta.menu.dto.TodayMenuResponse;
import com.kokankatta.menu.model.DailyMenu;
import com.kokankatta.menu.model.FoodItem;
import com.kokankatta.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final FirestoreService firestoreService;

    public TodayMenuResponse getTodayMenu() {
        String today = DateTimeUtils.todayIsoString();
        boolean connected = firestoreService.isAvailable();

        if (!connected) {
            return TodayMenuResponse.builder()
                    .date(today)
                    .firestoreConnected(false)
                    .menus(List.of())
                    .items(List.of())
                    .build();
        }

        List<FoodItem> items = menuRepository.findAvailableFoodItems();
        if (items.isEmpty() && menuRepository.findAllFoodItems().isEmpty()) {
            items = seedDefaultCatalog(today);
        }

        List<DailyMenu> menus = menuRepository.findDailyMenusByDate(today);
        if (menus.isEmpty() && !items.isEmpty()) {
            menus = seedTodayMenus(today, items);
        }

        return TodayMenuResponse.builder()
                .date(today)
                .firestoreConnected(true)
                .menus(menus)
                .items(items)
                .build();
    }

    public List<FoodItem> getAllFoodItemsForAdmin() {
        if (!firestoreService.isAvailable()) {
            return List.of();
        }
        List<FoodItem> items = menuRepository.findAllFoodItems();
        if (items.isEmpty()) {
            return seedDefaultCatalog(DateTimeUtils.todayIsoString());
        }
        return items;
    }

    public FoodItem upsertFoodItem(FoodItemRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        String id = (request.getId() != null && !request.getId().isBlank())
                ? request.getId().trim()
                : "item-" + UUID.randomUUID().toString().substring(0, 8);
        FoodItem item = FoodItem.builder()
                .id(id)
                .name(request.getName().trim())
                .marathiName(request.getMarathiName() != null ? request.getMarathiName().trim() : null)
                .description(request.getDescription().trim())
                .category(request.getCategory())
                .mealType(request.getMealType())
                .priceInr(request.getPriceInr())
                .vegetarian(request.isVegetarian())
                .available(request.isAvailable())
                .remainingCount(request.getRemainingCount() != null ? request.getRemainingCount() : 15)
                .cutoffTime(request.getCutoffTime())
                .imageUrl(request.getImageUrl())
                .tags(request.getTags())
                .updatedAt(Instant.now().toString())
                .build();
        menuRepository.saveFoodItem(item);
        return item;
    }

    public FoodItem updateAvailability(String itemId, boolean available, Integer remainingCount) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        FoodItem existing = menuRepository.findFoodItemById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found: " + itemId));
        existing.setAvailable(available);
        if (remainingCount != null) {
            existing.setRemainingCount(remainingCount);
        }
        existing.setUpdatedAt(Instant.now().toString());
        menuRepository.saveFoodItem(existing);
        return existing;
    }

    private List<FoodItem> seedDefaultCatalog(String today) {
        String now = Instant.now().toString();
        List<FoodItem> starter = List.of(
                FoodItem.builder()
                        .id("konkan-veg-special-thali")
                        .name("Konkan Veg Special Thali")
                        .marathiName("कोकण घरगुती शाकाहारी थाळी")
                        .description("Pithla, 2 Rice Bhakri, Chavli Usal, Indrayani Rice, Thecha & Kokum Solkadhi.")
                        .category("THALI")
                        .mealType("LUNCH")
                        .priceInr(120)
                        .vegetarian(true)
                        .available(true)
                        .remainingCount(14)
                        .cutoffTime("11:30 AM")
                        .tags(List.of("Today's Special", "Homemade"))
                        .updatedAt(now)
                        .build(),
                FoodItem.builder()
                        .id("malvani-surmai-fish-thali")
                        .name("Malvani Surmai Fish Thali")
                        .marathiName("मालवणी सुरमई मच्छी थाळी")
                        .description("Fresh rava-fried Surmai, Malvani coconut fish curry, 2 Chapati, Rice & Solkadhi.")
                        .category("THALI")
                        .mealType("LUNCH")
                        .priceInr(220)
                        .vegetarian(false)
                        .available(true)
                        .remainingCount(5)
                        .cutoffTime("11:30 AM")
                        .tags(List.of("Limited", "Coastal Special"))
                        .updatedAt(now)
                        .build(),
                FoodItem.builder()
                        .id("gharguti-varan-bhaat-thali")
                        .name("Gharguti Varan Bhaat Thali")
                        .marathiName("घरगुती वरण भात थाळी")
                        .description("Comforting yellow varan dal with pure ghee, steamed rice, batata bhaji & 3 chapatis.")
                        .category("THALI")
                        .mealType("DINNER")
                        .priceInr(110)
                        .vegetarian(true)
                        .available(true)
                        .remainingCount(20)
                        .cutoffTime("6:00 PM")
                        .tags(List.of("Comfort Dinner", "Pure Ghee"))
                        .updatedAt(now)
                        .build(),
                FoodItem.builder()
                        .id("kombdi-vade-plate")
                        .name("Kombdi Vade Plate")
                        .marathiName("कोंबडी वडे")
                        .description("Slow-cooked Konkani chicken masala paired with 4 fluffy multi-grain Malvani vade.")
                        .category("CURRY")
                        .mealType("DINNER")
                        .priceInr(210)
                        .vegetarian(false)
                        .available(true)
                        .remainingCount(10)
                        .cutoffTime("6:00 PM")
                        .tags(List.of("Chef Special"))
                        .updatedAt(now)
                        .build(),
                FoodItem.builder()
                        .id("fresh-kokum-solkadhi")
                        .name("Fresh Kokum Solkadhi")
                        .marathiName("ताजी सोलकढी")
                        .description("Digestive pink coastal drink brewed with Ratnagiri kokum and fresh coconut milk.")
                        .category("DRINK")
                        .mealType("BOTH")
                        .priceInr(40)
                        .vegetarian(true)
                        .available(true)
                        .remainingCount(25)
                        .cutoffTime("8:30 PM")
                        .tags(List.of("Cooling"))
                        .updatedAt(now)
                        .build()
        );
        starter.forEach(menuRepository::saveFoodItem);
        seedTodayMenus(today, starter);
        return starter;
    }

    private List<DailyMenu> seedTodayMenus(String today, List<FoodItem> items) {
        String now = Instant.now().toString();
        List<String> lunchIds = items.stream()
                .filter(i -> "LUNCH".equals(i.getMealType()) || "BOTH".equals(i.getMealType()))
                .map(FoodItem::getId)
                .toList();
        List<String> dinnerIds = items.stream()
                .filter(i -> "DINNER".equals(i.getMealType()) || "BOTH".equals(i.getMealType()))
                .map(FoodItem::getId)
                .toList();

        DailyMenu lunch = DailyMenu.builder()
                .id(today + "_LUNCH")
                .menuDate(today)
                .mealSlot("LUNCH")
                .title("Mess Kaku's Konkani Lunch")
                .notes("Lunch Cutoff: 11:30 AM • Served 12:00 PM – 2:00 PM")
                .published(true)
                .foodItemIds(lunchIds)
                .updatedByUid("system")
                .updatedAt(now)
                .build();

        DailyMenu dinner = DailyMenu.builder()
                .id(today + "_DINNER")
                .menuDate(today)
                .mealSlot("DINNER")
                .title("Gharguti Evening Dinner")
                .notes("Dinner Cutoff: 6:00 PM • Served 7:30 PM – 9:30 PM")
                .published(true)
                .foodItemIds(dinnerIds)
                .updatedByUid("system")
                .updatedAt(now)
                .build();

        menuRepository.saveDailyMenu(lunch);
        menuRepository.saveDailyMenu(dinner);
        return List.of(lunch, dinner);
    }
}
