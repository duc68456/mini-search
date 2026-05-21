package com.minisearch.storage;

import java.io.File;
import java.io.BufferedWriter;
// import java.io.FileWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Paths;

import java.nio.charset.StandardCharsets;

import com.minisearch.config.ConfigLoader;

public class TextFileStorage implements DocumentStorage {
  // private String storagePath = "data/raw/";
  private String storagePath = ConfigLoader.getProperty("storage.path");

  public TextFileStorage() {
    // File directory = new File(storagePath);
    // if (!directory.exists()) {
    //   directory.mkdirs();
    // }
    if (storagePath != null) {
      File directory = new File(storagePath);
      if (!directory.exists()) {
        directory.mkdirs();
      }
    }
  }

  @Override
  public void save(String url, String title, String content) {
    String fileName = url.replaceAll("[^a-zA-Z0-9]", "-") + ".txt";

    try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(storagePath, fileName), StandardCharsets.UTF_8)) {
      // new BufferedWriter(new FileWriter(new File(storagePath, fileName)), StandardCharsets.UTF_8)) {
      writer.write("URL: " + url + "\n");
      writer.write("Title: " + title + "\n");
      writer.write("Content: " + content);
      System.out.println("File Saved");
    }
    catch (IOException e) {
      System.err.println("Error when write to file: " + e);
    }
  }
}
