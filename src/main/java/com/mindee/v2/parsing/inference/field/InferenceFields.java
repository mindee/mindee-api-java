package com.mindee.v2.parsing.inference.field;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mindee.parsing.SummaryHelper;
import java.util.LinkedHashMap;
import java.util.StringJoiner;
import lombok.EqualsAndHashCode;

/**
 * Inference fields map.
 */
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class InferenceFields extends LinkedHashMap<String, DynamicField> {

  /**
   * Retrieves the field as a {@link SimpleField}.
   *
   * @param fieldName the name of the field
   * @return the corresponding {@link SimpleField}, or {@code null} if no field exists for
   * {@code fieldName}
   * @throws IllegalStateException if the field is not a SimpleField
   */
  public SimpleField getSimpleField(String fieldName) throws IllegalStateException {
    DynamicField field = this.get(fieldName);
    return field != null ? field.getSimpleField() : null;
  }

  /**
   * Retrieves the field as a {@link ListField}.
   *
   * @param fieldName the name of the field
   * @return the corresponding {@link ListField}, or {@code null} if no field exists for
   * {@code fieldName}
   * @throws IllegalStateException if the field is not a ListField
   */
  public ListField getListField(String fieldName) throws IllegalStateException {
    DynamicField field = this.get(fieldName);
    return field != null ? field.getListField() : null;
  }

  /**
   * Retrieves the field as an {@link ObjectField}.
   *
   * @param fieldName the name of the field
   * @return the corresponding {@link ObjectField}, or {@code null} if no field exists for
   * {@code fieldName}
   * @throws IllegalStateException if the field is not a ObjectField
   */
  public ObjectField getObjectField(String fieldName) throws IllegalStateException {
    DynamicField field = this.get(fieldName);
    return field != null ? field.getObjectField() : null;
  }

  public String toString(int indent) {
    String padding = String.join("", java.util.Collections.nCopies(indent, "  "));
    if (this.isEmpty()) {
      return "";
    }
    var joiner = new StringJoiner("\n");

    this.forEach((fieldKey, fieldInstance) -> {
      StringBuilder strBuilder = new StringBuilder();
      strBuilder.append(padding).append(":").append(fieldKey).append(": ");

      if (fieldInstance.getType() == FieldType.LIST_FIELD) {
        ListField listField = fieldInstance.getListField();
        if (listField.getItems() != null && !listField.getItems().isEmpty()) {
          strBuilder.append(listField);
        }
      } else if (fieldInstance.getType() == FieldType.OBJECT_FIELD) {
        strBuilder.append(fieldInstance.getObjectField());
      } else if (fieldInstance.getType() == FieldType.SIMPLE_FIELD) {
        strBuilder.append(fieldInstance.getSimpleField());
      }
      joiner.add(strBuilder);
    });
    return SummaryHelper.cleanSummary(joiner.toString());
  }

  @Override
  public String toString() {
    return this.toString(0);
  }
}
