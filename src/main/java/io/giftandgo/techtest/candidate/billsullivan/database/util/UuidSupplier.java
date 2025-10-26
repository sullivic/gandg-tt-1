package io.giftandgo.techtest.candidate.billsullivan.database.util;

import java.util.UUID;
import java.util.function.Supplier;

// NOTE: why bother to do this?
// NOTE: so in our unit-tests we can inject a SPECIFIC value,
// NOTE: and hence so much easier to assert on that.
// NOTE: rather than some random stuff. to assert on.
public class UuidSupplier implements Supplier<UUID> {

    @Override
    public UUID get() {
        return UUID.randomUUID();
    }
}
