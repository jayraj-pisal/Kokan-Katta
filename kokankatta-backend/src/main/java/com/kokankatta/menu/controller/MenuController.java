package com.kokankatta.menu.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.menu.dto.TodayMenuResponse;
import com.kokankatta.menu.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
@Tag(name = "Menus", description = "Daily Konkani lunch and dinner menu endpoints")
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/today")
    @Operation(summary = "Fetch today's published KonkanKatta lunch & dinner menu")
    public ApiResponse<TodayMenuResponse> getTodayMenu() {
        return ApiResponse.ok("Today's menu fetched", menuService.getTodayMenu());
    }
}
