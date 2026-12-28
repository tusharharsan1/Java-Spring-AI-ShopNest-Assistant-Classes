# ShopNest Assistant: Class 6 given files

Class repository: https://github.com/tusharharsan1/Java-Spring-AI-ShopNest-Assistant-Classes

Start from the project at the end of the last class (`git checkout class-5`), then add these. The finished Class 6 code is tag `class-6`.

All Java files go under `src/main/java/com/scaler/shopnest/assistant/`, and the test goes under `src/test/java/com/scaler/shopnest/assistant/chat/`.

| File | What it is | When |
|---|---|---|
| `chat/ShopTools.java` | Starter with `TODO` lines. We type the three tools, and in Part 7 one more line in each | Before class |
| `chat/AssistantService.java` | Starter with `TODO` lines. The method `steps` is complete. It replaces the old one | Before class |
| `chat/ToolErrors.java` | Starter with one `TODO` | Before class |
| `chat/ChatController.java` | Complete. It passes the staff flag on, and has the new `/chat/stream` and `/chat/steps`. It replaces the old one | Before class |
| `chat/ShortLog.java` | Complete. The log of the model calls, short enough to read together | Before class |
| `catalog/CatalogClient.java` | Complete. One new log line. It replaces the old one | Before class |
| `orders/OrderRepo.java` | Complete. One new method, `findByUserId`. It replaces the old one | Before class |
| `policy/PolicyController.java` | Complete. `isStaff` is now public. It replaces the old one | Before class |
| `chat/LazyTools.java` | Two tools with lazy cards, for "Your turn" | In Part 6 |
| `test/ToolLoopTest.java` | Complete. A fake model that we control | Before class. After Part 5, 6 of the 8 tests are green. The tests for the stream and for the steps need Part 7 |
| `saved-logs/` | Eleven logs from a real run, for a slow day, or if you can't run the app | When you need them |
| `predict-and-reveal.html` | Nine boards with a question and its answer. Open it in a browser. The right arrow key shows the answer | During the class |
| `postman/ShopNest-Assistant.postman_collection.json` | Import into Postman (it replaces the old one) | Before class |

**`pom.xml` does not change.** Tools are already in the libraries we have.

**Add these lines to `application.properties` before class.** They make the log short, and they show which customer id the database query uses:

```properties
# Class 6: a short log. It prints every tool that runs, and every database query with its values.
logging.pattern.console=%clr(%d{HH:mm:ss.SSS}){faint} %clr(%-5p) %m%n%wEx{5}
logging.level.org.springframework.ai.model.tool.DefaultToolCallingManager=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
```

**Setup in Postman, once:** send requests **0a to 0j** of the folder **Class 6** in order. They create a second customer (Ravi) and one backpack order for each customer: Asha pays 45 dollars, and Ravi pays 32 in a sale. The last one builds the policy index.

For request 18 you also need the staff user from last class. Send **Class 5 > 0b. Log in staff** first.

**The free Gemini plan allows 15 model calls in one minute.** One question with tools needs 2 or 3 of them, so send about 5 questions a minute. Above that, the answer is a `500` after a long wait. Wait one minute and send it again.
