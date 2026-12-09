# ShopNest Assistant: Class 1 starter

## What is in this folder

- `shopnest-assistant/`: the starter project. It has the `pom.xml`, `application.properties` and the main class. In class we add two files to it.
- `postman/ShopNest-Class1.postman_collection.json`: every request of the class.
- `seed/products.csv`: 30 products (laptops, phones, headphones, monitors and accessories) for the catalog.

## Before class (about 20 minutes)

1. **Install:** Java 17 or newer, Maven and Postman.
2. **Get your own Gemini key:**
   - Open Google AI Studio (aistudio.google.com), sign in, and click **Get API key**, then **Create API key**.
   - The free tier is enough. It allows about 15 requests a minute for each key, so do not share your key.
3. **Save the key as an environment variable**, never in a file of the project:
   - Mac or Linux: add `export GEMINI_API_KEY=your-key` to `~/.zshrc` (or `~/.bashrc`), then open a new terminal.
   - Windows: `setx GEMINI_API_KEY "your-key"`, then open a new terminal.
4. **Postman:**
   - Import the collection.
   - Open the collection, go to **Variables**, and put your key in the **Current value** of `geminiKey`. Current values stay on your laptop.
   - Send **0 Setup > Check your Gemini key**. A 200 with a short hello means the key works.
5. **Start MySQL and the auth service** (port 8081), then send **Sign up (once)** and **Log in (saves token)**.
   - If Kafka is not running, sign up may answer 500, but the user is saved and log in works.
6. **Start Redis and the catalog service** (port 8080). Then load the products once:
   - Right-click the folder **0b Seed the catalog**, choose **Run**, pick `seed/products.csv` as the data file, and run it. It adds 30 products.
7. **Check that the starter starts:** inside `shopnest-assistant/` run `mvn spring-boot:run`. It should start on port 8086. Stop it with Ctrl+C.
