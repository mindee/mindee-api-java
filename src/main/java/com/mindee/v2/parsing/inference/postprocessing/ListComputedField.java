package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Holds a list of computed items.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public final class ListComputedField extends BaseComputedField {

  /**
   * List of computed items.
   */
  @JsonProperty("items")
  private List<DynamicComputedField> items;

  public ListComputedField(List<DynamicComputedField> items, PostprocessingError error) {
    super(error);
    this.items = items;
  }
}
