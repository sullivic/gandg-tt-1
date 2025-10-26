package io.giftandgo.techtest.candidate.billsullivan.client.httpresponse;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.ToString;
import lombok.Value;

@Builder
@Value
@ToString
public class IpApiResponse {
    String status;// --> LATER!!!!!!    IpApiStatusEnum status;
    String message;
    String countryCode; //NOTE: we tried this one --> more time -->Locale.IsoCountryCode countryCode;
    Boolean hosting;
    String isp;
    String org;
    String as;

    @JsonCreator
    public IpApiResponse(
            @JsonProperty("status") String statusString,
            @JsonProperty("message") String message,
            @JsonProperty("countryCode") String countryCode,
            @JsonProperty("hosting") Boolean hosting,
            @JsonProperty("isp") String isp,
            @JsonProperty("org") String org,
            @JsonProperty("as") String as
    ) {
        this.status = statusString;
        this.message = message;
        this.countryCode = countryCode;
        this.hosting = hosting;
        this.isp = isp;
        this.org = org;
        this.as = as;
    }
}
