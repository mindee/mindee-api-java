package com.mindee.v2.product.extraction;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mindee.parsing.SummaryHelper;
import com.mindee.v2.parsing.inference.RagMetadata;
import com.mindee.v2.parsing.inference.RawText;
import com.mindee.v2.parsing.inference.field.InferenceFields;
import com.mindee.v2.parsing.inference.postprocessing.ComputedFields;
import java.util.StringJoiner;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * The inference result for an extraction request.
 */
@Getter
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public final class ExtractionResult {

  /**
   * Extracted fields, the key corresponds to the field's name in the data schema.
   */
  @JsonProperty("fields")
  private InferenceFields fields;

  /**
   * If 'rawText' was activated, contains the extracted text of the document.
   */
  @JsonProperty("raw_text")
  private RawText rawText;

  /**
   * If 'rag' was activated, contains metadata about the RAG operation.
   */
  @JsonProperty("rag")
  private RagMetadata rag;

  /**
   * If at least one postprocessing is active, each postprocessing's computed field.
   */
  @JsonProperty("computed_fields")
  private ComputedFields computedFields;

  @Override
  public String toString() {
    var joiner = new StringJoiner("\n");
    joiner.add("Fields").add("======");
    joiner.add(fields.toString());

    if (computedFields != null && !computedFields.isEmpty()) {
      joiner.add("").add("Computed Fields").add("===============");
      joiner.add(computedFields.toString());
    }

    return SummaryHelper.cleanSummary(joiner.toString());
  }
}
