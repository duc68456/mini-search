package com.minisearch.indexer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import com.minisearch.config.ConfigLoader;

public class IndexStorage {
  private static final String INDEX_FILE;

  static {
    INDEX_FILE = ConfigLoader.getProperty("index_file");
  }

  public static void saveIndex(InvertedIndex index) {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(INDEX_FILE))) {
      oos.writeObject(index);
      System.out.println("Index saved in " + INDEX_FILE);
    } catch (IOException e) {
      System.err.println("Error when saving Index: " + e.getMessage());
    }
  }

  public static InvertedIndex loadIndex() {
    File file = new File(INDEX_FILE);
    if (!file.exists()) {
      System.out.println("Index isn't exist, create new");
      return new InvertedIndex();
    }

    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
      System.out.println("Loading index from cache...");
      return (InvertedIndex) ois.readObject();
    } catch (IOException | ClassNotFoundException e) {
      System.err.println("Error when loading/creating index: " + e.getMessage());
      return new InvertedIndex();
    }
  }
}
