package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
}
