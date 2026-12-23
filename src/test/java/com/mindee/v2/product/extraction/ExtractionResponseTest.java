package com.mindee.v2.product.extraction;

import static com.mindee.TestingUtilities.assertStringEqualsFile;
import static com.mindee.TestingUtilities.getV2ProductPath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mindee.geometry.Point;
import com.mindee.geometry.Polygon;
import com.mindee.v2.parsing.LocalResponse;
import com.mindee.v2.parsing.inference.InferenceActiveOptions;
import com.mindee.v2.parsing.inference.InferenceFile;
import com.mindee.v2.parsing.inference.InferenceJob;
import com.mindee.v2.parsing.inference.InferenceModel;
import com.mindee.v2.parsing.inference.RagMetadata;
import com.mindee.v2.parsing.inference.RawText;
import com.mindee.v2.parsing.inference.RawTextPage;
import com.mindee.v2.parsing.inference.field.DynamicField;
import com.mindee.v2.parsing.inference.field.FieldConfidence;
import com.mindee.v2.parsing.inference.field.FieldLocation;
import com.mindee.v2.parsing.inference.field.FieldType;
import com.mindee.v2.parsing.inference.field.InferenceFields;
import com.mindee.v2.parsing.inference.field.ListField;
import com.mindee.v2.parsing.inference.field.ObjectField;
import com.mindee.v2.parsing.inference.field.SimpleField;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MindeeV2 - Extraction Response")
class ExtractionResponseTest {

  private ExtractionResponse loadResponse(String filePath) throws IOException {
    var localResponse = new LocalResponse(getV2ProductPath("extraction/" + filePath));
    return localResponse.deserializeResponse(ExtractionResponse.class);
  }

  private void testSimpleFieldString(SimpleField field) {
    assertNotNull(field);
    assertEquals(field.getValue(), field.getStringValue());
    assertThrows(ClassCastException.class, field::getDoubleValue);
    assertThrows(ClassCastException.class, field::getBooleanValue);
    assertInstanceOf(List.class, field.getLocations());
  }

  private void testObjectSubFieldSimpleString(String fieldName, SimpleField subField) {
    assertTrue(fieldName.startsWith("subfield_"));
    testSimpleFieldString(subField);
  }

  @Test
  @DisplayName("all properties are valid")
  void financialDocument_whenEmpty_hasValidProperties() throws IOException {
    var response = loadResponse("financial_document/blank.json");
    var fields = response.getInference().getResult().getFields();

    assertEquals(21, fields.size(), "Expected 21 fields");

    DynamicField taxes = fields.get("taxes");
    assertNotNull(taxes, "'taxes' field must exist");
    ListField taxesList = taxes.getListField();
    assertNotNull(taxesList, "'taxes' must be a ListField");
    assertTrue(taxesList.getItems().isEmpty(), "'taxes' list must be empty");

    DynamicField supplierAddress = fields.get("supplier_address");
    assertNotNull(supplierAddress, "'supplier_address' field must exist");
    ObjectField supplierObj = supplierAddress.getObjectField();
    assertNotNull(supplierObj, "'supplier_address' must be an ObjectField");

    for (Map.Entry<String, DynamicField> entry : fields.entrySet()) {
      DynamicField value = entry.getValue();
      if (value == null) {
        continue;
      }

      FieldType type = value.getType();
      switch (type) {
        case LIST_FIELD:
          assertNotNull(value.getListField(), entry.getKey() + " – ListField expected");
          assertThrows(IllegalStateException.class, value::getSimpleField);
          assertThrows(IllegalStateException.class, value::getObjectField);
          break;
        case OBJECT_FIELD:
          assertNotNull(value.getObjectField(), entry.getKey() + " – ObjectField expected");
          assertThrows(IllegalStateException.class, value::getSimpleField);
          assertThrows(IllegalStateException.class, value::getListField);
          break;
        case SIMPLE_FIELD:
        default:
          assertNotNull(value.getSimpleField(), entry.getKey() + " – SimpleField expected");
          assertThrows(IllegalStateException.class, value::getListField);
          assertThrows(IllegalStateException.class, value::getObjectField);
          break;
      }
    }
  }

  @Test
  @DisplayName("every exposed property is valid and consistent")
  void financialDocument_whenComplete_hasValidProperties() throws IOException {
    var response = loadResponse("financial_document/complete.json");
    ExtractionInference inference = response.getInference();
    assertNotNull(inference);
    assertEquals("12345678-1234-1234-1234-123456789abc", inference.getId());

    InferenceJob job = inference.getJob();
    assertEquals("12345678-1234-1234-1234-jobid1234567", job.getId());

    InferenceModel model = inference.getModel();
    assertNotNull(model, "Model must not be null");
    assertEquals("12345678-1234-1234-1234-123456789abc", model.getId());

    InferenceFile file = inference.getFile();
    assertNotNull(file);
    assertEquals("complete.jpg", file.getName());
    assertEquals(1, file.getPageCount());
    assertEquals("image/jpeg", file.getMimeType());
    assertNull(file.getAlias());

    var fields = inference.getResult().getFields();
    assertEquals(21, fields.size());

    SimpleField date = fields.get("date").getSimpleField();
    assertEquals("2019-11-02", date.getValue());

    // list of objects
    DynamicField taxes = fields.get("taxes");
    assertNotNull(taxes);
    ListField taxesList = taxes.getListField();
    assertNotNull(taxesList);
    assertEquals(1, taxesList.getItems().size());
    ObjectField taxItemObj = taxesList.getItems().get(0).getObjectField();
    assertNotNull(taxItemObj);
    assertEquals(3, taxItemObj.getFields().size());
    SimpleField baseTax = taxItemObj.getFields().get("base").getSimpleField();
    assertEquals(new BigDecimal("31.5"), baseTax.getValue());
    assertEquals(31.5, baseTax.getDoubleValue());
    assertEquals(new BigDecimal("31.5"), baseTax.getBigDecimalValue());
    assertNotNull(taxes.toString());

    // single object
    DynamicField supplierAddress = fields.get("supplier_address");
    assertNotNull(supplierAddress);
    ObjectField supplierObj = supplierAddress.getObjectField();
    assertEquals(9, supplierObj.getFields().size());
    assertNotNull(supplierObj);
    DynamicField country = supplierObj.getFields().get("country");
    assertNotNull(country);
    assertEquals("USA", country.getSimpleField().getValue());
    assertEquals("USA", country.toString());
    assertNotNull(supplierAddress.toString());

    ObjectField customerAddr = fields.get("customer_address").getObjectField();
    SimpleField city = customerAddr.getFields().get("city").getSimpleField();
    assertEquals("New York", city.getValue(), "City mismatch");

    InferenceActiveOptions activeOptions = inference.getActiveOptions();
    assertNotNull(activeOptions);
    assertFalse(activeOptions.getConfidence());
    assertFalse(activeOptions.getRag());
    assertFalse(activeOptions.getRawText());
    assertFalse(activeOptions.getTextContext());
    assertFalse(activeOptions.getPolygon());
  }

  @Test
  @DisplayName("exposes polygon coordinates and confidence comparisons")
  void financialDocument_withCoordinates_exposesPolygonAndConfidenceComparisons() throws IOException {
    var response = loadResponse("financial_document/complete_with_coordinates.json");
    assertNotNull(response.getInference());

    SimpleField dateField = response
      .getInference()
      .getResult()
      .getFields()
      .get("date")
      .getSimpleField();
    assertNotNull(dateField.getLocations());
    assertNotNull(dateField.getLocations().get(0));
    assertEquals(0, dateField.getLocations().get(0).getPage());

    Polygon polygon = dateField.getLocations().get(0).getPolygon();
    List<Point> coords = polygon.getCoordinates();
    assertEquals(4, coords.size());

    assertEquals(0.948979073166918, coords.get(0).getX(), 1e-9);
    assertEquals(0.23097924535067715, coords.get(0).getY(), 1e-9);

    assertEquals(0.85422, coords.get(1).getX(), 1e-9);
    assertEquals(0.230072, coords.get(1).getY(), 1e-9);

    assertEquals(0.8540899268330819, coords.get(2).getX(), 1e-9);
    assertEquals(0.24365775464932288, coords.get(2).getY(), 1e-9);

    assertEquals(0.948849, coords.get(3).getX(), 1e-9);
    assertEquals(0.244565, coords.get(3).getY(), 1e-9);

    FieldConfidence confidence = dateField.getConfidence();
    assertEquals(FieldConfidence.Medium, confidence);

    assertTrue(confidence.greaterThan(FieldConfidence.Low));
    assertTrue(confidence.greaterThanOrEqual(FieldConfidence.Low));
    assertTrue(confidence.greaterThanOrEqual(FieldConfidence.Medium));
    assertTrue(confidence.lessThanOrEqual(FieldConfidence.Medium));
    assertTrue(confidence.lessThanOrEqual(FieldConfidence.Certain));
    assertTrue(confidence.lessThan(FieldConfidence.Certain));
  }

  @Test
  @DisplayName("all nested structures are typed correctly")
  void deepNestedFields_areTypedCorrectly() throws IOException {
    var response = loadResponse("deep_nested_fields.json");
    ExtractionInference inference = response.getInference();
    assertNotNull(inference);

    var root = inference.getResult().getFields();
    assertNotNull(root.get("field_simple").getSimpleField());
    assertNotNull(root.get("field_object").getObjectField());

    ObjectField fieldObject = root.get("field_object").getObjectField();
    assertNotNull(fieldObject.getObjectField("sub_object_object"));
    InferenceFields lvl1 = fieldObject.getFields();
    assertNotNull(lvl1.get("sub_object_list").getListField());
    assertNotNull(lvl1.get("sub_object_object").getObjectField());
    assertEquals(1, lvl1.get("sub_object_object").getObjectField().getListFields().size());
    assertEquals(1, lvl1.get("sub_object_object").getObjectField().getObjectFields().size());
    assertEquals(
      1,
      lvl1
        .get("sub_object_object")
        .getObjectField()
        .getListField("sub_object_object_sub_object_list")
        .getItems()
        .size()
    );
    assertEquals(
      "value_6",
      lvl1
        .get("sub_object_object")
        .getObjectField()
        .getSimpleField("sub_object_object_sub_object_simple")
        .getStringValue()
    );

    ObjectField subObjectObject = lvl1.get("sub_object_object").getObjectField();
    InferenceFields lvl2 = subObjectObject.getFields();
    assertNotNull(lvl2.get("sub_object_object_sub_object_list").getListField());

    ListField nestedList = lvl2.get("sub_object_object_sub_object_list").getListField();
    List<DynamicField> items = nestedList.getItems();
    assertFalse(items.isEmpty());
    assertNotNull(items.get(0).getObjectField());

    ObjectField firstItem = items.get(0).getObjectField();
    SimpleField deepSimple = firstItem
      .getFields()
      .get("sub_object_object_sub_object_list_simple")
      .getSimpleField();
    assertEquals("value_9", deepSimple.getValue());
  }

  @Test
  @DisplayName("file properties are exposed")
  void standardFieldTypes_exposesFileProperties() throws IOException {
    var response = loadResponse("standard_field_types.json");
    ExtractionInference inference = response.getInference();
    assertNotNull(inference);

    InferenceFile file = inference.getFile();
    assertNotNull(file);
    assertEquals("test-file-name.jpg", file.getName());
    assertEquals("image/jpeg", file.getMimeType());
    assertEquals(1, file.getPageCount());
    assertNull(file.getAlias());
  }

  @Test
  @DisplayName("simple fields are recognised")
  void standardFieldTypes_recognisesSimpleFields() throws IOException {
    var response = loadResponse("standard_field_types.json");
    ExtractionInference inference = response.getInference();
    assertNotNull(inference);

    var fields = inference.getResult().getFields();

    assertNotNull(fields.get("field_simple_string").getSimpleField());

    var fieldSimpleString = fields.getSimpleField("field_simple_string");
    testSimpleFieldString(fieldSimpleString);
    assertEquals(FieldConfidence.Certain, fieldSimpleString.getConfidence());
    assertEquals(1, fieldSimpleString.getLocations().size());

    var fieldSimpleFloat = fields.get("field_simple_float").getSimpleField();
    assertNotNull(fieldSimpleFloat);
    assertInstanceOf(BigDecimal.class, fieldSimpleFloat.getValue());
    assertEquals(fieldSimpleFloat.getValue(), fieldSimpleFloat.getBigDecimalValue());
    assertEquals(1.1, fieldSimpleFloat.getDoubleValue());
    assertThrows(ClassCastException.class, fieldSimpleFloat::getStringValue);
    assertThrows(ClassCastException.class, fieldSimpleFloat::getBooleanValue);
    assertEquals(FieldConfidence.High, fieldSimpleFloat.getConfidence());

    var fieldSimpleInt = fields.get("field_simple_int").getSimpleField();
    assertNotNull(fieldSimpleInt);
    assertInstanceOf(BigDecimal.class, fieldSimpleInt.getValue());
    assertEquals(fieldSimpleInt.getValue(), fieldSimpleInt.getBigDecimalValue());
    assertEquals(12.0, fieldSimpleInt.getDoubleValue());
    assertEquals(FieldConfidence.Medium, fieldSimpleInt.getConfidence());
    assertThrows(ClassCastException.class, fieldSimpleInt::getStringValue);

    var fieldSimpleZero = fields.get("field_simple_zero").getSimpleField();
    assertNotNull(fieldSimpleZero);
    assertEquals(FieldConfidence.Low, fieldSimpleZero.getConfidence());
    assertInstanceOf(BigDecimal.class, fieldSimpleZero.getValue());
    assertEquals(0.0, fieldSimpleZero.getDoubleValue());
    assertEquals(BigDecimal.ZERO, fieldSimpleZero.getBigDecimalValue());
    assertThrows(ClassCastException.class, fieldSimpleZero::getStringValue);
    assertThrows(ClassCastException.class, fieldSimpleZero::getBooleanValue);

    var fieldSimpleBool = fields.get("field_simple_bool").getSimpleField();
    assertNotNull(fieldSimpleBool);
    assertInstanceOf(Boolean.class, fieldSimpleBool.getValue());
    assertEquals(fieldSimpleBool.getValue(), fieldSimpleBool.getBooleanValue());
    assertThrows(ClassCastException.class, fieldSimpleBool::getStringValue);
    assertThrows(ClassCastException.class, fieldSimpleBool::getDoubleValue);
    assertThrows(ClassCastException.class, fieldSimpleBool::getBigDecimalValue);

    var fieldSimpleNull = fields.get("field_simple_null").getSimpleField();
    assertNotNull(fieldSimpleNull);
    assertNull(fieldSimpleNull.getValue());
    assertNull(fieldSimpleNull.getStringValue());
    assertNull(fieldSimpleNull.getBooleanValue());
    assertNull(fieldSimpleNull.getDoubleValue());
    assertNull(fieldSimpleNull.getBigDecimalValue());
  }

  @Test
  @DisplayName("simple list fields are recognised")
  void standardFieldTypes_recognisesSimpleListFields() throws IOException {
    var response = loadResponse("standard_field_types.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var fields = inference.getResult().getFields();

    var listField = fields.get("field_simple_list").getListField();
    assertNotNull(listField);

    // Low level (dynamic) access
    List<DynamicField> dynamicItems = listField.getItems();
    assertEquals(2, dynamicItems.size());
    SimpleField firstDynamicItem = dynamicItems.get(0).getSimpleField();
    assertNotNull(firstDynamicItem);
    assertEquals(FieldConfidence.Medium, firstDynamicItem.getConfidence());
    assertInstanceOf(String.class, firstDynamicItem.getValue());
    for (DynamicField item : dynamicItems) {
      SimpleField itemField = item.getSimpleField();
      testSimpleFieldString(itemField);
      assertEquals(1, itemField.getLocations().size());
    }

    // High level (typed) access
    List<SimpleField> simpleItems = listField.getSimpleItems();
    assertEquals(2, simpleItems.size());
    SimpleField firstSimpleItem = simpleItems.get(0);
    assertEquals(FieldConfidence.Medium, firstSimpleItem.getConfidence());
    for (SimpleField itemField : simpleItems) {
      testSimpleFieldString(itemField);
      assertEquals(1, itemField.getLocations().size());
    }

    assertThrows(IllegalStateException.class, listField::getObjectItems);
  }

  @Test
  @DisplayName("object field variants are recognised")
  void standardFieldTypes_recognisesObjectFields() throws IOException {
    var response = loadResponse("standard_field_types.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var fields = inference.getResult().getFields();

    ObjectField fieldObject = fields.get("field_object").getObjectField();
    assertNotNull(fieldObject);

    InferenceFields subFieldsDynamic = fieldObject.getFields();
    assertEquals(2, subFieldsDynamic.size());
    SimpleField dynamicSubfield1 = subFieldsDynamic.get("subfield_1").getSimpleField();
    assertInstanceOf(String.class, dynamicSubfield1.getValue());
    assertEquals(FieldConfidence.High, dynamicSubfield1.getConfidence());
    for (Map.Entry<String, DynamicField> entry : subFieldsDynamic.entrySet()) {
      String fieldName = entry.getKey();
      SimpleField subField = entry.getValue().getSimpleField();
      testObjectSubFieldSimpleString(fieldName, subField);
    }

    LinkedHashMap<String, SimpleField> subFieldsSimple = fieldObject.getSimpleFields();
    assertEquals(2, subFieldsSimple.size());
    SimpleField simpleSubfield1 = subFieldsSimple.get("subfield_1");
    assertEquals(FieldConfidence.High, simpleSubfield1.getConfidence());
    for (Map.Entry<String, SimpleField> entry : subFieldsSimple.entrySet()) {
      String fieldName = entry.getKey();
      SimpleField subField = entry.getValue();
      testObjectSubFieldSimpleString(fieldName, subField);
    }
  }

  @Test
  @DisplayName("object list fields are recognised")
  void standardFieldTypes_recognisesObjectListFields() throws IOException {
    var response = loadResponse("standard_field_types.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var fields = inference.getResult().getFields();

    ListField listField = fields.get("field_object_list").getListField();
    assertNotNull(listField);

    List<DynamicField> dynamicItems = listField.getItems();
    assertEquals(2, dynamicItems.size());
    ObjectField firstDynamicItem = dynamicItems.get(0).getObjectField();
    assertEquals(
      FieldConfidence.Low,
      firstDynamicItem.getFields().get("subfield_1").getSimpleField().getConfidence()
    );
    for (DynamicField item : dynamicItems) {
      ObjectField itemField = item.getObjectField();
      assertNotNull(itemField);
      InferenceFields itemFields = itemField.getFields();
      assertEquals(2, itemFields.size());
    }

    List<ObjectField> objectItems = listField.getObjectItems();
    assertEquals(2, objectItems.size());
    ObjectField firstObjectItem = objectItems.get(0);
    assertEquals(
      FieldConfidence.Low,
      firstObjectItem.getSimpleFields().get("subfield_1").getConfidence()
    );
    for (ObjectField itemField : objectItems) {
      assertNotNull(itemField);
      HashMap<String, SimpleField> itemFields = itemField.getSimpleFields();
      assertEquals(2, itemFields.size());
      InferenceFields itemSubFields = itemField.getFields();
      SimpleField itemSubfield1 = itemSubFields.getSimpleField("subfield_1");
      assertInstanceOf(String.class, itemSubfield1.getValue());
      for (Map.Entry<String, SimpleField> entry : itemFields.entrySet()) {
        String fieldName = entry.getKey();
        SimpleField subfield = entry.getValue();
        testObjectSubFieldSimpleString(fieldName, subfield);
      }
    }

    assertThrows(IllegalStateException.class, listField::getSimpleItems);
  }

  @Test
  @DisplayName("allow getting fields using generics")
  void standardFieldTypes_allowsGettingFieldsUsingGenerics() throws IOException {
    var response = loadResponse("standard_field_types.json");
    var inference = response.getInference();
    assertNotNull(inference);
    var fields = inference.getResult().getFields();

    assertEquals(
      fields.get("field_simple_bool").getSimpleField(),
      fields.get("field_simple_bool").getField(SimpleField.class)
    );
    assertEquals(
      fields.get("field_simple_bool").getSimpleField(),
      fields.getSimpleField("field_simple_bool")
    );

    assertEquals(
      fields.get("field_simple_list").getListField(),
      fields.get("field_simple_list").getField(ListField.class)
    );
    assertEquals(
      fields.get("field_simple_list").getListField(),
      fields.getListField("field_simple_list")
    );

    assertEquals(
      fields.get("field_object").getObjectField(),
      fields.get("field_object").getField(ObjectField.class)
    );
    assertEquals(
      fields.get("field_object").getObjectField(),
      fields.getObjectField("field_object")
    );
  }

  @Test
  @DisplayName("confidence and locations are usable")
  void standardFieldTypes_exposesUsableConfidenceAndLocations() throws IOException {
    var response = loadResponse("standard_field_types.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var fields = inference.getResult().getFields();

    SimpleField fieldSimpleString = fields.get("field_simple_string").getField(SimpleField.class);
    FieldConfidence confidence = fieldSimpleString.getConfidence();
    boolean isCertain = confidence == FieldConfidence.Certain;
    assertTrue(isCertain);
    assertEquals(3, confidence.ordinal());
    assertTrue(confidence.greaterThanOrEqual(FieldConfidence.Certain));
    assertTrue(confidence.greaterThan(FieldConfidence.Medium));
    assertTrue(confidence.lessThanOrEqual(FieldConfidence.Certain));
    assertFalse(confidence.lessThan(FieldConfidence.Certain));

    List<FieldLocation> locations = fieldSimpleString.getLocations();
    assertEquals(1, locations.size());
    FieldLocation location = locations.get(0);

    Polygon polygon = location.getPolygon();
    List<Point> coords = polygon.getCoordinates();
    assertEquals(4, coords.size());
    double topX = coords.get(0).getX();
    assertEquals(0.0, topX);

    Point center = polygon.getCentroid();
    assertEquals(0.5, center.getX(), 0.00001);

    int pageIndex = location.getPage();
    assertEquals(0, pageIndex);
  }

  @Test
  @DisplayName("RST output is valid")
  void rstOutput_isValid() throws IOException {
    var response = loadResponse("standard_field_types.json");
    assertStringEqualsFile(
      response.toString(),
      getV2ProductPath("extraction/standard_field_types.rst")
    );
  }

  @Test
  @DisplayName("raw texts option is parsed and exposed")
  void rawText_whenActivated_isParsedAndExposed() throws IOException {
    var response = loadResponse("raw_texts.json");
    var inference = response.getInference();
    assertNotNull(inference);

    InferenceActiveOptions activeOptions = inference.getActiveOptions();
    assertNotNull(activeOptions);
    assertFalse(activeOptions.getRag());
    assertTrue(activeOptions.getRawText());
    assertFalse(activeOptions.getPolygon());
    assertFalse(activeOptions.getConfidence());
    assertFalse(activeOptions.getTextContext());
    assertFalse(activeOptions.getDataSchema().getReplace());

    assertNull(inference.getResult().getRag());

    RawText rawText = inference.getResult().getRawText();
    assertEquals(2, rawText.getPages().size());

    for (RawTextPage page : rawText.getPages()) {
      assertNotNull(page.getContent());
      assertFalse(page.getContent().isEmpty());
    }

    RawTextPage first = rawText.getPages().get(0);
    assertEquals("This is the raw text of the first page...", first.getContent());
  }

  @Test
  @DisplayName("RAG metadata is exposed when matched")
  void rag_whenMatched_exposesMetadata() throws IOException {
    var response = loadResponse("rag_matched.json");
    var inference = response.getInference();
    assertNotNull(inference);

    RagMetadata rag = inference.getResult().getRag();
    assertNotNull(rag);
    assertEquals("12345abc-1234-1234-1234-123456789abc", rag.getRetrievedDocumentId());
  }

  @Test
  @DisplayName("RAG metadata is exposed when not matched")
  void rag_whenNotMatched_exposesMetadata() throws IOException {
    var response = loadResponse("rag_not_matched.json");
    var inference = response.getInference();
    assertNotNull(inference);

    RagMetadata rag = inference.getResult().getRag();
    assertNotNull(rag);
    assertNull(rag.getRetrievedDocumentId());
  }

  @Test
  @DisplayName("computed fields deserialize successfully when all are filled")
  void postprocessing_whenAllFilled_deserializesComputedFields() throws IOException {
    var response = loadResponse("postprocessing/response_all_filled.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var computedFields = inference.getResult().getComputedFields();
    assertNotNull(computedFields);
    assertEquals(5, computedFields.size());
    assertTrue((Boolean) computedFields.getSimpleField("is_adult").getValue());
    assertEquals(
      "123 ANY STREET, TORONTO, ON, MOM OMO, Canada",
      computedFields.getSimpleField("complete_address").getValue()
    );
    assertEquals(
      -924.0,
      ((Number) computedFields.getSimpleField("days_valid").getValue()).doubleValue()
    );
    assertEquals(2, computedFields.getListField("given_names_list").getItems().size());

    var holder = computedFields.getObjectField("holder");
    assertNotNull(holder);
    assertEquals(2, holder.getListField("given_names").getItems().size());
    assertEquals("JANE", holder.getListField("given_names").getSimpleItems().get(0).getValue());
    assertEquals("DOE", holder.getSimpleField("surnames").getValue());
    assertEquals("1975-11-20", holder.getSimpleField("date_of_birth").getValue());
    assertEquals(51.0, ((Number) holder.getSimpleField("age").getValue()).doubleValue());
    assertEquals("TORONTO", holder.getObjectField("details").getSimpleField("city").getValue());

    assertStringEqualsFile(
      response.toString(),
      getV2ProductPath("extraction/postprocessing/response_all_filled.rst")
    );
  }

  @Test
  @DisplayName("computed field error details are exposed")
  void postprocessing_whenOneError_exposesErrorDetails() throws IOException {
    var response = loadResponse("postprocessing/response_errors.json");
    var inference = response.getInference();
    assertNotNull(inference);

    var result = inference.getResult();
    assertNotNull(result.getComputedFields());
    assertEquals(5, result.getComputedFields().size());

    var errorField = result.getComputedFields().get("complete_address");
    assertNull(errorField.getSimpleField().getValue());
    assertNotNull(errorField.getError());
    assertTrue(errorField.hasError());
    assertEquals("POSTPROC-001", errorField.getError().getCode());
    assertEquals("Postprocessing Input Error", errorField.getError().getTitle());
    assertTrue(errorField.getError().getDetail().contains("no populated components"));

    var holderField = result.getComputedFields().get("holder");
    assertNotNull(holderField.getObjectField());
    assertNull(holderField.getSimpleField());
    assertNull(holderField.getListField());
    assertNotNull(holderField.getObjectField().getFields());
    assertTrue(holderField.getObjectField().getFields().isEmpty());
    assertNotNull(holderField.getError());
    assertTrue(holderField.hasError());
    assertEquals("POSTPROC-002", holderField.getError().getCode());
    assertEquals("Postprocessing Execution Error", holderField.getError().getTitle());
    assertTrue(holderField.getError().getDetail().contains("compute object"));
    assertSame(holderField.getError(), holderField.getObjectField().getError());
  }

  @Test
  @DisplayName("text context is present and true when enabled")
  void textContext_whenEnabled_isPresentAndTrue() throws IOException {
    var resp = loadResponse("text_context_enabled.json");
    ExtractionInference inference = resp.getInference();
    assertNotNull(inference);
    assertTrue(inference.getActiveOptions().getTextContext());
  }

  @Test
  @DisplayName("data schema is present and true when enabled")
  void dataSchema_whenEnabled_isPresentAndTrue() throws IOException {
    var resp = loadResponse("data_schema_replace.json");
    ExtractionInference inference = resp.getInference();
    assertNotNull(inference);
    var fields = inference.getResult().getFields();
    assertEquals("a test value", fields.get("test_replace").getSimpleField().getStringValue());

    assertTrue(inference.getActiveOptions().getDataSchema().getReplace());
  }
}
