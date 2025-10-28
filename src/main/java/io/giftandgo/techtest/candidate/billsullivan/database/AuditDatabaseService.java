package io.giftandgo.techtest.candidate.billsullivan.database;

import org.springframework.http.HttpStatus;

import java.util.Optional;

// NOTE: clean-code. we do not want 6 input parameters into any method.
// NOTE: so, time-permitting we should create a Tuple<> or a DTO etc for this.
public interface AuditDatabaseService {

    // NOTE: if all went successfully, then Optional.empty() is returned,
    // NOTE: if error occurred, then we put it into the Optional.
    // NOTE: as a good alternative, we could have used Either<>
    Optional<RuntimeException> trustedSaveToAuditTable(long requestTimestampStart, HttpStatus responseHttpStatus, String requestUri, String requestCountryCode, String requestIpAddress, String requestIpProviderIsp);

}
