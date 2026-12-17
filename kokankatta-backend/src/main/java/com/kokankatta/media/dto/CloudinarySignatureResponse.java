package com.kokankatta.media.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CloudinarySignatureResponse {

    private final String cloudName;
    private final String apiKey;
    private final long timestamp;
    private final String folder;
    private final String publicId;
    private final String signature;
    private final String uploadUrl;
}
