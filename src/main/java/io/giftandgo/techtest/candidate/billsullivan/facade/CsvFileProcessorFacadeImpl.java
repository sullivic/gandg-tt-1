package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import io.giftandgo.techtest.candidate.billsullivan.service.IpApiServiceInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.MultipleLineProcessorServiceInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class CsvFileProcessorFacadeImpl implements CsvFileProcessorFacadeInterface {

    private final IpApiServiceInterface ipApiService;
    private final MultipleLineProcessorServiceInterface multipleLineProcessorService;

    public CsvFileProcessorFacadeImpl(
            IpApiServiceInterface ipApiService,
            MultipleLineProcessorServiceInterface multipleLineProcessorService) {
        this.ipApiService = ipApiService;
        this.multipleLineProcessorService = multipleLineProcessorService;
    }

    @Override
    public Either<String/*Error message*/, Optional<List<OutputFileServiceDto>>> checkIpWhitelistedThenProcessUploadedFileContents(List<String> listOfLinesOfFileAsStrings, String requestCheckThisIpAddress) {
        IpApiResponse ipApiResponse = ipApiService.retrieveThenValidateIpIsWhitelisted(requestCheckThisIpAddress);
        if (ipApiResponse == null) return Either.left("Refusing to service this request: due to could not retrieve Ip metadata associated with this client"); // fail status returned. due to could not retrieve Ip metadata associated with this client;
        boolean matchAnyDataCentreProvider = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        if (matchAnyDataCentreProvider) return Either.left("The data-centre-provider associated with your Ip-address is banned from using this Restful endpoint api uri"); // fail status returned. the data-centre-provider associated with your Ip is banned from using this Restful endpoint api uri.
        boolean matchAnyCountryCodeFromIpAddress = ipApiService.incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode());
        if (matchAnyCountryCodeFromIpAddress) return Either.left("The country-code associated with your Ip is banned from using this Restful endpoint"); // fail status returned. the country-code associated with your Ip is banned from using this Restful endpoint.
        // NOTE: do not return this immediately, because we may want to put a debug line in here TEMPORARY
        Optional<List<OutputFileServiceDto>> outputFileServiceDtoListOptional = multipleLineProcessorService.handleAllLinesOfUploadedFile(listOfLinesOfFileAsStrings, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        return Either.right(outputFileServiceDtoListOptional); // success here.
    }
}
