// Class 4 (given): shows how close the meaning of some sentences is.
package com.scaler.shopnest.assistant.policy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore.EmbeddingMath;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CompareController {

    private final EmbeddingModel embeddingModel;

    record Sentences(List<String> sentences) {}

    record Pair(double score, String first, String second) {}

    record Result(int numbersPerSentence, float[] firstFiveNumbers, List<Pair> closestFirst) {}

    @PostMapping("/compare")
    public Result compare(@RequestBody Sentences body) {
        List<String> texts = body.sentences();
        List<float[]> vectors = texts.stream().map(embeddingModel::embed).toList(); // each sentence becomes a list of numbers

        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            for (int j = i + 1; j < texts.size(); j++) {
                double score = EmbeddingMath.cosineSimilarity(vectors.get(i), vectors.get(j)); // higher = closer in meaning
                pairs.add(new Pair(score, texts.get(i), texts.get(j)));
            }
        }
        pairs.sort(Comparator.comparingDouble(Pair::score).reversed());
        return new Result(vectors.get(0).length, Arrays.copyOf(vectors.get(0), 5), pairs);
    }
}
