package com.mycompany.app;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class App {

  public static void main(String[] args) throws Exception {
    // Загрузка данных из файла
    Map<String, String> data = new HashMap<>();
    List<String> tracks = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader("data/data.txt"))) {
      String line;
      while ((line = br.readLine()) != null) {
        if (line.startsWith("Artist:"))
          data.put("artist", line.substring(7).trim());
        else if (line.startsWith("Title:"))
          data.put("title", line.substring(6).trim());
        else if (line.matches("Track\\d+:.*"))
          tracks.add(line.substring(line.indexOf(':') + 1).trim());
      }
    }

    System.out.println("Artist: " + data.get("artist"));
    System.out.println("Title: " + data.get("title"));
    System.out.println("Tracks: " + tracks.size());

    // Настройка Chrome
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");

    // Настройка загрузки файлов
    Map<String, Object> prefs = new HashMap<>();
    prefs.put("download.default_directory",
        Paths.get("result").toAbsolutePath().toString());
    prefs.put("download.prompt_for_download", false);
    options.setExperimentalOption("prefs", prefs);

    WebDriver driver = new ChromeDriver(options);
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    try {
      driver.get("http://www.papercdcase.com/index.php");
      System.out.println("Page loaded: " + driver.getTitle());

      // Заполнение формы
      WebElement artist = driver.findElement(
          By.xpath("//input[@name='artist']"));
      artist.clear();
      artist.sendKeys(data.get("artist"));

      WebElement title = driver.findElement(
          By.xpath("//input[@name='title']"));
      title.clear();
      title.sendKeys(data.get("title"));

      // Заполнение треков
      for (int i = 0; i < Math.min(tracks.size(), 18); i++) {
        int col = i < 9 ? 1 : 2;
        int row = i < 9 ? i + 1 : i - 8;
        try {
          WebElement track = driver.findElement(
              By.xpath("//input[@name='tracks[" + col + "][" + row + "]']"));
          track.clear();
          track.sendKeys(tracks.get(i));
        } catch (Exception e) {
          System.out.println("Track " + (i+1) + " field not found");
        }
      }

      // Выбор типа: Jewel case
      try {
        WebElement jewel = driver.findElement(
            By.xpath("//input[@name='type' and @value='jewel']"));
        if (!jewel.isSelected()) jewel.click();
      } catch (Exception e) {
        System.out.println("Jewel case radio not found");
      }

      // Выбор формата: A4
      try {
        WebElement a4 = driver.findElement(
            By.xpath("//input[@name='paperfmt' and @value='a4']"));
        if (!a4.isSelected()) a4.click();
      } catch (Exception e) {
        System.out.println("A4 radio not found");
      }

      // Нажатие кнопки генерации
      WebElement btn = driver.findElement(
          By.xpath("//input[@type='submit']"));
      btn.submit();

      Thread.sleep(3000);
      System.out.println("Form submitted successfully!");

    } catch (Exception e) {
      System.out.println("Error: " + e.getMessage());
    } finally {
      driver.quit();
    }
  }
}
