package com.minisearch.crawler;

import com.minisearch.storage.DocumentStorage;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.IOException;

import org.jsoup.nodes.Document;
import org.jsoup.Jsoup;


public class WebCrawler {
  private final DocumentStorage storage;

  public WebCrawler (DocumentStorage storage) {
    this.storage = storage;
  }

  public void crawl(List<String> urls) {
    // try {
      // for (String url : urls) {
      //   System.out.println("crawling data " + url);

      //   Document doc = Jsoup.connect(url).get();

      //   String title = doc.title();
      //   // String content = doc.body().text();
      //   String content = doc.select("article").text();

      //   storage.save(url, title, content);
      // }
    ExecutorService executor = Executors.newFixedThreadPool(5);

    for (String url : urls) {
      executor.execute(() -> {
        try {
          System.out.println("Crawling url " + url + "with thread " + Thread.currentThread().getName());
          Document doc = Jsoup.connect(url).get();

          String title = doc.title();
          // String content = doc.select("article").text();
          String content = doc.body().text();
          storage.save(url, title, content);
        }
        catch (IOException e) {
          System.err.println("Error when crawling: " + e.getMessage());
        }
      });
    }

    executor.shutdown();
    // }
    // catch (IOException e) {
    //   System.err.println("Error when crawling: " + e.getMessage());
    // }
  }
}
