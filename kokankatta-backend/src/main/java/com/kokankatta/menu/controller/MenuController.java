package com.kokankatta.menu.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.menu.dto.FoodItemRequest;
import com.kokankatta.menu.dto.TodayMenuResponse;
import com.kokankatta.menu.model.FoodItem;
import com.kokankatta.menu.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Menus", description = "Daily Konkani lunch and dinner menu endpoints")
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/menus/today")
    @Operation(summary = "Fetch today's published KonkanKatta lunch & dinner menu")
    public ApiResponse<TodayMenuResponse> getTodayMenu() {
        return ApiResponse.ok("Today's menu fetched", menuService.getTodayMenu());
    }

    @GetMapping("/admin/menus/items")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all catalog dishes for admin management")
    public ApiResponse<List<FoodItem>> getAdminFoodItems() {
        return ApiResponse.ok("Catalog items fetched", menuService.getAllFoodItemsForAdmin());
    }

    @PostMapping("/admin/menus/items")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create or update a dish in the menu catalog")
    public ApiResponse<FoodItem> upsertFoodItem(@Valid @RequestBody FoodItemRequest request) {
        return ApiResponse.ok("Food item saved", menuService.upsertFoodItem(request));
    }

    @PatchMapping("/admin/menus/items/{itemId}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle dish availability and remaining plate count")
    public ApiResponse<FoodItem> updateAvailability(
            @PathVariable String itemId,
            @RequestParam boolean available,
            @RequestParam(required = false) Integer remainingCount
    ) {
        return ApiResponse.ok(
                "Dish availability updated",
                menuService.updateAvailability(itemId, available, remainingCount)
        );
    }
}
