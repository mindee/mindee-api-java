package com.mindee.v2.parsing.inference.postprocessing;

import static com.mindee.parsing.SummaryHelper.formatForDisplay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Holds a single primitive computed value.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = SimpleComputedFieldDeserializer.class)
public final class SimpleComputedField extends BaseComputedField {

  /**
   * Field value, one of: string, bool, double, null.
   */
  @JsonProperty("value")
  private Object value;

  public SimpleComputedField() {
    this(null, null);
  }

  public SimpleComputedField(Object value) {
    this(value, null);
  }

  public SimpleComputedField(Object value, PostprocessingError error) {
    super(error);
    this.value = value;
  }

  @Override
  public String toString() {
    if (value == null) {
      return "";
    }
    if (value.getClass().equals(Boolean.class)) {
      return formatForDisplay((Boolean) value, 5);
    }
    if (value instanceof Number) {
      return Double.toString(((Number) value).doubleValue());
    }
    return value.toString();
  }
}
