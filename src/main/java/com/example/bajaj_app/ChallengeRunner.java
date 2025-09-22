//package com.example.bajaj_app;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.http.*;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestTemplate;
//
//@Component
//public class ChallengeRunner implements CommandLineRunner {
//
//    private final RestTemplate restTemplate;
//
//    public ChallengeRunner() {
//        this.restTemplate = new RestTemplate();
//    }
//
//    @Override
//    public void run(String... args) {
//        try {
//            // Step 1: Generate Webhook
//            System.out.println("Step 1: Webhook generate karne ke liye request bhej rahe hain...");
//
//            String yourRegNo = "REG12347"; // Apna registration number
//            WebhookRequestBody requestBody = new WebhookRequestBody("John Doe", yourRegNo, "john@example.com");
//
//            String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
//
//            ResponseEntity<WebhookResponse> responseEntity = restTemplate.postForEntity(
//                    generateWebhookUrl,
//                    requestBody,
//                    WebhookResponse.class
//            );
//
//            WebhookResponse response = responseEntity.getBody();
//            if (response == null) {
//                System.out.println("Response body empty hai. Process band ho raha hai.");
//                return;
//            }
//
//            String webhookUrl = response.getWebhook();
//            String accessToken = response.getAccessToken();
//
//            System.out.println("Webhook URL: " + webhookUrl);
//            System.out.println("Access Token: " + accessToken);
//
//            // Step 2: SQL Query solve karna
//            System.out.println("Step 2: SQL query solve kar rahe hain...");
//            String finalQuery;
//            int lastTwoDigits = Integer.parseInt(yourRegNo.substring(yourRegNo.length() - 2));
//
//            if (lastTwoDigits % 2 != 0) { // Odd regNo
//                finalQuery =
//                        "SELECT Customers.CustomerName " +
//                        "FROM Customers " +
//                        "JOIN Orders ON Customers.CustomerID = Orders.CustomerID " +
//                        "WHERE Orders.OrderDate >= '1996-07-04' AND Orders.OrderDate < '1996-08-01' " +
//                        "GROUP BY Customers.CustomerName " +
//                        "HAVING COUNT(Orders.OrderID) > 5;";
//            } else { // Even regNo
//                finalQuery =
//                        "SELECT Product.ProductName, SUM(OrderDetail.Quantity) AS TotalQuantity " +
//                        "FROM Product " +
//                        "JOIN OrderDetail ON Product.ProductID = OrderDetail.ProductID " +
//                        "GROUP BY Product.ProductName " +
//                        "ORDER BY TotalQuantity DESC " +
//                        "LIMIT 10;";
//            }
//
//            System.out.println("SQL query ready ho gayi hai.");
//
//            // Step 3: Solution submit karna
//            System.out.println("Step 3: Solution submit kar rahe hain...");
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.set("Authorization", "Bearer " + accessToken);
//            headers.setContentType(MediaType.APPLICATION_JSON);
//
//            FinalSolutionBody solutionBody = new FinalSolutionBody(finalQuery);
//            HttpEntity<FinalSolutionBody> requestEntity = new HttpEntity<>(solutionBody, headers);
//
//            ResponseEntity<String> submitResponse = restTemplate.exchange(
//                    webhookUrl,
//                    HttpMethod.POST,
//                    requestEntity,
//                    String.class
//            );
//
//            System.out.println("Solution successfully submit ho gaya!");
//            System.out.println("Server Response: " + submitResponse.getBody());
//
//        } catch (Exception e) {
//            System.out.println("Process mein koi error aaya:");
//            e.printStackTrace();
//        }
//    }
//}

package com.example.bajaj_app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class ChallengeRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public ChallengeRunner() {
        // Buffering factory so we can read body multiple times for logging
        this.restTemplate = new RestTemplate(new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()));

        // Add logging interceptor
        this.restTemplate.setInterceptors(Collections.singletonList(new ClientHttpRequestInterceptor() {
            @Override
            public ClientHttpResponse intercept(org.springframework.http.HttpRequest request, byte[] body,
                                                ClientHttpRequestExecution execution) throws java.io.IOException {
                System.out.println("---- OUTGOING REQUEST ----");
                System.out.println("URI: " + request.getURI());
                System.out.println("Method: " + request.getMethod());
                System.out.println("Headers: " + request.getHeaders());
                System.out.println("Body: " + new String(body, StandardCharsets.UTF_8));
                ClientHttpResponse response = execution.execute(request, body);

                System.out.println("---- RESPONSE ----");
                System.out.println("Status code: " + response.getStatusCode());
                String respBody = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))
                        .lines().collect(Collectors.joining("\n"));
                System.out.println("Response body: " + respBody);
                return response;
            }
        }));
    }

    @Override
    public void run(String... args) {
        try {
            System.out.println("Step 1: Webhook generate karne ke liye request bhej rahe hain...");

            String yourRegNo = "REG12347"; // change if needed
            WebhookRequestBody requestBody = new WebhookRequestBody("John Doe", yourRegNo, "john@example.com");

            String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            ResponseEntity<WebhookResponse> responseEntity = restTemplate.postForEntity(
                    generateWebhookUrl,
                    requestBody,
                    WebhookResponse.class
            );

            WebhookResponse response = responseEntity.getBody();
            if (response == null) {
                System.out.println("Response body empty hai. Process band ho raha hai.");
                return;
            }

            String webhookUrl = response.getWebhook();
            String accessToken = response.getAccessToken();

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            // Step 2: SQL Query choose karna
            System.out.println("Step 2: SQL query solve kar rahe hain...");
            String finalQuery;
            int lastTwoDigits = Integer.parseInt(yourRegNo.substring(yourRegNo.length() - 2));

            if (lastTwoDigits % 2 != 0) { // Odd regNo -> Question 1
                finalQuery =
                        "SELECT Customers.CustomerName " +
                        "FROM Customers " +
                        "JOIN Orders ON Customers.CustomerID = Orders.CustomerID " +
                        "WHERE Orders.OrderDate >= '1996-07-04' AND Orders.OrderDate < '1996-08-01' " +
                        "GROUP BY Customers.CustomerName " +
                        "HAVING COUNT(Orders.OrderID) > 5;";
            } else { // Even regNo -> Question 2
                finalQuery =
                        "SELECT Product.ProductName, SUM(OrderDetail.Quantity) AS TotalQuantity " +
                        "FROM Product " +
                        "JOIN OrderDetail ON Product.ProductID = OrderDetail.ProductID " +
                        "GROUP BY Product.ProductName " +
                        "ORDER BY TotalQuantity DESC " +
                        "LIMIT 10;";
            }

            System.out.println("SQL query ready: " + finalQuery);

            // Step 3: Submit solution (try plain token first, if 401 then retry with Bearer)
            System.out.println("Step 3: Solution submit kar rahe hain...");

            FinalSolutionBody solutionBody = new FinalSolutionBody(finalQuery);

            // Try 1: Authorization header = token (no Bearer)
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", accessToken); // per task description: Authorization: <accessToken>
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<FinalSolutionBody> requestEntity = new HttpEntity<>(solutionBody, headers);

            try {
                ResponseEntity<String> submitResponse = restTemplate.exchange(
                        webhookUrl,
                        HttpMethod.POST,
                        requestEntity,
                        String.class
                );
                System.out.println("✅ Solution submitted (no Bearer). Server response: " + submitResponse.getBody());
            } catch (HttpClientErrorException ex) {
                System.out.println("First attempt failed with status: " + ex.getStatusCode());
                System.out.println("Response body: " + ex.getResponseBodyAsString());

                // If 401, retry with Bearer prefix
                if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                    System.out.println("Retrying with 'Bearer ' prefix...");

                    HttpHeaders headers2 = new HttpHeaders();
                    headers2.set("Authorization", "Bearer " + accessToken);
                    headers2.setContentType(MediaType.APPLICATION_JSON);
                    HttpEntity<FinalSolutionBody> requestEntity2 = new HttpEntity<>(solutionBody, headers2);

                    try {
                        ResponseEntity<String> submitResponse2 = restTemplate.exchange(
                                webhookUrl,
                                HttpMethod.POST,
                                requestEntity2,
                                String.class
                        );
                        System.out.println("✅ Solution submitted (with Bearer). Server response: " + submitResponse2.getBody());
                    } catch (HttpClientErrorException ex2) {
                        System.out.println("Retry also failed with status: " + ex2.getStatusCode());
                        System.out.println("Response body: " + ex2.getResponseBodyAsString());
                    }
                } else {
                    System.out.println("Submission failed (not 401). Please check response above.");
                }
            }

        } catch (Exception e) {
            System.out.println("Process mein koi unexpected error aaya:");
            e.printStackTrace();
        }
    }
}
