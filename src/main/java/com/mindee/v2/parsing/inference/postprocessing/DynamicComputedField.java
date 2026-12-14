package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Dynamic wrapper for computed fields.
 */
@Getter
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = DynamicComputedFieldDeserializer.class)
@AllArgsConstructor
@NoArgsConstructor
public class DynamicComputedField {

  /**
   * Type of the wrapped field.
   */
  private ComputedFieldType type;

  /**
   * Value as simple field.
   */
  private SimpleComputedField simpleField;

  /**
   * Value as list field.
   */
  private ListComputedField listField;

  /**
   * Value as object field.
   */
  private ObjectComputedField objectField;

  /**
   * Error produced during postprocessing, if any.
   */
  public PostprocessingError getError() {
    if (simpleField != null) {
      return simpleField.getError();
    }
    if (listField != null) {
      return listField.getError();
    }
    if (objectField != null) {
      return objectField.getError();
    }
    return null;
  }

  /**
   * Whether this computed field has an error.
   */
  public boolean hasError() {
    return getError() != null;
  }

  /**
   * String representation of the computed field.
   */
  @Override
  public String toString() {
    if (type == ComputedFieldType.SIMPLE_FIELD) {
      return simpleField != null ? simpleField.toString() : "";
    }
    if (type == ComputedFieldType.LIST_FIELD) {
      return listField != null ? listField.toString() : "";
    }
    if (type == ComputedFieldType.OBJECT_FIELD) {
      return objectField != null ? objectField.toString() : "";
    }
    return "";
  }
}
