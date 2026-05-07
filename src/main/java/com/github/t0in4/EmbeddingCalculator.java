package com.github.t0in4;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class EmbeddingCalculator {
    @Inject
    EmbeddingModel embeddingModel;

    public float[] calculateVector(MovieDto movieDto) {
        return calculateVector(movieDto.plot());
    }

    public float[] calculateVector(String text) {
        Response<Embedding> embeddingResponse = embeddingModel.embed(text);
        return embeddingResponse.content().vector();
    }
}
