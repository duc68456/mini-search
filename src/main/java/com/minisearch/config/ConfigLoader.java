package com.minisearch.config;

import java.io.InputStream;
import java.io.IOException; 

import java.util.Properties;

public class ConfigLoader {
  private static final Properties properties = new Properties();

  static {
    try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {
      if (input == null) {
        System.out.println("Cant find file config.properties");
      }
      else {
        properties.load(input);
      }
    }
    catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static String getProperty (String key) {
    return properties.getProperty(key);
  }
}
