// Class 4: the shop policies become searchable pieces, and answers come only from them.
package com.scaler.shopnest.assistant.policy;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class PolicyService {

    public record Answer(String answer, List<String> sources) {} // Class 5

    private final EmbeddingModel embeddingModel; // text in, numbers out
    private final ChatClient chat;               // text in, text out
    private final File indexFile;
    private SimpleVectorStore store;

    public PolicyService(EmbeddingModel embeddingModel, ChatClient.Builder builder,
                         @Value("${shopnest.policy-index-file}") String indexFile) {
        this.embeddingModel = embeddingModel;
        this.chat = builder
                .defaultAdvisors(new SimpleLoggerAdvisor(Ordered.LOWEST_PRECEDENCE - 1)) // prints what we send to the model
                .build();
        this.indexFile = new File(indexFile);
        this.store = SimpleVectorStore.builder(embeddingModel).build();
        if (this.indexFile.exists()) {
            store.load(this.indexFile); // the numbers are already saved, so a restart does not make them again
        }
    }

    // Once: cut the policies into pieces, turn every piece into numbers, and save them.
    public int index() throws IOException {
        List<Document> pieces = new ArrayList<>();
        for (Resource file : new PathMatchingResourcePatternResolver().getResources("classpath:policies/*.md")) {
            String name = file.getFilename();
            // Class 5: every piece carries the name of its file, and who may read it.
            Map<String, Object> labels = Map.of("file", name, "audience", name.startsWith("staff-") ? "staff" : "customer");
            String[] parts = file.getContentAsString(StandardCharsets.UTF_8).split("\n## ");
            if (parts.length == 1) { // Class 5: no headings, so we cut by size
                pieces.addAll(TokenTextSplitter.builder()
                        .withChunkSize(100)
                        .withChunkOverlap(20)
                        .build()
                        .split(new Document(parts[0], labels)));
            }
            // parts[0] is only the title of the file, so we start from 1.
            for (int i = 1; i < parts.length; i++) {
                pieces.add(new Document(parts[i].strip(), labels));
            }
        }
        pieces.forEach(p -> p.setContentFormatter((piece, mode) -> piece.getText())); // Class 5: only the text becomes numbers, not the labels
        store = SimpleVectorStore.builder(embeddingModel).build(); // a fresh store, so old pieces do not stay
        store.add(pieces);                                         // calls the embedding model for every piece
        store.save(indexFile);
        return pieces.size();
    }

    // On every question: find the pieces whose meaning is closest.
    public List<Document> search(String question, boolean staff) {
        return store.similaritySearch(request(question, staff));
    }

    // Class 5: the rules of every search, in one place. Every endpoint must use it.
    private SearchRequest request(String question, boolean staff) {
        return SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.65) // a weak match is no match
                .filterExpression(staff ? "audience in ['customer', 'staff']" : "audience == 'customer'")
                .build();
    }

    // Find the pieces, put them in the prompt, and let the model answer from them.
    public Answer ask(String question, boolean staff) {
        List<Document> pieces = search(question, staff);
        // Class 5: nothing found means nothing to answer from. Java says so, and the chat model is not called.
        if (pieces.isEmpty()) {
            return new Answer("I could not find this in our shop policies.", List.of());
        }
        String policies = pieces.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));
        String answer = chat.prompt()
                .system(s -> s.text("""
                        You answer ShopNest customers.
                        Answer only from the shop policies below. If the answer is not in them, say you don't know.
                        If a rule has a condition or an exception, always mention it.

                        {policies}""").param("policies", policies))
                .user(question)
                .call()
                .content();
        // Class 5: the files behind the answer, so Asha and our support team can check it
        List<String> sources = pieces.stream().map(p -> (String) p.getMetadata().get("file")).distinct().toList();
        return new Answer(answer, sources);
    }

    // The same job with Spring AI's ready-made advisor: it searches and adds the pieces for us.
    public String askWithAdvisor(String question, boolean staff) {
        return chat.prompt()
                .advisors(QuestionAnswerAdvisor.builder(store)
                        .searchRequest(request(question, staff))
                        .build())
                .user(question)
                .call()
                .content();
    }
}
