package io.giftandgo.techtest.candidate.billsullivan.service.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OutputFileServiceDto {

    private String fullName;
    private String transport;
    private Float topSpeed;
    private String requestCountryCode;
    private String requestIspOfProvider;

}
