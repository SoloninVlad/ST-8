package com.mycompany.app;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class AppTest {

  @Test
  public void testDataFileExists() {
    java.io.File f = new java.io.File("data/data.txt");
    assertTrue(f.exists());
  }

  @Test
  public void testDataFileHasArtist() throws Exception {
    boolean found = false;
    try (BufferedReader br = new BufferedReader(
        new FileReader("data/data.txt"))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.startsWith("Artist:")) { found = true; break; }
      }
    }
    assertTrue(found);
  }

  @Test
  public void testDataFileHasTitle() throws Exception {
    boolean found = false;
    try (BufferedReader br = new BufferedReader(
        new FileReader("data/data.txt"))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.startsWith("Title:")) { found = true; break; }
      }
    }
    assertTrue(found);
  }

  @Test
  public void testDataFileHasTracks() throws Exception {
    List<String> tracks = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(
        new FileReader("data/data.txt"))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.matches("Track\\d+:.*"))
          tracks.add(line.substring(line.indexOf(':') + 1).trim());
      }
    }
    assertTrue(tracks.size() > 0);
  }
}
