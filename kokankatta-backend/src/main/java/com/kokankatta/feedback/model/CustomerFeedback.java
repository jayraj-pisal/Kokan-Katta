package com.kokankatta.feedback.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerFeedback {

    private String id;
    private String customerUid;
    private String orderId;
    private int rating;
    private String comment;
    private String createdAt;
}
