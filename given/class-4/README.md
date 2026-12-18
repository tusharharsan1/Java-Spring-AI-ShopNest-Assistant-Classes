# ShopNest Assistant: Class 4 given files

Class repository: https://github.com/tusharharsan1/Java-Spring-AI-ShopNest-Assistant-Classes

Start from the project at the end of the last class (`git checkout class-3`), then add these. The finished Class 4 code is tag `class-4`.

| File | Where it goes | When |
|---|---|---|
| `policies/returns.md`, `delivery.md`, `payment.md`, `warranty.md` | `src/main/resources/policies/` | Before class |
| `policy/PolicyService.java` | `src/main/java/com/scaler/shopnest/assistant/policy/`. A starter: we type `index`, `search` and `ask` in class | Before class |
| `policy/PolicyController.java` | same folder. A starter: we type three endpoints in class | Before class |
| `policy/CompareController.java` | same folder. Complete | Before class |
| `test/PolicyServiceTest.java` | `src/test/java/com/scaler/shopnest/assistant/policy/` | After `index` and `search` are typed (its tests fail before that) |
| `postman/ShopNest-Assistant.postman_collection.json` | Import into Postman (it replaces the old one) | Before class |

**Add to `pom.xml`**, inside `<dependencies>`, and reload Maven before class:

```xml
<!-- The embedding model, the vector store, and the ready-made RAG advisor -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-embedding</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vector-store</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vector-store-advisor</artifactId>
</dependency>
```

**Add to `application.properties`:**

```properties
# The model that turns text into numbers, and the file that keeps those numbers
spring.ai.google.genai.embedding.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
shopnest.policy-index-file=policy-index.json
```

**Add `policy-index.json` to `.gitignore`.** The app makes this file again whenever you build the index.
