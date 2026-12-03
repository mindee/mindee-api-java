package com.mindee.v2.product.extraction.params;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindee.exceptions.MindeeInputException;
import java.io.IOException;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Modify the Data Schema.
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataSchema {

  /**
   * If set, completely replaces the data schema of the model.
   */
  @JsonProperty("replace")
  private DataSchemaReplace replace;

  /**
   * Construct a new instance from a DataSchemaReplace object.
   *
   * @param replace The replacement schema structure.
   */
  public DataSchema(DataSchemaReplace replace) {
    this.replace = replace;
  }

  /**
   * Construct a new instance from a Map/Dictionary.
   *
   * @param dataSchema Dictionary containing the data schema configuration.
   */
  public DataSchema(Map<String, Object> dataSchema) {
    setup(dataSchema);
  }

  /**
   * Construct a new instance from a JSON string.
   *
   * @param jsonString JSON string containing the data schema configuration.
   */
  public DataSchema(String jsonString) {
    if (jsonString == null || jsonString.trim().isEmpty()) {
      return;
    }
    try {
      var objectMapper = new ObjectMapper();
      Map<String, Object> dataSchema = objectMapper
        .readValue(jsonString, new TypeReference<Map<String, Object>>() {
        });
      setup(dataSchema);
    } catch (IOException e) {
      throw new MindeeInputException("Invalid Data Schema format.", e);
    }
  }

  /**
   * Initializes the 'replace' property.
   *
   * @param dataSchema The map containing data schema configuration.
   */
  private void setup(Map<String, Object> dataSchema) {
    if (dataSchema == null) {
      return;
    }

    if (!dataSchema.containsKey("replace")) {
      throw new MindeeInputException("Invalid Data Schema format.");
    }

    try {
      var objectMapper = new ObjectMapper();
      this.replace = objectMapper.convertValue(dataSchema.get("replace"), DataSchemaReplace.class);
    } catch (IllegalArgumentException e) {
      throw new MindeeInputException("Invalid Data Schema format.", e);
    }
  }

  @Override
  public String toString() {
    try {
      return new ObjectMapper().writeValueAsString(this);
    } catch (JsonProcessingException e) {
      return super.toString();
    }
  }
}
