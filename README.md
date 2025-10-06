# Bajaj Finserv Health Qualifier

Spring Boot app that automatically solves SQL problem and submits via webhook.

## After Cloning

```cmd
# In project root directory
mvnw.cmd clean package
java -jar target\health-qualifier-0.0.1-SNAPSHOT.jar
```

## Test with Postman

**Request 1: Generate Webhook**
- POST: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- Body: `{"name": "John Doe", "regNo": "REG12347", "email": "john@example.com"}`

**Request 2: Submit Solution**
- POST: `https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`
- Headers: `Authorization: Bearer [token from Request 1]`
- Body: `{"finalQuery": "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p INNER JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID INNER JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1;"}`
