package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.client.IpApiClient;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import org.springframework.beans.factory.annotation.Value;

@Component
public class IpApiService implements IpApiServiceInterface {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final List<String> listOfBannedCountryCodes;
    private final List<String> listOfBannedDataCentreProviders;
    private final IpApiClient ipApiClient;

    public IpApiService(IpApiClient ipApiClient,
                        @Value("${spring.giftandgo.ipapi.service.ipapiservice.banned-country-codes}") List<String> bannedCountryCodes,
                        @Value("${spring.giftandgo.ipapi.service.ipapiservice.data-centre-providers}") List<String> bannedDataCentreProviders
    ) {
        this.ipApiClient = ipApiClient;
        this.listOfBannedCountryCodes = bannedCountryCodes;
        this.listOfBannedDataCentreProviders = bannedDataCentreProviders;
    }

    @Override
    public IpApiResponse httpRetrieveAndValidateIpIsWhitelisted(String checkThisIpAddress) {
        return ipApiClient.doValidateForWhitelistedIpAddress(checkThisIpAddress);
    }

    @Override
    public boolean incomingHttpRequestDoesMatchBannedIpAddressList(String incomingHttpRequestCountryCode) {

        return matchedIpForAnyCountryCodesOnBannedListSpainUsaChina.test(incomingHttpRequestCountryCode, listOfBannedCountryCodes);
    }

    @Override
    public boolean incomingHttpRequestDoesMatchBannedDataCentreProviderList(String incomingHttpDataCentreProviderOrg, String incomingHttpDataCentreProviderAs, String incomingHttpDataCentreProviderIsp) {

        List<String> listOfDataCentreProviderMetadataParameters = List.of(incomingHttpDataCentreProviderOrg, incomingHttpDataCentreProviderAs, incomingHttpDataCentreProviderIsp);

        return
            listOfDataCentreProviderMetadataParameters
                    .stream()
                    .map(dataCentreProviderMd -> matchedIpForAnyDataCentreProvidersOnBannedListAwsGcpAzure.test(dataCentreProviderMd, listOfBannedDataCentreProviders))
                    .filter(result -> result)
                    .findAny()
                    .orElse(false);
    }

    private final BiPredicate<String, String> matchedIpForOneCountryCodeOrDataCentreProviderSpainUsaChinaOrAwsGcpAzure = (incomingCountryCode, thisBannedCountryCode) ->
        (incomingCountryCode.toLowerCase().contains(thisBannedCountryCode.toLowerCase()));

    private final BiPredicate<String, List<String>> matchedIpForAnyCountryCodesOnBannedListSpainUsaChina = (incomingCountryCode, thisBannedCountryCodes) -> {
        if (thisBannedCountryCodes==null || thisBannedCountryCodes.size()<=0) return false;
        Optional<String> matchedBannedCountryCodeOpt =
            thisBannedCountryCodes.stream().filter(thisBannedCountryCode -> matchedIpForOneCountryCodeOrDataCentreProviderSpainUsaChinaOrAwsGcpAzure.test(incomingCountryCode, thisBannedCountryCode)).findAny();

        if (matchedBannedCountryCodeOpt.isPresent()) {
            log.info("Incoming http-request does belong to a banned whitelist of ip addresses, value that matched was {} with this {}", incomingCountryCode, matchedBannedCountryCodeOpt.get());
            return true;
        } else {
            log.info("Incoming http-request does not belong to a banned whitelist of ip addresses");
            return false;
        }
    };

    /// /////////////////////////////

    private final BiPredicate<String, List<String>> matchedIpForAnyDataCentreProvidersOnBannedListAwsGcpAzure = (incomingDataCentreProvider, thisBannedDataCentreProvider) -> {
        if (thisBannedDataCentreProvider==null || thisBannedDataCentreProvider.size()<=0) return false;
        Optional<String> matchedBannedDataCentreProviderOpt =
                thisBannedDataCentreProvider.stream().filter(aBannedDataCentreProvider -> matchedIpForOneCountryCodeOrDataCentreProviderSpainUsaChinaOrAwsGcpAzure.test(incomingDataCentreProvider, aBannedDataCentreProvider)).findAny();

        if (matchedBannedDataCentreProviderOpt.isPresent()) {
            log.info("Incoming http-request does belong to a banned whitelist of data centre providers, value that matched was {} with this {}", incomingDataCentreProvider, matchedBannedDataCentreProviderOpt.get());
            return true;
        } else {
            log.info("Incoming http-request does not belong to a banned whitelist of data centre providers");
            return false;
        }
    };
}
