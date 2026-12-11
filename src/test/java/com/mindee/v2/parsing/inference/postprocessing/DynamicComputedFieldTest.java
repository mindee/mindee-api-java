package com.mindee.v2.parsing.inference.postprocessing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MindeeV2 - DynamicComputedField")
class DynamicComputedFieldTest {

  private DynamicComputedField deserialize(String json) throws JsonProcessingException {
    return new ObjectMapper().readValue(json, DynamicComputedField.class);
  }

  @Test
  @DisplayName("object computed field with null fields and an error must be recognized as object")
  void objectComputedField_withNullFieldsAndError_mustBeRecognizedAsObject() throws JsonProcessingException {
    String json = "{\"fields\": null, \"error\": {\"code\": \"computation_failed\", "
      + "\"message\": \"Failed to compute object fields.\"}}";

    DynamicComputedField field = deserialize(json);

    assertNotNull(field);
    assertEquals(ComputedFieldType.OBJECT_FIELD, field.getType());
    assertNotNull(field.getObjectField());
    assertNull(field.getSimpleField());
    assertNull(field.getListField());
    assertNotNull(field.getObjectField().getFields());
    assertTrue(field.getObjectField().getFields().isEmpty());
    assertNotNull(field.getError());
    assertTrue(field.hasError());
    assertEquals("computation_failed", field.getError().getCode());
    assertEquals("Failed to compute object fields.", field.getError().getMessage());
    assertSame(field.getError(), field.getObjectField().getError());
  }

  @Test
  @DisplayName(
    "object computed field with populated fields and no error must be recognized as object"
  )
  void objectComputedField_withPopulatedFields_mustBeRecognizedAsObject() throws JsonProcessingException {
    String json = "{\"fields\": {\"first_name\": \"John\", \"age\": 30}, \"error\": null}";

    DynamicComputedField field = deserialize(json);

    assertNotNull(field);
    assertEquals(ComputedFieldType.OBJECT_FIELD, field.getType());
    assertNotNull(field.getObjectField());
    assertNull(field.getSimpleField());
    assertNull(field.getListField());
    assertEquals(
      "John",
      field.getObjectField().getFields().getSimpleField("first_name").getValue()
    );
    assertEquals(
      30.0,
      ((Number) field.getObjectField().getFields().getSimpleField("age").getValue()).doubleValue()
    );
    assertEquals("John", field.getObjectField().getSimpleField("first_name").getValue());
    assertEquals(
      30.0,
      ((Number) field.getObjectField().getSimpleField("age").getValue()).doubleValue()
    );
    assertNull(field.getError());
    assertFalse(field.hasError());
  }

  @Test
  @DisplayName(
    "object computed field with mixed sub-fields must initialize appropriate field classes"
  )
  void objectComputedField_withMixedSubFields_mustInitializeAppropriateFieldClasses() throws JsonProcessingException {
    String json = "{\"fields\": {\"name\": \"Jane\", \"aliases\": [\"J\", \"Janey\"], "
      + "\"details\": {\"city\": \"Paris\"}}, \"error\": null}";

    DynamicComputedField field = deserialize(json);

    assertNotNull(field);
    assertEquals(ComputedFieldType.OBJECT_FIELD, field.getType());
    assertNotNull(field.getObjectField());

    // Simple sub-field
    DynamicComputedField nameField = field.getObjectField().getFields().get("name");
    assertEquals(ComputedFieldType.SIMPLE_FIELD, nameField.getType());
    assertNotNull(nameField.getSimpleField());
    assertEquals("Jane", nameField.getSimpleField().getValue());
    assertEquals("Jane", field.getObjectField().getSimpleField("name").getValue());

    // List sub-field
    DynamicComputedField aliasesField = field.getObjectField().getFields().get("aliases");
    assertEquals(ComputedFieldType.LIST_FIELD, aliasesField.getType());
    assertNotNull(aliasesField.getListField());
    assertEquals(2, aliasesField.getListField().getItems().size());
    assertEquals("J", aliasesField.getListField().getItems().get(0).getSimpleField().getValue());
    assertEquals(
      "Janey",
      aliasesField.getListField().getItems().get(1).getSimpleField().getValue()
    );
    assertEquals(2, field.getObjectField().getListField("aliases").getItems().size());

    // Object sub-field
    DynamicComputedField detailsField = field.getObjectField().getFields().get("details");
    assertEquals(ComputedFieldType.OBJECT_FIELD, detailsField.getType());
    assertNotNull(detailsField.getObjectField());
    assertEquals(
      "Paris",
      detailsField.getObjectField().getFields().getSimpleField("city").getValue()
    );
    assertEquals(
      "Paris",
      field
        .getObjectField()
        .getObjectFields()
        .get("details")
        .getFields()
        .getSimpleField("city")
        .getValue()
    );
  }
}
