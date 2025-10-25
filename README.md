# \# Gift And Go Technical Assessment



GandG sent the following file: G\&G test .docx



\## Role: Java Backend Server side engineer. (Senior)







\## Stack used.



Java JDK 17 (usually I have been using JDK-21)

Spring-boot version 3.5



\## Tasks. List. which achieved and which omitted.



1. SpringBootApplication. complete with controller, service, repository and (http)client layers.
2. Controller that allows a file to be uploaded (form/multi-part) and downloads a processed/handled file.
3. uses the REST endpoint (HTTP POST) to trigger the handling of the uploaded file.
4. All validation steps of the file (effectively csv with different data formats, all checked for correctness)
5. SOLID. I have used "Functional paradigm" to guarantee the Single Responsibility principle: most application configuration properties have been externalised: e.g. number of elements after splitting by delimiter; or which delimiter character to use.
6. I have provided two "different concepts" - the lowest layer we catch exceptions, upper layers we throw a common exception, catch it and process. (to guarantee the endpoint acts in a robust+reliable manner)
7. we also have the "audit log" that had been detailed.
8. we return "successfully processed rows/records" in the file to be received/downloaded by the user; I had used the document (at face value), and just returned this as a csv (delimited by pipe character/symbol), however now reading it, I think you were after a file with a complete json document on each line. Time permitting I will do this.
9. Additional steps for Senior devs:
10. ip-api.com; read the docs, checked parameters in the request and the response body. integrated into our application in the ClientImpl.java layer.
11. country code white-list, blocking is implemented. externalised the list of actual country code values
12. ISP, data centres, implemented this also. if a match is found from the incoming http request then we do not process and return the 403-FORBIDDEN as required.
13. Added the DB to spring-boot. H2-embedded.
14. Created the @Entity for our AuditEntity.java with the required fields. I have documented NULLABLE/NOT-NULL but not really checked much in the DB as to the created schema etc. Time permitting I would do that on my local PostgreSQL that I tend to use here.



NOTE:

* I prefer static imports meaning that the code can be reduced a bit e.g. Mockito.when() becomes when()
* The ClientImpl.java layer has the full wiremock in those tests mocking our the ip-api.com,
* The ControllerIntegrationTest.java; I have the full MockMvc mechanism working now, what is missing is the Wiremock: time permitting I will configure this correctly now \& integrate, hook up and provide the required success/fail scenarios.
* I would suggest that we are missing proper client handling. I prefer to use R4J with proper config for retries and CircuitBreaker. Also we could think about bubbling up any exceptions back to where it is needed in a production system, such that any recovery--> reconciliation mechanism can be done. e.g. posting to a KafkaDLT
* I have used Functional paradigm and some Vavr.
* Builder pattern
* Functional - if we go the full way; it allows each software component to be fully testable; i.e. we can achieve 100% code coverage in SonarQube-Enterprise and zero code smells.
* I have NOT used:- PMD/racerd, checkstyle, find-bugs, sonarLint etc. I would advocate using some tools if working at your place.
* In addition to R4J on the ClientImpl.java I have tried to use the latest RestClient.java for comms, however would suggest we use the non-blocking WebClient.java instead. we can then return a promise (CompletableFuture<XYZ> or Mono<XYZ>) to improve the performance of this.
* Finally, if I am given any new system to build, I also inquire about the functional and non-functional requirements of the system; and in particular I would analyse/estimate the traffic profile \& load that the system would need to support: then I like to use gatling-load-testing suite to test this.
* Proper BDD/cucumber test suite on top.
* Playright for the E2E user-journeys testing across our platform.



\[END].

