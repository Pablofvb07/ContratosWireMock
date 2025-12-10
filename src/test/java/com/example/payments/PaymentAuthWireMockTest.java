package com.example.payments;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

class PaymentAuthWireMockTest {

    private static WireMockServer wireMockServer;

    @BeforeAll
    static void setup() {
        wireMockServer = new WireMockServer(8080);
        wireMockServer.start();
        configureFor("localhost", 8080);

        String responseBody = "{"
                + "\"authorized\":true,"
                + "\"authorizationCode\":\"ABC123\""
                + "}";

        stubFor(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", equalTo("application/json"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));
    }

    @AfterAll
    static void tearDown() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    void shouldAuthorizePaymentWithWireMock() {
        RestTemplate restTemplate = new RestTemplate();
        String url = "http://localhost:8080/payments/authorize";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String reqJson = "{\"cardNumber\":\"4111111111111111\",\"amount\":100.0,\"currency\":\"USD\"}";

        HttpEntity<String> request = new HttpEntity<>(reqJson, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, request, String.class);

        Assertions.assertEquals(200, response.getStatusCode().value());
        Assertions.assertNotNull(response.getBody());
        Assertions.assertTrue(response.getBody().contains("\"authorized\":true"));
    }
}
