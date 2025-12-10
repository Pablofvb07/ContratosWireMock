package com.example.payments;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@ExtendWith(PactConsumerTestExt.class)
class PaymentAuthPactTest {

    @Pact(consumer = "payments-consumer", provider = "payments-provider")
    public RequestResponsePact createPact(PactDslWithProvider builder) {

        String requestBody = "{"
                + "\"cardNumber\":\"4111111111111111\","
                + "\"amount\":100.0,"
                + "\"currency\":\"USD\""
                + "}";

        String responseBody = "{"
                + "\"authorized\":true,"
                + "\"authorizationCode\":\"ABC123\""
                + "}";

        return builder
                .given("payment can be authorized")
                .uponReceiving("a valid payment authorization request")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(requestBody)
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(responseBody)
                .toPact();
    }

    @Test
    @PactTestFor(providerName = "payments-provider", pactMethod = "createPact")
    void shouldAuthorizePayment(MockServer mockServer) {
        RestTemplate restTemplate = new RestTemplate();

        String url = mockServer.getUrl() + "/payments/authorize";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String reqJson = "{\"cardNumber\":\"4111111111111111\",\"amount\":100.0,\"currency\":\"USD\"}";

        HttpEntity<String> request = new HttpEntity<>(reqJson, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, request, String.class);

        assert response.getStatusCode().value() == 200;
        assert response.getBody() != null;
        assert response.getBody().contains("\"authorized\":true");
    }
}