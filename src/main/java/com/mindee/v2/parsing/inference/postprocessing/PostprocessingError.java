package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Represents an error produced during postprocessing execution.
 */
@Getter
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public final class PostprocessingError {
  /**
   * Postprocessing error code.
   */
  @JsonProperty("code")
  private String code;

  /**
   * Postprocessing error message.
   */
  @JsonProperty("message")
  private String message;

  @Override
  public String toString() {
    if (code == null || code.isEmpty()) {
      return message != null ? message : "";
    }
    return "[" + code + "] " + message;
  }
}
