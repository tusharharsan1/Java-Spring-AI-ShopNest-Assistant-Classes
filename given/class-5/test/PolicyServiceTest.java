// Class 5 (given): replaces the Class 4 test. Needs no key and no internet, because the embedding model is a fake one.
package com.scaler.shopnest.assistant.policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;

class PolicyServiceTest {

    @TempDir
    Path folder;
    EmbeddingModel model = mock(EmbeddingModel.class);
    ChatClient.Builder builder = mock(ChatClient.Builder.class, RETURNS_SELF);
    String closest = "STAFF25"; // pieces with this text score 1.0, and all the others score 0.8

    @BeforeEach
    void fakeNumbers() {
        when(model.embed(any(Document.class))).thenAnswer(call ->
                call.<Document>getArgument(0).getText().contains(closest) ? new float[] {1, 0} : new float[] {0.8f, 0.6f});
        when(model.embed(anyString())).thenReturn(new float[] {1, 0});
    }

    Path index() {
        return folder.resolve("index.json");
    }

    PolicyService service() {
        return new PolicyService(model, builder, index().toString());
    }

    @Test
    void theLongGuideIsCutBySize() throws Exception {
        assertEquals(22, service().index()); // 11 customer pieces, 2 staff pieces, and 9 pieces of the guide
    }

    @Test
    void aCustomerNeverGetsAStaffPieceAndStillGetsThree() throws Exception {
        PolicyService service = service();
        service.index();
        assertTrue(service.search("anything", true).get(0).getText().contains("STAFF25")); // the closest piece of all
        List<Document> found = service.search("anything", false);
        assertEquals(3, found.size());
        assertTrue(found.stream().allMatch(p -> "customer".equals(p.getMetadata().get("audience"))));
    }

    @Test
    void aPieceWithoutALabelReachesNobody() throws Exception {
        service().index();
        Files.writeString(index(), Files.readString(index()).replace("\"audience\"", "\"old\""));
        assertTrue(service().search("anything", false).isEmpty());
        assertTrue(service().search("anything", true).isEmpty());
    }

    @Test
    void aWeakMatchGivesNotFoundWithoutTheChatModel() throws Exception {
        PolicyService service = service();
        service.index();
        when(model.embed(anyString())).thenReturn(new float[] {0, 1}); // every piece now scores 0.6 or less
        // The chat model is null in this test, so any call to it would fail.
        assertEquals(new PolicyService.Answer("I could not find this in our shop policies.", List.of()), service.ask("anything", true));
    }

    @Test
    void onePieceHoldsTheWholeBatteryRule() throws Exception {
        closest = "any other repair shop";
        PolicyService service = service();
        service.index();
        assertTrue(service.search("anything", false).get(0).getText().contains("swollen battery free of charge"));
    }

    @Test
    void aRestartReadsTheSavedIndex() throws Exception {
        service().index();
        assertEquals(3, service().search("anything", false).size()); // a new service, and index() was not called
    }
}
