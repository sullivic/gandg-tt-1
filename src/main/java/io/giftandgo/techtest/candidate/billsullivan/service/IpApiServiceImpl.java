package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.client.IpApiClient;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import org.springframework.beans.factory.annotation.Value;

@Component
public class IpApiServiceImpl implements IpApiServiceInterface {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final List<String> listOfBannedCountryCodes;
    private final List<String> listOfBannedDataCentreProviders;
    private final IpApiClient ipApiClient;

    public IpApiServiceImpl(IpApiClient ipApiClient,
                            @Value("${spring.giftandgo.ipapi.service.ipapiservice.banned-country-codes}") List<String> bannedCountryCodes,
                            @Value("${spring.giftandgo.ipapi.service.ipapiservice.data-centre-providers}") List<String> bannedDataCentreProviders
    ) {
        this.ipApiClient = ipApiClient;
        this.listOfBannedCountryCodes = bannedCountryCodes;
        this.listOfBannedDataCentreProviders = bannedDataCentreProviders;
    }


    // NOTE: i want to have Functional-programming here so that it adheres to
    // NOTE: a common interface. SOLID. swap in-out different fn.
    Predicate<List<String>> LIST_NULL_OR_BLANK = (listOfStrings) ->
            (listOfStrings==null || listOfStrings.isEmpty());

    @Override
    public IpApiResponse retrieveThenValidateIpIsWhitelisted(String checkThisIpAddress) {
        return ipApiClient.validateForWhitelistedIpAddress(checkThisIpAddress);
    }

    @Override
    public boolean incomingRequestMatchesBannedIpAddressList(String incomingRequestCountryCode) {

        return matchedIpForAnyCountryCodesOnBannedList.test(incomingRequestCountryCode, listOfBannedCountryCodes);
    }

    @Override
    public boolean incomingRequestMatchesBannedDataCentreProviderList(String incomingDataCentreProviderOrg, String incomingHttpDataCentreProviderAs, String incomingHttpDataCentreProviderIsp) {

        List<String> listOfDataCentreProviderMetadataParameters = List.of(incomingDataCentreProviderOrg, incomingHttpDataCentreProviderAs, incomingHttpDataCentreProviderIsp);

        return
            listOfDataCentreProviderMetadataParameters
                    .stream()
                    .map(dataCentreProviderMd -> matchedIpForAnyDataCentreProvidersOnBannedList.test(dataCentreProviderMd, listOfBannedDataCentreProviders))
//                    .filter(result -> result)
                    .findAny()
                    .orElse(false);
    }

    private final BiPredicate<String, String> matchedIpForOneCountryCodeOrDataCentreProvider = (incomingCountryCode, thisBannedCountryCode) ->
        (incomingCountryCode.toLowerCase().contains(thisBannedCountryCode.toLowerCase()));

    private final BiPredicate<String, List<String>> matchedIpForAnyCountryCodesOnBannedList = (incomingCountryCode, thisBannedCountryCodes) -> {
        if (LIST_NULL_OR_BLANK.test(thisBannedCountryCodes)) return false;
//        if (thisBannedCountryCodes==null || thisBannedCountryCodes.size()<=0) return false;
        Optional<String> matchedBannedCountryCodeOpt =
            thisBannedCountryCodes
                    .stream()
                    .filter(thisBannedCountryCode ->
                            matchedIpForOneCountryCodeOrDataCentreProvider.test(
                                    incomingCountryCode,
                                    thisBannedCountryCode))
                    .findAny();

        return
            matchedBannedCountryCodeOpt
                    .map(matchedBannedCountryCode -> {
                        log.info("Incoming http-request does belong to a banned whitelist of ip addresses, value that matched was {} with this {}", incomingCountryCode, matchedBannedCountryCodeOpt.get());
                        return true;
                    })
                    .orElseGet(() -> {
                        log.info("Incoming http-request does not belong to a banned whitelist of ip addresses");
                        return false;
                    });
//        if (matchedBannedCountryCodeOpt.isPresent()) {
//            log.info("Incoming http-request does belong to a banned whitelist of ip addresses, value that matched was {} with this {}", incomingCountryCode, matchedBannedCountryCodeOpt.get());
//            return true;
//        } else {
//            log.info("Incoming http-request does not belong to a banned whitelist of ip addresses");
//            return false;
//        }
    };

    /// /////////////////////////////

    private final BiPredicate<String, List<String>> matchedIpForAnyDataCentreProvidersOnBannedList = (incomingDataCentreProvider, thisBannedDataCentreProvider) -> {
        if (LIST_NULL_OR_BLANK.test(thisBannedDataCentreProvider)) return false;
        //        if (thisBannedDataCentreProvider==null || thisBannedDataCentreProvider.size()<=0) return false;
        Optional<String> matchedBannedDataCentreProviderOpt =
                thisBannedDataCentreProvider
                        .stream()
                        .filter(aBannedDataCentreProvider ->
                                matchedIpForOneCountryCodeOrDataCentreProvider.test(
                                        incomingDataCentreProvider,
                                        aBannedDataCentreProvider))
                        .findAny();

        return
            matchedBannedDataCentreProviderOpt
                    .map(matchedBannedDataCentreProvider -> {
                        log.info("Incoming http-request does belong to a banned whitelist of data centre providers, value that matched was {} with this {}", incomingDataCentreProvider, matchedBannedDataCentreProviderOpt.get());
                        return true;
                    }).orElseGet(() -> {
                        log.info("Incoming http-request does not belong to a banned whitelist of data centre providers");
                        return false;
                    });

//        if (matchedBannedDataCentreProviderOpt.isPresent()) {
//            log.info("Incoming http-request does belong to a banned whitelist of data centre providers, value that matched was {} with this {}", incomingDataCentreProvider, matchedBannedDataCentreProviderOpt.get());
//            return true;
//        } else {
//            log.info("Incoming http-request does not belong to a banned whitelist of data centre providers");
//            return false;
//        }
    };
}
