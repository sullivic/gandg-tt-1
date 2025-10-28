package io.giftandgo.techtest.candidate.billsullivan.controller.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RequestParams {
    private long httpRequestStartedAt;
    private String requestUri;
    private String requestIpAddress;
}
