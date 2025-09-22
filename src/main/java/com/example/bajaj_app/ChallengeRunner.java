package com.example.bajaj_app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ChallengeRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public ChallengeRunner() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public void run(String... args) {
        try {
            System.out.println("Step 1: Webhook generate karne ke liye request bhej rahe hain...");

            // Apni details yahan bharein
            String yourRegNo = "REG12347"; // Apne registration number ke last do digits check karein
            WebhookRequestBody requestBody = new WebhookRequestBody("John Doe", yourRegNo, "john@example.com");

            String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            
            // Post request bhejein aur response lein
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

            System.out.println("Webhook URL mil gaya: " + webhookUrl);
            System.out.println("Access Token mil gaya.");

            // Step 2: SQL query solve karein
            System.out.println("Step 2: SQL query solve kar rahe hain...");
            String finalQuery;
            int lastTwoDigits = Integer.parseInt(yourRegNo.substring(yourRegNo.length() - 2));

            if (lastTwoDigits % 2 != 0) { // Odd regNo
                // Q1: https://drive.google.com/file/d/1IeSI6l6KoSQAFfRihIT9tEDICtoz-G/view
                finalQuery = "SELECT Customers.CustomerName FROM Customers JOIN Orders ON Customers.CustomerID = Orders.CustomerID WHERE Orders.OrderDate >= '1996-07-04' AND Orders.OrderDate < '1996-08-01' GROUP BY Customers.CustomerName HAVING COUNT(Orders.OrderID) > 5;";
            } else { // Even regNo
                // Q2: https://drive.google.com/file/d/143MR5cLFrlNEuHzzWJ5RHnEWuijuM9X/view
                finalQuery = "SELECT Product.ProductName, SUM(OrderDetail.Quantity) AS TotalQuantity FROM Product JOIN OrderDetail ON Product.ProductID = OrderDetail.ProductID GROUP BY Product.ProductName ORDER BY TotalQuantity DESC LIMIT 10;";
            }

            System.out.println("SQL query ban gayi hai.");

            // Step 3: Solution submit karein
            System.out.println("Step 3: Solution submit kar rahe hain...");
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            FinalSolutionBody solutionBody = new FinalSolutionBody(finalQuery);
            HttpEntity<FinalSolutionBody> requestEntity = new HttpEntity<>(solutionBody, headers);

            restTemplate.postForObject(webhookUrl, requestEntity, String.class);
            System.out.println("Solution successfully submit ho gaya!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Process mein koi error aaya.");
        }
    }
}