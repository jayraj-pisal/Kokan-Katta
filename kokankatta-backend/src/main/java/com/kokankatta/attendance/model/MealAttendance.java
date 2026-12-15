package com.kokankatta.attendance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealAttendance {

    private String id;
    private String customerUid;
    private String subscriptionId;
    private String mealDate;
    private String mealSlot;
    private String status;
    private String markedByUid;
    private String markedAt;
}
