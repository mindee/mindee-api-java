package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.LinkedHashMap;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Holds a dictionary of sub-fields.
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class ObjectComputedField extends BaseComputedField {

  /**
   * Sub-fields keyed by their name.
   */
  @JsonProperty("fields")
  @JsonSetter(nulls = Nulls.AS_EMPTY)
  private ComputedFields fields;

  public ObjectComputedField(ComputedFields fields, PostprocessingError error) {
    super(error);
    this.fields = fields;
  }

  /**
   * Retrieves a single sub-field from the {@code fields} map as a {@link SimpleComputedField}.
   *
   * @param fieldKey the name/key of the field to retrieve
   * @return the corresponding {@link SimpleComputedField}, or {@code null} if {@code fields} is
   * {@code null} or if no field exists for {@code fieldKey}
   */
  public SimpleComputedField getSimpleField(String fieldKey) {
    if (fields == null) {
      return null;
    }
    return fields.getSimpleField(fieldKey);
  }

  /**
   * Retrieves a list sub-field from the {@code fields} map as a {@link ListComputedField}.
   *
   * @param fieldKey the name/key of the field to retrieve
   * @return the corresponding {@link ListComputedField}, or {@code null} if {@code fields} is
   * {@code null} or if no field exists for {@code fieldKey}
   */
  public ListComputedField getListField(String fieldKey) {
    if (fields == null) {
      return null;
    }
    return fields.getListField(fieldKey);
  }

  /**
   * Retrieves an object sub-field from the {@code fields} map as an {@link ObjectComputedField}.
   *
   * @param fieldKey the name/key of the field to retrieve
   * @return the corresponding {@link ObjectComputedField}, or {@code null} if {@code fields} is
   * {@code null} or if no field exists for {@code fieldKey}
   */
  public ObjectComputedField getObjectField(String fieldKey) {
    if (fields == null) {
      return null;
    }
    return fields.getObjectField(fieldKey);
  }

  /**
   * Object sub-fields of the computed field.
   */
  public LinkedHashMap<String, ObjectComputedField> getObjectFields() {
    LinkedHashMap<String, ObjectComputedField> objectFields = new LinkedHashMap<>();
    if (fields != null) {
      for (String fieldName : fields.keySet()) {
        DynamicComputedField field = fields.get(fieldName);
        if (field != null && field.getType() == ComputedFieldType.OBJECT_FIELD) {
          objectFields.put(fieldName, field.getObjectField());
        }
      }
    }
    return objectFields;
  }

  /**
   * Formatted string representation of the object computed field.
   */
  @Override
  public String toString() {
    return toString(0);
  }

  /**
   * Formatted string representation of the object computed field, indented relative to its
   * parent context.
   *
   * @param indent indent level of the parent context (each level equals two spaces)
   */
  public String toString(int indent) {
    return fields != null ? fields.toString(indent + 1) : "";
  }

  /**
   * Formatted string representation suitable for embedding directly after a list bullet, where
   * the bullet marker itself already accounts for one level of visual indentation. Identical to
   * {@link #toString(int)}, except the leading padding of the first line is stripped so it
   * doesn't duplicate the indentation already provided by the bullet.
   *
   * @param indent indent level of the parent context (each level equals two spaces)
   */
  public String toStringFromList(int indent) {
    return fields != null ? fields.toString(indent + 1).stripLeading() : "";
  }
}
