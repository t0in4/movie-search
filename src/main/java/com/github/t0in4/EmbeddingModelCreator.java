package com.github.t0in4;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Singleton;
import jakarta.ws.rs.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@ApplicationScoped
public class EmbeddingModelCreator {

    @ConfigProperty(name = "embedding.model.path", defaultValue = "protected")
    String modelDir;

    @Produces
    @Singleton
        // Or @ApplicationScoped - caches ONNX session
    EmbeddingModel embeddingModel() {  // Method name doesn't matter
        Path modelPath = Paths.get(modelDir, "model.onnx").toAbsolutePath().normalize();
        Path tokenizerPath = Paths.get(modelDir, "tokenizer.json").toAbsolutePath().normalize();

        if (!Files.exists(modelPath) || !Files.exists(tokenizerPath)) {
            throw new IllegalStateException("ONNX files missing at " + modelPath);
        }

        return new OnnxEmbeddingModel(
                modelPath.toString(),
                tokenizerPath.toString(),
                PoolingMode.MEAN  // Your model-specific pooling
        );
    }
}