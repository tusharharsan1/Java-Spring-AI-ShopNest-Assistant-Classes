# ShopNest Assistant: the code of every class

This is the project we build in the Spring AI module: a shopping assistant for ShopNest, built with Spring Boot 4.1.3, Spring AI and Gemini. Classes 1 and 2 use Spring AI 2.0.3; from Class 3 on, Spring AI 2.1.0.

**One commit for each class.** The commit "Class N" holds the project as it is at the end of class N. Each one also has a tag, so you can jump straight to it.

| Class | Tag | What the class adds |
|---|---|---|
| 1. Intro to LLMs and Prompt Engineering | `class-1` | `POST /chat`: one `ChatClient` call with the shop's rules |
| 2. Turning Messy Input into Trusted Data | `class-2` | `POST /find`: the model fills `SearchCriteria` (structured output), Java checks it, the catalog service returns real products |
| 3. Memory, retry loops and safe confirmation | `class-3` | Chat memory per chat (`conversationId`), the logger that prints every model call, `validateSchema()`, and `POST /proposals` + `/proposals/{id}/confirm`: Java makes and checks the order, saved in MySQL |
| 4. Embeddings, vector search and grounded answers | `class-4` | `POST /policies/index`, `/policies/search`, `/policies/ask` and `/policies/ask-with-advisor` (the ready-made `QuestionAnswerAdvisor`), plus `/compare` for three sentences: the shop's policy files become searchable pieces, and the model answers only from the pieces we find |
| 5. Making RAG trustworthy: chunking, access filters and retrieval quality | `class-5` | Staff text never reaches a customer (a label on every piece, a filter from the token's role), a minimum score of 0.65, "I could not find this" from Java without a model call, the source files in every answer, long files cut by size with an overlap, and `POST /policies/check`: 12 questions that show if a change helped |
| 6. Giving AI hands: tool calling and the agent loop | `class-6` | The model may ask for three tools: `searchProducts`, `myOrders` and `searchPolicies`. Java checks every request, takes the customer and the staff role from the login, sends a safe sentence when a tool fails, and stops the loop after 5 calls of one tool or 8 in total. `POST /chat/stream` sends the answer piece by piece, and `POST /chat/steps` shows the customer every step while it is running |

## Before a class: the given files

The folder `given/` has the files to add **before** each class. Some are starters with `TODO` lines that we fill in during class, so they are not the same as the finished code.

| Class | Folder | Start from |
|---|---|---|
| 1 | `given/class-1/` | Nothing. It holds the starter project. |
| 2 | `given/class-2/` | Tag `class-1` |
| 3 | `given/class-3/` | Tag `class-2` |
| 4 | `given/class-4/` | Tag `class-3` |
| 5 | `given/class-5/` | Tag `class-4` |
| 6 | `given/class-6/` | Tag `class-5` |

Each folder has a `README.md` that says where every file goes, and which lines to add to `pom.xml` and `application.properties`.

An older tag doesn't have the folders of later classes. So open the folder on GitHub, or copy it out, before you run `git checkout`.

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

`mvn test` runs the Java checks on `SearchCriteria`, from Class 3 on the order rules, from Class 4 on the policy index and search, and from Class 6 on the tool loop with a fake model. They need no key, no MySQL and no other service.

## Run it

1. Start the assistant in this folder with `mvn spring-boot:run`. It starts on port 8086.
2. In Postman, import `postman/ShopNest-Assistant.postman_collection.json`.
3. Send **0 Setup > Sign up (once)**, then **Log in (saves token)**. Every request to the assistant needs this token.
4. Load the products once: right-click the folder **0b Seed the catalog**, choose **Run**, pick `postman/products.csv` as the data file, and run it. It adds 30 products. Running it again adds copies.
5. From Class 5 you also need a staff user. Send **Class 5 > 0a. Sign up the staff user (once)**, run `UPDATE users SET role='ADMIN' WHERE email='staff@shopnest.test';` in the database of the auth service, then send **0b. Log in staff**.
6. From Class 6 you also need a second customer and two orders. Send **Class 6 > 0a** to **0j** in order.
7. Open the folder of the class and send its requests in order.

The free Gemini plan allows 15 model calls in one minute. From Class 6 one question can need 2 or 3 calls. If you get a `500` after a long wait, wait one minute and send it again.
