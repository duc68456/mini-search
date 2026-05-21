package com.minisearch.storage;

public interface DocumentStorage {
  void save (String url, String title, String content);
}
