package io.giftandgo.techtest.candidate.billsullivan.database;

import io.giftandgo.techtest.candidate.billsullivan.database.entities.AuditEntity;
import io.giftandgo.techtest.candidate.billsullivan.database.repository.AuditRepository;
import io.giftandgo.techtest.candidate.billsullivan.database.util.UuidSupplier;
import org.hibernate.dialect.lock.OptimisticEntityLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

// NOTE: clean-code. we do not want 6 input parameters into any method.
// NOTE: so, time-permitting we should create a Tuple<> or a DTO etc for this.
@Service
public class AuditDatabaseServiceImpl implements AuditDatabaseService {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final String zoneIdentifier;
    private final AuditRepository auditRepository;

    private static final UuidSupplier UUID_SUPPLIER = new UuidSupplier();

    public AuditDatabaseServiceImpl(AuditRepository auditRepository,
                                    @Value("${spring.giftandgo.ipapi.database.auditdatabaseservice.zoneidentifier}") String zoneIdentifier) {
        this.auditRepository = auditRepository;
        this.zoneIdentifier = zoneIdentifier;
    }

    // NOTE: if all went successfully, then Optional.empty() is returned,
    // NOTE: if error occurred, then we put it into the Optional.
    // NOTE: as a good alternative, we could have used Either<>
    @Override
    public Optional<RuntimeException> trustedSaveToAuditTable(long requestTimestampStart, HttpStatus responseHttpStatus, String requestUri, String requestCountryCode, String requestIpAddress, String requestIpProviderIsp) {
        log.info("zoneIdentifier = {}", this.zoneIdentifier); // TEMPORARY
//        ZoneId zoneId = ZoneId.of("Europe/London"); // TODO: swap with the zoneIdentifier
        ZoneId zoneId = ZoneId.of(this.zoneIdentifier); // TODO: swap with the zoneIdentifier
        AuditEntity auditEntity =
                AuditEntity
                        .builder()
                        .requestTimestamp(ZonedDateTime.ofInstant(Instant.ofEpochMilli(requestTimestampStart), zoneId))
                        .requestId(UUID_SUPPLIER.get())
                        .requestUri(requestUri)
                        .requestCountryCode(Optional.ofNullable(requestCountryCode).orElse(null))
                        .requestIpAddress(Optional.ofNullable(requestIpAddress).orElse(null))
                        .requestIpProviderIsp(Optional.ofNullable(requestIpProviderIsp).orElse(null))
                        .httpResponseStatus(responseHttpStatus)
                        .responseTimeDuration(System.currentTimeMillis() - requestTimestampStart)
                        .build();
        try {
            AuditEntity auditEntityCompletelySaved = auditRepository.save(auditEntity);
            return Optional.empty();
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("AuditDatabaseService method=trustedSavetoAuditTable(), IllegalArgumentException occurred while trying to persist record, message {}", illegalArgumentException.getMessage());
            return Optional.of(illegalArgumentException);
        } catch (OptimisticEntityLockException optimisticLockingFailureException) {
            log.error("AuditDatabaseService method=trustedSavetoAuditTable(), OptimisticLockingFailureException occurred while trying to persist record, message {}", optimisticLockingFailureException.getMessage());
            return Optional.of(optimisticLockingFailureException);
        }
    }
}
