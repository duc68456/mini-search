package com.minisearch;

import com.minisearch.storage.TextFileStorage;
import com.minisearch.storage.DocumentStorage;
import com.minisearch.crawler.WebCrawler;
import com.minisearch.indexer.IndexStorage;
import com.minisearch.indexer.InvertedIndex;

import com.minisearch.config.ConfigLoader;

import java.util.List;
// import java.util.Set;
import java.util.Arrays;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.lang.InterruptedException;

public class Main {
  public static void main(String[] args) {
    System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
    System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

    InvertedIndex invertedIndex = IndexStorage.loadIndex();

    List<String> urls = Arrays.asList(
      "https://vi.wikipedia.org/wiki/Java_(ng%C3%B4n_ng%E1%BB%AF_l%E1%BA%ADp_tr%C3%ACnh)",
      "https://en.wikipedia.org/wiki/Node.js"
    );

    // DocumentStorage storage = new TextFileStorage();

    // WebCrawler crawler = new WebCrawler(storage);

    File dataFolder = new File(ConfigLoader.getProperty("storage.path"));

    if (!dataFolder.exists() || dataFolder.listFiles() == null || dataFolder.listFiles().length == 0) {
      DocumentStorage storage = new TextFileStorage();
      WebCrawler crawler = new WebCrawler(storage);
      crawler.crawl(urls);
    }

    if (dataFolder.exists() && dataFolder.isDirectory()) {
      File[] files = dataFolder.listFiles();
      ExecutorService executors = Executors.newFixedThreadPool(5);

      for (File file : files) {
        if (!invertedIndex.isIndexed(file.getName())) {
          executors.execute(() -> {
            try {
              Path filePath = file.toPath();
              String content = Files.readString(filePath, StandardCharsets.UTF_8);

              invertedIndex.addDocument(file.getName(), content);
            }
            catch (IOException e) {
              e.printStackTrace();
            }
          });
        }
      }

      executors.shutdown();
      try {
        if (!executors.awaitTermination(10, java.util.concurrent.TimeUnit.MINUTES)) {
          executors.shutdownNow();
        }
      }
      catch (InterruptedException e) {
        executors.shutdownNow();
      }
    }

    IndexStorage.saveIndex(invertedIndex); 
    // invertedIndex.printIndex();
    
    String query = "java";
    // List<String> results = invertedIndex.search(query);

    invertedIndex.printSearchResults(query, 1, 10);
    // invertedIndex.search("java", 1, 10);

    // if (results.isEmpty()) {
    //     System.out.println("Không tìm thấy kết quả cho từ khóa: " + query);
    // } else {
    //     System.out.println("Từ khóa '" + query + "' xuất hiện trong các file: " + results);
    // }
  }
}
