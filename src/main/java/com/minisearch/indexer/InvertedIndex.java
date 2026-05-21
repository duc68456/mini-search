package com.minisearch.indexer;

import java.io.Serializable;
import java.util.Map;
// import java.util.Set;
// import java.io.File;
// import java.io.FileInputStream;
// import java.io.FileOutputStream;
// import java.io.IOException;
// import java.io.ObjectInputStream;
// import java.io.ObjectOutputStream;
// import java.io.PrintStream;
// import java.nio.charset.StandardCharsets;
// // import java.util.HashMap;
// import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import java.util.Collections;
import java.util.HashMap;

// import java.util.concurrent.ExecutorService;
// import java.util.concurrent.Executors;

// import java.io.IOException;

public class InvertedIndex implements Indexer, Serializable {
  private static final long serialVersionUID = 1L;
  
  private final Map<String, Map<String, Integer>> invertedIndex;

  private final AtomicInteger totalDocuments = new AtomicInteger(0);

  private final Map<String, Integer> documentLengths;

  // private static ConfigLoader configLoader = new ConfigLoader();

  public boolean isIndexed(String docId) {
    return documentLengths.containsKey(docId);
  }

  public InvertedIndex() {
    this.invertedIndex = new ConcurrentHashMap<>();
    this.documentLengths = new ConcurrentHashMap<>();
  }

  @Override
  public void addDocument(String documentId, String content) {
    if (content == null || content.isEmpty()) {
      return;
    }
    // String cleanedContent = content.toLowerCase().replaceAll("[^a-zA-Z0-9 ] ", "");

    // String[] words = cleanedContent.split("\\s+");

    String[] words = content.toLowerCase().split("[^\\p{L}\\p{N}]+");

    documentLengths.put(documentId, words.length);
    totalDocuments.getAndIncrement();

    // ExecutorService executors = Executors.newFixedThreadPool(5);

    // executors.execute(() -> {
    //   try {
    //     if 
    //   }
    // })
    for (String word : words) {
      if (!word.isEmpty()) {
        invertedIndex.computeIfAbsent(word, k -> new ConcurrentHashMap<>())
            .merge(documentId, 1, Integer::sum);
      }
    }
  }
  
  public void printSearchResults(String query, int page, int pageSize) {
    System.out.println("Kết quả tìm kiếm cho: '" + query + "'");
    List<SearchResult> results = search(query, page, pageSize);
    
    if (results.isEmpty()) {
      System.out.println("Không tìm thấy kết quả nào.");
      return;
    }
    
    int rank = 1;
    for (SearchResult docId : results) {
      System.out.println(rank + ". " + docId);
      rank++;
    }
  }

  public List<SearchResult> search(String query) {
    if (query == null || query.trim().isEmpty()) {
      return Collections.emptyList();
    }

    String[] queryTerms = query.toLowerCase().split("[^\\p{L}\\p{N}]+");

    Map<String, Double> documentScores = new HashMap<>();

    // int totalDocuments = documentLengths.size();

    for (String term : queryTerms) {
      if (term.isEmpty() || !invertedIndex.containsKey(term)) continue;

      Map<String, Integer> docFrequencies = invertedIndex.get(term);

      int docsContainingTerm = docFrequencies.size();
      double idf = Math.log(totalDocuments.doubleValue() / docsContainingTerm);

      for (Map.Entry<String, Integer> entry : docFrequencies.entrySet()) {
        String docId = entry.getKey();
        int termFrequencyInDoc = entry.getValue();
        int totalWordsInDoc = documentLengths.get(docId);

        double tf = (double) termFrequencyInDoc / totalWordsInDoc;

        double tfIdfScore = tf * idf;

        documentScores.merge(docId, tfIdfScore, Double::sum);
      }
    }

    return documentScores.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .map(entry -> new SearchResult(entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    // return invertedIndex.getOrDefault(keyword.toLowerCase(), Collections.emptySet());
  }

  public List<SearchResult> search(String keyword, int page, int pageSize) {
    List<SearchResult> allResults = this.search(keyword);

    if (allResults.isEmpty()) {
      return Collections.emptyList();
    }

    int totalResults = allResults.size();
    int fromIndex = (page - 1) * pageSize;
    int toIndex = Math.min(fromIndex + pageSize, totalResults);

    if (fromIndex >= totalResults) {
      System.out.println("Page " + page + " is not exist. Only have " + 
                         (int) Math.ceil((double) totalResults / pageSize) + " pages.");
      return Collections.emptyList();
    }

    return allResults.subList(fromIndex, toIndex);
  }
}
