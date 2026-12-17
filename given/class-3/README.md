# ShopNest Assistant: Class 3 given files

Class repository: https://github.com/tusharharsan1/Java-Spring-AI-ShopNest-Assistant-Classes

Start from the project at the end of the last class (`git checkout class-2`), then add these. The finished Class 3 code is tag `class-3`.

| File | Where it goes | When |
|---|---|---|
| `AssistantApplication.java` | `src/main/java/com/scaler/shopnest/assistant/` (replaces the old one; it adds the `SessionRepository` bean) | Before class |
| `catalog/CatalogClient.java` | `src/main/java/com/scaler/shopnest/assistant/catalog/` (replaces the old one; it adds `get(id)`) | Before class |
| `orders/Order.java`, `Proposal.java`, `OrderRepo.java`, `ProposalRepo.java`, `OrderController.java` | `src/main/java/com/scaler/shopnest/assistant/orders/` | Before class |
| `orders/ProposalService.java` | same folder. A starter: `confirm` is missing its four checks, which we type in class | Before class |
| `db/migration/V1__orders_and_proposals.sql` | `src/main/resources/db/migration/` | Before class |
| `test/ProposalServiceTest.java` | `src/test/java/com/scaler/shopnest/assistant/orders/` | In class, after the four checks are typed (two of its tests fail before that) |
| `postman/ShopNest-Assistant.postman_collection.json` | Import into Postman (it replaces the old one) | Before class |

**In `pom.xml`, change the Spring AI version** and reload Maven before class:

```xml
<spring-ai.version>2.1.0</spring-ai.version>
```

**Add to `pom.xml`**, inside `<dependencies>`:

```xml
<!-- The database for orders and proposals -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
<!-- Chat memory (Spring AI session memory) -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-session-advisor</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-model-session</artifactId>
</dependency>
```

**Add to `application.properties`:**

```properties
# Orders and proposals live in MySQL. The password comes from DB_PASSWORD.
spring.datasource.url=jdbc:mysql://localhost:3306/assistant?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
```

We type one more line in class, for the logger.

**Set `DB_PASSWORD`** in the terminal where you run the project, the same way as `GEMINI_API_KEY`.
