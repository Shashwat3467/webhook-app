package com.example.webhookapp.service;

import com.example.webhook_app.model.RequestBody;
import com.example.webhook_app.model.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {

        try {
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            RequestBody request = new RequestBody();
            request.setName("John Doe"); 
            request.setRegNo("REG12348");
            request.setEmail("john@example.com");

            System.out.println("Calling generateWebhook API...");

            WebhookResponse response = restTemplate.postForObject(
                    generateUrl,
                    request,
                    WebhookResponse.class
            );

            if (response == null) {
                System.out.println("Failed to get response");
                return;
            }

            String webhookUrl = response.getWebhook();
            String accessToken = response.getAccessToken();

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            String finalQuery = "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME ORDER BY e1.EMP_ID DESC;";

            sendFinalQuery(webhookUrl, accessToken, finalQuery);

        } catch (Exception e) {
            System.out.println("Error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendFinalQuery(String webhookUrl, String token, String query) {

        try {
            System.out.println("Sending final SQL query...");

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("finalQuery", query);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    webhookUrl,
                    entity,
                    String.class
            );

            System.out.println("Response from server:");
            System.out.println(response.getBody());

        } catch (Exception e) {
            System.out.println("Error sending final query: " + e.getMessage());
            e.printStackTrace();
        }
    }
}