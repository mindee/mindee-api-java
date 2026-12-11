package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.LinkedHashMap;
import lombok.EqualsAndHashCode;

/**
 * Outputs produced by active postprocessings, keyed by name.
 */
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ComputedFields extends LinkedHashMap<String, DynamicComputedField> {

  /**
   * Retrieves the field as a {@link SimpleComputedField}.
   *
   * @param fieldName the name of the field
   */
  public SimpleComputedField getSimpleField(String fieldName) {
    return this.get(fieldName).getSimpleField();
  }

  /**
   * Retrieves the field as a {@link ListComputedField}.
   *
   * @param fieldName the name of the field
   */
  public ListComputedField getListField(String fieldName) {
    return this.get(fieldName).getListField();
  }

  /**
   * Retrieves the field as an {@link ObjectComputedField}.
   *
   * @param fieldName the name of the field
   */
  public ObjectComputedField getObjectField(String fieldName) {
    return this.get(fieldName).getObjectField();
  }
}
