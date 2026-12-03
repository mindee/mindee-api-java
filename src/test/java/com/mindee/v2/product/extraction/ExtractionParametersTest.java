package com.mindee.v2.product.extraction;

import static com.mindee.TestingUtilities.getV2ProductPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindee.v2.product.extraction.params.DataSchema;
import com.mindee.v2.product.extraction.params.ExtractionParameters;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("MindeeV2 - Extraction Parameters")
public class ExtractionParametersTest {
  private static final String MODEL_ID = "test-model-id";
  private static final Path REPLACE_PATH = getV2ProductPath(
    "extraction/data_schema_replace_param.json"
  );
  private static final Map<String, Object> EXPECTED_DATA_SCHEMA_DICT;
  private static final String EXPECTED_DATA_SCHEMA_STRING;
  private static final DataSchema EXPECTED_DATA_SCHEMA_INSTANCE;

  static {
    try {
      var fileContent = Files.readString(REPLACE_PATH).trim();
      var objectMapper = new ObjectMapper();
      EXPECTED_DATA_SCHEMA_DICT = objectMapper
        .readValue(fileContent, new TypeReference<Map<String, Object>>() {
        });
      EXPECTED_DATA_SCHEMA_STRING = objectMapper.writeValueAsString(EXPECTED_DATA_SCHEMA_DICT);
      EXPECTED_DATA_SCHEMA_INSTANCE = new DataSchema(EXPECTED_DATA_SCHEMA_DICT);
    } catch (IOException e) {
      throw new RuntimeException("Failed to initialize test data schema fixtures", e);
    }
  }

  @Test
  @DisplayName("should init with only required parameters")
  void parameters_mustInitWithRequired() {
    var productParams = ExtractionParameters.builder(MODEL_ID).build();

    var requestParams = productParams.getRequestParameters();
    assertEquals(MODEL_ID, requestParams.get("model_id"));
    assertFalse(requestParams.containsKey("alias"));
    assertFalse(requestParams.containsKey("webhook_ids"));
    assertFalse(requestParams.containsKey("rag"));
    assertFalse(requestParams.containsKey("raw_text"));
    assertFalse(requestParams.containsKey("polygon"));
    assertFalse(requestParams.containsKey("confidence"));
    assertFalse(requestParams.containsKey("text_context"));
    assertFalse(requestParams.containsKey("data_schema"));
  }

  @Test
  @DisplayName("should init with all parameters")
  void parameters_mustInitWithAll() {
    var productParams = ExtractionParameters
      .builder(MODEL_ID)
      .alias("test-alias")
      .webhookIds(new String[] { "webhook-1", "webhook-2" })
      .rag(true)
      .rawText(false)
      .polygon(true)
      .confidence(false)
      .textContext("test context")
      .dataSchema(EXPECTED_DATA_SCHEMA_STRING)
      .build();

    var requestParams = productParams.getRequestParameters();
    assertEquals(MODEL_ID, requestParams.get("model_id"));
    assertEquals("test-alias", requestParams.get("alias"));
    assertEquals("webhook-1,webhook-2", requestParams.get("webhook_ids"));
    assertEquals("true", requestParams.get("rag"));
    assertEquals("false", requestParams.get("raw_text"));
    assertEquals("true", requestParams.get("polygon"));
    assertEquals("false", requestParams.get("confidence"));
    assertEquals("test context", requestParams.get("text_context"));
    assertEquals(EXPECTED_DATA_SCHEMA_STRING, requestParams.get("data_schema"));
  }

  @Nested
  @DisplayName("Data Schema")
  class DataSchemaTests {
    @Test
    @DisplayName("should leave unset when not provided")
    void dataSchema_shouldLeaveUnsetWhenNotProvided() {
      var inferenceParameters = ExtractionParameters.builder(MODEL_ID).build();
      assertNull(inferenceParameters.getDataSchema());

      var requestParams = inferenceParameters.getRequestParameters();
      assertFalse(requestParams.containsKey("data_schema"));
    }

    @Test
    @DisplayName("should initialize from a string")
    void dataSchemaString_shouldInitialize() {
      var inferenceParameters = ExtractionParameters
        .builder(MODEL_ID)
        .dataSchema(EXPECTED_DATA_SCHEMA_STRING)
        .build();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, inferenceParameters.getDataSchema().toString());

      var requestParams = inferenceParameters.getRequestParameters();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, requestParams.get("data_schema"));
    }

    @Test
    @DisplayName("should initialize from a dictionary")
    void dataSchemaDict_shouldInitialize() {
      var inferenceParameters = ExtractionParameters
        .builder(MODEL_ID)
        .dataSchema(EXPECTED_DATA_SCHEMA_DICT)
        .build();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, inferenceParameters.getDataSchema().toString());

      var requestParams = inferenceParameters.getRequestParameters();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, requestParams.get("data_schema"));
    }

    @Test
    @DisplayName("should initialize from an object instance")
    void dataSchemaInstance_shouldInitialize() {
      var inferenceParameters = ExtractionParameters
        .builder(MODEL_ID)
        .dataSchema(EXPECTED_DATA_SCHEMA_INSTANCE)
        .build();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, inferenceParameters.getDataSchema().toString());

      var requestParams = inferenceParameters.getRequestParameters();
      assertEquals(EXPECTED_DATA_SCHEMA_STRING, requestParams.get("data_schema"));
    }
  }
}
