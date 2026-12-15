package com.novastack.promptpulse.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novastack.promptpulse.dto.ModelRequest;
import com.novastack.promptpulse.dto.ModelResponse;
import com.novastack.promptpulse.exception.ResourceNotFoundException;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.repository.LlmModelRepository;

@ExtendWith(MockitoExtension.class)
class ModelServiceTest {

    @Mock
    private LlmModelRepository modelRepository;

    @InjectMocks
    private ModelService modelService;

    @Test
    void getAllModels_shouldReturnModelResponses() {
        // Arrange
        LlmModel model1 = new LlmModel("OpenAI", "ChatGPT", true);
        LlmModel model2 = new LlmModel("Anthropic", "Claude", true);

        when(modelRepository.findAll())
                .thenReturn(List.of(model1, model2));

        // Act
        List<ModelResponse> result = modelService.getAllModels();

        // Assert
        assertEquals(2, result.size());

        assertEquals("OpenAI", result.get(0).provider());
        assertEquals("ChatGPT", result.get(0).modelName());
        assertEquals(true, result.get(0).active());

        assertEquals("Anthropic", result.get(1).provider());
        assertEquals("Claude", result.get(1).modelName());
        assertEquals(true, result.get(1).active());

        verify(modelRepository).findAll();
    }

    @Test
    void getAllModels_shouldReturnEmptyList_whenNoModelsExist() {
        // Arrange
        when(modelRepository.findAll()).thenReturn(List.of());

        // Act
        List<ModelResponse> result = modelService.getAllModels();

        // Assert
        assertEquals(0, result.size());

        verify(modelRepository).findAll();
    }

    @Test
    void createModel_shouldSaveActiveModel() {
        // Arrange
        ModelRequest request = new ModelRequest(
                "  Google  ",
                "  Gemini  "
        );

        when(modelRepository.save(any(LlmModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ModelResponse result = modelService.createModel(request);

        // Assert
        assertEquals("Google", result.provider());
        assertEquals("Gemini", result.modelName());
        assertTrue(result.active());

        ArgumentCaptor<LlmModel> modelCaptor =
                ArgumentCaptor.forClass(LlmModel.class);

        verify(modelRepository).save(modelCaptor.capture());

        LlmModel savedModel = modelCaptor.getValue();

        assertEquals("Google", savedModel.getProvider());
        assertEquals("Gemini", savedModel.getModelName());
        assertTrue(savedModel.isActive());
    }

    @Test
    void updateModelStatus_shouldDeactivateModel() {
        LlmModel model = new LlmModel("Ollama", "qwen3.5:9b", true);

        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelRepository.save(any(LlmModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ModelResponse result = modelService.updateModelStatus(1L, false);

        assertFalse(result.active());
        assertFalse(model.isActive());

        verify(modelRepository).save(model);
    }

    @Test
    void updateModelStatus_shouldReactivateModel() {
        LlmModel model = new LlmModel("Ollama", "qwen3.5:9b", false);

        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelRepository.save(any(LlmModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ModelResponse result = modelService.updateModelStatus(1L, true);

        assertTrue(result.active());
        assertTrue(model.isActive());

        verify(modelRepository).save(model);
    }

    @Test
    void updateModelStatus_shouldThrowException_whenModelDoesNotExist() {
        when(modelRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> modelService.updateModelStatus(99L, false)
        );

        verify(modelRepository, never()).save(any(LlmModel.class));
    }

}
