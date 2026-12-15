package com.kokankatta.report.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminDashboardResponse {

    private final String date;
    private final String adminUid;
    private final boolean firestoreConnected;
    private final int todayOrdersCount;
    private final int pendingCashOrdersCount;
    private final double todayEstimatedCashInr;
    private final String messTagline;
}
