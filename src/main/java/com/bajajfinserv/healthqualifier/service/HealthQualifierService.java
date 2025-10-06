package com.bajajfinserv.healthqualifier.service;

import com.bajajfinserv.healthqualifier.dto.SolutionRequest;
import com.bajajfinserv.healthqualifier.dto.WebhookRequest;
import com.bajajfinserv.healthqualifier.dto.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HealthQualifierService {
    
    private static final Logger logger = LoggerFactory.getLogger(HealthQualifierService.class);
    
    private static final String WEBHOOK_GENERATION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String SOLUTION_SUBMISSION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    @Autowired
    private RestTemplate restTemplate;
    
    public void processHealthQualifier() {
        try {
            logger.info("Starting Health Qualifier process...");
            
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            logger.info("Webhook generated successfully: {}", webhookResponse.getWebhook());
            
            // Step 2: Solve SQL problem and prepare solution
            String sqlQuery = solveSqlProblem();
            logger.info("SQL query prepared: {}", sqlQuery);
            
            // Step 3: Submit solution
            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken(), sqlQuery);
            logger.info("Solution submitted successfully!");
            
        } catch (Exception e) {
            logger.error("Error processing Health Qualifier: ", e);
            throw new RuntimeException("Failed to process Health Qualifier", e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<WebhookResponse> response = restTemplate.exchange(
            WEBHOOK_GENERATION_URL,
            HttpMethod.POST,
            entity,
            WebhookResponse.class
        );
        
        return response.getBody();
    }
    
    private String solveSqlProblem() {
        // SQL Query to find the highest salary that was credited to an employee,
        // but only for transactions that were not made on the 1st day of any month.
        // Along with the salary, extract employee data like name, age and department.
        
        return """
            SELECT 
                p.AMOUNT AS SALARY,
                CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
                TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
                d.DEPARTMENT_NAME
            FROM PAYMENTS p
            INNER JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
            INNER JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
            WHERE DAY(p.PAYMENT_TIME) != 1
            ORDER BY p.AMOUNT DESC
            LIMIT 1;
            """;
    }
    
    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        SolutionRequest request = new SolutionRequest(sqlQuery);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        
        HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
            SOLUTION_SUBMISSION_URL,
            HttpMethod.POST,
            entity,
            String.class
        );
        
        logger.info("Solution submission response: {}", response.getBody());
    }
}
