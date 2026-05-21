package com.minisearch.indexer;

import java.io.Serializable;

public class SearchResult implements Serializable {
  private static final long serialVersionUID = 1L;
      
  private final String documentId;
  private final double score;

  public SearchResult(String documentId, double score) {
    this.documentId = documentId;
    this.score = score;
  }

  public String getDocumentId() {
    return documentId;
  }

  public double getScore() {
    return score;
  }

  @Override
  public String toString() {
    return String.format("%s (Điểm: %.4f)", documentId, score);
  }
}
