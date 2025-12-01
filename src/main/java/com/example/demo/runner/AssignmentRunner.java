package com.example.demo.runner;

import com.example.demo.model.UserRequest;
import com.example.demo.model.WebhookResponse;
import com.example.demo.service.WebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AssignmentRunner implements CommandLineRunner {

    @Autowired
    private WebhookService webhookService;

    @Value("${user.name}")
    private String name;

    @Value("${user.regNo}")
    private String regNo;

    @Value("${user.email}")
    private String email;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Assignment Flow...");

        UserRequest request = new UserRequest(name, regNo, email);
        System.out.println("Generating Webhook for: " + name);

        WebhookResponse response = webhookService.generateWebhook(request);

        if (response != null) {
            System.out.println("Webhook Generated: " + response.getWebhook());
            System.out.println("Access Token Received.");

            // SQL Solution based on requirements:
            // Goal: Identify the employee with the highest total salary in each department.
            // Exclusion: Ignore payment records where the transaction happened on the 1st
            // day of the month.
            // Output Columns: DEPARTMENT_NAME, SALARY, EMPLOYEE_NAME (First + Last), AGE.

            String sqlSolution = "SELECT " +
                    "d.DEPARTMENT_NAME, " +
                    "T.TOTAL_PAYOUT AS SALARY, " +
                    "T.EMPLOYEE_NAME, " +
                    "T.AGE " +
                    "FROM ( " +
                    "    SELECT " +
                    "        e.DEPARTMENT, " +
                    "        SUM(p.AMOUNT) AS TOTAL_PAYOUT, " +
                    "        CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                    "        TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                    "        RANK() OVER (PARTITION BY e.DEPARTMENT ORDER BY SUM(p.AMOUNT) DESC) as rnk " +
                    "    FROM EMPLOYEE e " +
                    "    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                    "    WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                    "    GROUP BY e.DEPARTMENT, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB " +
                    ") T " +
                    "JOIN DEPARTMENT d ON T.DEPARTMENT = d.DEPARTMENT_ID " +
                    "WHERE T.rnk = 1";

            // Check if we have the real question logic implemented
            // Since I don't have the question, I will just log this.
            System.out.println("Submitting solution: " + sqlSolution);

            webhookService.submitSolution(response.getWebhook(), response.getAccessToken(), sqlSolution);
        } else {
            System.err.println("Failed to generate webhook.");
        }
    }
}
