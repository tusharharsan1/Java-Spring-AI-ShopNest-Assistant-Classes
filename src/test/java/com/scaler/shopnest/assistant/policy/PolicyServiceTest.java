// Class 4 (given): needs no key and no internet. The embedding model is a fake one.
package com.scaler.shopnest.assistant.policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Path;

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

    @BeforeEach
    void everyTextGetsTheSameNumbers() {
        when(model.embed(any(Document.class))).thenReturn(new float[] {1, 0});
        when(model.embed(anyString())).thenReturn(new float[] {1, 0});
    }

    PolicyService service() {
        return new PolicyService(model, builder, folder.resolve("index.json").toString());
    }

    @Test
    void fourFilesBecomeElevenPieces() throws Exception {
        assertEquals(11, service().index());
    }

    @Test
    void searchGivesThreePiecesWithTheirFile() throws Exception {
        PolicyService service = service();
        service.index();
        var found = service.search("anything");
        assertEquals(3, found.size());
        assertTrue(found.get(0).getMetadata().containsKey("file"));
    }

    @Test
    void aRestartReadsTheSavedIndex() throws Exception {
        service().index();
        assertEquals(3, service().search("anything").size()); // a new service, and index() was not called
    }
}
