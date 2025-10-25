package io.giftandgo.techtest.candidate.billsullivan.database.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.springframework.http.HttpStatus;
import java.time.ZonedDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="AUDIT")
@Entity
public class AuditEntity {
    @Id
    private UUID requestId; // not nullable.
    private String requestUri; // not nullable. always present.
    private ZonedDateTime requestTimestamp; // not nullable. always present. plus timezone stuff.
    private HttpStatus httpResponseStatus; // not nullable. always present.
    private String requestIpAddress; // thinking this is not nullable also. TODO; check datatype
    private String requestCountryCode; // nullable if the lookup fails.
    private String requestIpProviderIsp; // nullable if the lookup fails.
    private long responseTimeDuration; // not nullable.
}
