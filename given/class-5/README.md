# ShopNest Assistant: Class 5 given files

Class repository: https://github.com/tusharharsan1/Java-Spring-AI-ShopNest-Assistant-Classes

Start from the project at the end of the last class (`git checkout class-4`), then add these. The finished Class 5 code is tag `class-5`.

| File | Where it goes | When |
|---|---|---|
| `policies/staff-discounts.md` | `src/main/resources/policies/` | Before class |
| `policies/care-and-repair.md` | `src/main/resources/policies/` | Before class |
| `policy/SearchCheck.java` | `src/main/java/com/scaler/shopnest/assistant/policy/`. Complete | In Part 3. It does not compile before Part 2 is typed |
| `test/PolicyServiceTest.java` | `src/test/java/com/scaler/shopnest/assistant/policy/`. It replaces the old one | After Part 5. It does not compile before Part 4 is typed |
| `postman/ShopNest-Assistant.postman_collection.json` | Import into Postman (it replaces the old one) | Before class |

**Delete the old `PolicyServiceTest.java` before class.** It calls `search(question)`, and today that method gets a second parameter, so the project would not compile.

**`pom.xml` and `application.properties` do not change.** The text splitter is already in the libraries we have.

**Two checks before class:**

1. In `returns.md`, the laptop return window is **10 days**.
2. One user has the role `ADMIN`. Send **Class 5 > 0a. Sign up the staff user (once)**, then run this in the database of the auth service, and then send **0b. Log in staff**:

```sql
UPDATE users SET role='ADMIN' WHERE email='staff@shopnest.test';
```
