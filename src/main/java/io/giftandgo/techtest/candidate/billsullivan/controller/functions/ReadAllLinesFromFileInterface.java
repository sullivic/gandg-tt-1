package io.giftandgo.techtest.candidate.billsullivan.controller.functions;

import java.io.BufferedReader;
import java.util.List;
import java.util.Optional;

public interface ReadAllLinesFromFileInterface {
    Optional<List<String>> readAllReturnListOfString(BufferedReader bufferedReader, long httpRequestStartedAt, String requestUri, String requestIpAddress);
}
