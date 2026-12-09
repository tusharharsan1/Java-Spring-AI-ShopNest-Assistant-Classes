# ShopNest Assistant: Class 2 given files

Class repository: https://github.com/tusharharsan1/Java-Spring-AI-ShopNest-Assistant-Classes

Start from the project at the end of the last class (`git checkout class-1`), then add these. The finished Class 2 code is tag `class-2`.

| File | Where it goes | When |
|---|---|---|
| `catalog/CatalogClient.java` | `src/main/java/com/scaler/shopnest/assistant/catalog/` | Before class |
| `test/SearchCriteriaTest.java` | `src/test/java/com/scaler/shopnest/assistant/chat/` | In class, after `SearchCriteria` is typed (it does not compile before that) |
| `PriceFromText.java` | Anywhere outside the project. Run it with `java PriceFromText.java` | Part 2 |
| `postman/ShopNest-Assistant.postman_collection.json` | Import into Postman (it replaces the old one) | Before class |

**Add to `pom.xml`**, inside `<dependencies>`:

```xml
<!-- RestClient, to call the catalog service. -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-restclient</artifactId>
</dependency>
<!-- JUnit and AssertJ for the given test. -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

**Add to `application.properties`:**

```properties
# Where the catalog service runs, and how long we wait for it.
shopnest.catalog-url=http://localhost:8080
spring.http.clients.connect-timeout=2s
spring.http.clients.read-timeout=10s
```
