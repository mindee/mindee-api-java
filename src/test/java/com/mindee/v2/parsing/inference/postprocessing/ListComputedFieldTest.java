package com.mindee.v2.parsing.inference.postprocessing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MindeeV2 - ListComputedField nested rendering")
class ListComputedFieldTest {

  private static DynamicComputedField simple(Object value) {
    return new DynamicComputedField(
      ComputedFieldType.SIMPLE_FIELD,
      new SimpleComputedField(value),
      null,
      null
    );
  }

  @Test
  @DisplayName("object item properties must align with the bullet's content, not the bullet itself")
  void toString_listOfObjectWithTwoProperties_mustAlignUnderBulletContent() {
    ComputedFields objectFields = new ComputedFields();
    objectFields.put("subfield_1", simple("value1"));
    objectFields.put("subfield_2", simple("value2"));
    ObjectComputedField objectItem = new ObjectComputedField(objectFields, null);

    ListComputedField listField = new ListComputedField(
      List.of(new DynamicComputedField(ComputedFieldType.OBJECT_FIELD, null, null, objectItem)),
      null
    );

    ComputedFields topLevel = new ComputedFields();
    topLevel
      .put(
        "my_list",
        new DynamicComputedField(ComputedFieldType.LIST_FIELD, null, listField, null)
      );

    String result = topLevel.toString();

    assertEquals(":my_list:\n  * :subfield_1: value1\n    :subfield_2: value2", result);
  }

  @Test
  @DisplayName("nested list items must render deeper than their parent bullets, not as siblings")
  void toString_listOfList_mustIndentNestedBulletsDeeperThanParent() {
    ListComputedField nestedList = new ListComputedField(List.of(simple("a"), simple("b")), null);

    ListComputedField outerList = new ListComputedField(
      List.of(new DynamicComputedField(ComputedFieldType.LIST_FIELD, null, nestedList, null)),
      null
    );

    ComputedFields topLevel = new ComputedFields();
    topLevel
      .put(
        "my_list",
        new DynamicComputedField(ComputedFieldType.LIST_FIELD, null, outerList, null)
      );

    String result = topLevel.toString();

    assertEquals(":my_list:\n  *\n    * a\n    * b", result);
  }
}
