# ShopNest Assistant: the code of every class

This is the project we build in the Spring AI module: a shopping assistant for ShopNest, built with Spring Boot 4.1.3, Spring AI and Gemini. Classes 1 and 2 use Spring AI 2.0.3; from Class 3 on, Spring AI 2.1.0.

**One commit for each class.** The commit "Class N" holds the project as it is at the end of class N. Each one also has a tag, so you can jump straight to it.

| Class | Tag | What the class adds |
|---|---|---|
| 1. Intro to LLMs and Prompt Engineering | `class-1` | `POST /chat`: one `ChatClient` call with the shop's rules |
| 2. Turning Messy Input into Trusted Data | `class-2` | `POST /find`: the model fills `SearchCriteria` (structured output), Java checks it, the catalog service returns real products |
| 3. Workflow, memory and safe confirmation | `class-3` | Chat memory per chat (`conversationId`), the logger that prints every model call, `validateSchema()`, and `POST /proposals` + `/proposals/{id}/confirm`: Java makes and checks the order, saved in MySQL |
| 4. Embeddings, vector search and grounded answers | `class-4` | `POST /policies/index`, `/policies/search` and `/policies/ask`: the shop's policy files become searchable pieces, and the model answers only from the pieces we find |

## Get the code of one class

```bash
git clone <this repository's link>
cd Java-Spring-AI-ShopNest-Assistant-Classes
git checkout class-1
```

To see only what a class added, open its commit on GitHub, or run `git diff class-1 class-2`.

## What you need

1. Java 17 or newer, Maven and Postman.
2. **Your own Gemini key** from Google AI Studio (aistudio.google.com > Get API key > Create API key). The free tier is enough. Do not share your key with others.
3. **Keep the key in an environment variable**, never in a file of this project:
   - Mac or Linux: add `export GEMINI_API_KEY=your-key` to `~/.zshrc` (or `~/.bashrc`), then open a new terminal.
   - Windows: `setx GEMINI_API_KEY "your-key"`, then open a new terminal.
   - From Class 3 the assistant also saves orders in MySQL. Put your MySQL root password in `DB_PASSWORD` the same way. The database `assistant` is made on the first start.
4. **The ShopNest services:** MySQL and the auth service on port 8081, and Redis and the catalog service on port 8080.

## Tests

`mvn test` runs the Java checks on `SearchCriteria`, from Class 3 on the order rules, and from Class 4 on the policy index. They need no key, no MySQL and no other service.

## Run it

1. Start the assistant in this folder with `mvn spring-boot:run`. It starts on port 8086.
2. In Postman, import `postman/ShopNest-Assistant.postman_collection.json`.
3. Send **0 Setup > Sign up (once)**, then **Log in (saves token)**. Every request to the assistant needs this token.
4. Load the products once: right-click the folder **0b Seed the catalog**, choose **Run**, pick `postman/products.csv` as the data file, and run it. It adds 30 products. Running it again adds copies.
5. Open the folder of the class and send its requests in order.
