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
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class PolicyService {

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
        // TODO Part 3: cut every policy file into pieces, store them and save the index
        return 0;
    }

    // On every question: find the three pieces whose meaning is closest.
    public List<Document> search(String question) {
        // TODO Part 4: find the three closest pieces
        return List.of();
    }

    // Find the pieces, put them in the prompt, and let the model answer from them.
    public String ask(String question) {
        // TODO Part 5: put the pieces in the prompt and ask the model
        return "";
    }

    // The same job with Spring AI's ready-made advisor: it searches and adds the pieces for us.
    public String askWithAdvisor(String question) {
        return chat.prompt()
                .advisors(QuestionAnswerAdvisor.builder(store)
                        .searchRequest(SearchRequest.builder().topK(3).build())
                        .build())
                .user(question)
                .call()
                .content();
    }
}
