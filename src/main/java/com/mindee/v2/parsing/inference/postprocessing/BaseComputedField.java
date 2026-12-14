package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Base class for all computed fields.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseComputedField {
  /**
   * Error produced during postprocessing, if any.
   */
  @JsonProperty("error")
  private PostprocessingError error;

  /**
   * Whether this computed field has an error.
   */
  public boolean hasError() {
    return error != null;
  }
}
