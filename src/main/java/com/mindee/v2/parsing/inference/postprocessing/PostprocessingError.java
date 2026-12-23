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
   * A machine-readable code specific to the occurrence of the problem.
   */
  @JsonProperty("code")
  private String code;

  /**
   * A human-readable explanation specific to the occurrence of the problem.
   */
  @JsonProperty("detail")
  private String detail;

  /**
   * A short, human-readable summary of the problem.
   */
  @JsonProperty("title")
  private String title;

  @Override
  public String toString() {
    if (code == null || code.isEmpty()) {
      return detail != null ? detail : "";
    }
    return "[" + code + "] " + title + ": " + detail;
  }
}
