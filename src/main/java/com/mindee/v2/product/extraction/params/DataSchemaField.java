package com.mindee.v2.product.extraction.params;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Schema Field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder(
  { "name", "title", "is_array", "type", "description", "guidelines", "unique_values",
    "nested_fields", "classification_values" }
)
public class DataSchemaField {

  /**
   * Name of the field in the data schema.
   */
  @JsonProperty("name")
  private String name;

  /**
   * Display name for the field. Also impacts inference results.
   */
  @JsonProperty("title")
  private String title;

  /**
   * Whether this field can contain multiple values.
   */
  @JsonProperty("is_array")
  private boolean isArray;

  /**
   * Data type of the field.
   */
  @JsonProperty("type")
  private String type;

  /**
   * Detailed description of what this field represents.
   */
  @JsonProperty("description")
  private String description;

  /**
   * Optional extraction guidelines.
   */
  @JsonProperty("guidelines")
  private String guidelines;

  /**
   * Whether to remove duplicate values in the array.
   * Only applicable if `is_array` is True.
   */
  @JsonProperty("unique_values")
  private Boolean uniqueValues;

  /**
   * Subfields when type is `nested_object`. Leave empty for other types.
   */
  @JsonProperty("nested_fields")
  private Map<String, Object> nestedFields;

  /**
   * Allowed values when type is `classification`. Leave empty for other types.
   */
  @JsonProperty("classification_values")
  private List<String> classificationValues;

  /**
   * Getter for isArray.
   */
  public boolean getIsArray() {
    return isArray;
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
