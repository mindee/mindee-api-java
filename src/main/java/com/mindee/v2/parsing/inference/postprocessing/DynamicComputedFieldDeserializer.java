package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Custom deserializer for {@link DynamicComputedField}.
 */
public final class DynamicComputedFieldDeserializer extends JsonDeserializer<DynamicComputedField> {

  @Override
  public DynamicComputedField deserialize(
      JsonParser jp,
      DeserializationContext ctxt
  ) throws IOException {
    ObjectCodec codec = jp.getCodec();
    JsonNode root = codec.readTree(jp);

    return fromNode(root, codec);
  }

  @Override
  public DynamicComputedField getNullValue(DeserializationContext ctxt) {
    return simpleOf(new SimpleComputedField(null));
  }

  private static DynamicComputedField fromNode(
      JsonNode node,
      ObjectCodec codec
  ) throws IOException {
    if (node == null || node.isNull()) {
      return simpleOf(new SimpleComputedField(null));
    }

    // Raw primitive value (e.g. "JANE", 30, true)
    if (!node.isContainerNode()) {
      SimpleComputedField simpleField = codec.treeToValue(node, SimpleComputedField.class);
      return simpleOf(simpleField);
    }

    // Raw JSON array (e.g. ["J", "Janey"])
    if (node.isArray()) {
      List<DynamicComputedField> items = new ArrayList<>();
      for (JsonNode item : node) {
        items.add(fromNode(item, codec));
      }
      ListComputedField listField = new ListComputedField(items, null);
      return new DynamicComputedField(ComputedFieldType.LIST_FIELD, null, listField, null);
    }

    // -------- LIST COMPUTED FIELD (wrapped with "items") --------
    JsonNode itemsNode = node.get("items");
    if (itemsNode != null && (itemsNode.isNull() || itemsNode.isArray())) {
      ListComputedField listField = codec.treeToValue(node, ListComputedField.class);
      return new DynamicComputedField(ComputedFieldType.LIST_FIELD, null, listField, null);
    }

    // -------- OBJECT COMPUTED FIELD (wrapped with "fields") --------
    if (node.has("fields")) {
      ObjectComputedField objectField = codec.treeToValue(node, ObjectComputedField.class);
      return new DynamicComputedField(ComputedFieldType.OBJECT_FIELD, null, null, objectField);
    }

    // -------- SIMPLE COMPUTED FIELD (wrapped with "value") --------
    if (node.has("value")) {
      SimpleComputedField simpleField = codec.treeToValue(node, SimpleComputedField.class);
      return simpleOf(simpleField);
    }

    // -------- RAW OBJECT COMPUTED FIELD (arbitrary JSON object) --------
    PostprocessingError error = codec.treeToValue(node.get("error"), PostprocessingError.class);
    ComputedFields rawFields = new ComputedFields();
    Iterator<String> fieldNames = node.fieldNames();
    while (fieldNames.hasNext()) {
      String key = fieldNames.next();
      if (key.equals("error") && error != null) {
        continue;
      }
      rawFields.put(key, fromNode(node.get(key), codec));
    }

    ObjectComputedField objectField = new ObjectComputedField(rawFields, error);
    return new DynamicComputedField(ComputedFieldType.OBJECT_FIELD, null, null, objectField);
  }

  private static DynamicComputedField simpleOf(SimpleComputedField simpleField) {
    return new DynamicComputedField(ComputedFieldType.SIMPLE_FIELD, simpleField, null, null);
  }
}
