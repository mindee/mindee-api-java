package com.mindee.v2.parsing.inference.postprocessing;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;

/**
 * Custom deserializer for {@link SimpleComputedField}.
 */
public final class SimpleComputedFieldDeserializer extends JsonDeserializer<SimpleComputedField> {

  @Override
  public SimpleComputedField deserialize(
      JsonParser jp,
      DeserializationContext ctxt
  ) throws IOException {
    ObjectCodec codec = jp.getCodec();
    JsonNode root = codec.readTree(jp);

    // Raw primitive value (e.g. "JANE", 30, true, null), used when recursing into
    // unwrapped computed field values (list items, raw object sub-fields).
    if (!root.isObject()) {
      return new SimpleComputedField(parsePrimitiveValue(root));
    }

    JsonNode valueNode = root.get("value");
    Object value = valueNode != null ? parsePrimitiveValue(valueNode) : null;

    PostprocessingError error = codec.treeToValue(root.get("error"), PostprocessingError.class);

    return new SimpleComputedField(value, error);
  }

  private static Object parsePrimitiveValue(JsonNode node) {
    if (node == null || node.isNull()) {
      return null;
    }

    switch (node.getNodeType()) {
      case BOOLEAN:
        return node.booleanValue();
      case NUMBER:
        return node.decimalValue();
      case STRING:
        return node.textValue();
      default:
        return node.toString();
    }
  }
}
