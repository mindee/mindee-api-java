package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mindee.parsing.SummaryHelper;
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

  /**
   * Pretty-prints the dictionary with an optional indentation level.
   *
   * @param indent indent level (each level equals two spaces)
   * @return string representation matching SDK conventions
   */
  public String toString(int indent) {
    if (isEmpty()) {
      return "";
    }

    String padding = " ".repeat(Math.max(0, indent * 2));
    StringBuilder builder = new StringBuilder();

    for (var fieldPair : entrySet()) {
      DynamicComputedField fieldValue = fieldPair.getValue();
      StringBuilder line = new StringBuilder();

      line.append(padding).append(':').append(fieldPair.getKey()).append(':');

      if (fieldValue != null) {
        if (
          fieldValue.getType() == ComputedFieldType.LIST_FIELD
            && fieldValue.getListField() != null
            && fieldValue.getListField().getItems() != null
            && !fieldValue.getListField().getItems().isEmpty()
        ) {
          line.append(fieldValue.getListField().toString(indent));
        } else if (
          fieldValue.getType() == ComputedFieldType.OBJECT_FIELD
            && fieldValue.getObjectField() != null
        ) {
          line.append('\n').append(fieldValue.getObjectField().toString(indent));
        } else if (fieldValue.getSimpleField() != null) {
          String simpleText = fieldValue.getSimpleField().toString();
          if (simpleText != null && !simpleText.isEmpty()) {
            line.append(' ').append(simpleText);
          }
        }
      }

      builder.append(line).append('\n');
    }

    String summary = builder.toString();
    int end = summary.length();
    while (end > 0 && (summary.charAt(end - 1) == '\n' || summary.charAt(end - 1) == '\r')) {
      end--;
    }

    return SummaryHelper.cleanSummary(summary.substring(0, end));
  }

  /**
   * Default string representation.
   */
  @Override
  public String toString() {
    return toString(0);
  }
}
