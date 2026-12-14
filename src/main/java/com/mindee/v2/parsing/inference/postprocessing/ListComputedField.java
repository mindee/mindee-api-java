package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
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
  @JsonSetter(nulls = Nulls.AS_EMPTY)
  private List<DynamicComputedField> items;

  public ListComputedField(List<DynamicComputedField> items, PostprocessingError error) {
    super(error);
    this.items = items;
  }

  /**
   * String representation of the list computed field.
   */
  @Override
  public String toString() {
    return toString(0);
  }

  /**
   * String representation of the list computed field, indented relative to its parent context.
   *
   * @param indent indent level of the parent context (each level equals two spaces)
   */
  public String toString(int indent) {
    if (items == null || items.isEmpty()) {
      return "\n";
    }

    String separator = "\n" + " ".repeat(Math.max(0, (indent + 1) * 2)) + "* ";
    StringBuilder builder = new StringBuilder();

    for (DynamicComputedField item : items) {
      builder.append(separator);
      if (
        item != null
          && item.getType() == ComputedFieldType.OBJECT_FIELD
          && item.getObjectField() != null
      ) {
        builder.append(item.getObjectField().toStringFromList(indent + 1));
      } else if (
        item != null
          && item.getType() == ComputedFieldType.LIST_FIELD
          && item.getListField() != null
      ) {
        builder.append(item.getListField().toString(indent + 1));
      } else {
        builder.append(item);
      }
    }

    return builder.toString();
  }
}
