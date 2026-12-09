package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.time.Duration;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class Wrappers {
    WebDriver driver;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
    }

    public void openUrl() {
        driver.get("https://www.youtube.com");
    }

    public void clickElement(WebElement element) {
        element.click();
    }

    public WebElement waitForElement(By locator) {
        try {
              WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            System.out.println("Unable to find clickable element: " + e.getMessage());
            throw e;
        }
      
    }

    public WebElement waitForVisibility(By locator) {
        try {
             WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (NoSuchElementException e) {
            System.out.println("Unable to find visible element: " + e.getMessage());
            throw e;
        }
       
    }

    public void scrollTo(WebElement element) {
    try {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    } catch (Exception e) {
        System.out.println("Unable to scroll to element: " + e.getMessage());
    }
}

    public WebElement goToTopSelling() throws InterruptedException {
        try {
             WebElement movieTab = waitForElement(
        By.xpath("//tp-yt-paper-item[@role='link'][.//yt-formatted-string[contains(text(),'Movies & TV')]]"));

        clickElement(movieTab);
        Thread.sleep(3000);

        WebElement topSellingSection = waitForVisibility(
        By.xpath("//span[@id='title' and contains(text(),'Top selling')]/ancestor::ytd-shelf-renderer"));

        scrollTo(topSellingSection);
        Thread.sleep(3000);

    return topSellingSection;
        } catch (Exception e) {
            System.out.println("Unable to go to Top Selling section: " + e.getMessage());
            throw e;
        }
       
}

public void clickUntilDisable(By locator) {
    try {
        WebElement element = driver.findElement(locator);

        while (element.isDisplayed()) {
            element.click();
            element = driver.findElement(locator);
        }

    } catch (NoSuchElementException e) {
        System.out.println("Reached the end, right arrow is gone.");
    }
}

public List<WebElement> getMovies(WebElement section) {
    return section.findElements(
        By.xpath(".//ytd-grid-movie-renderer"));
}

public List<String> getMovieDetails(WebElement lastMovie) {
    try {
        String movieCategory = lastMovie.findElement(
        By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')]")
    ).getText().split(" ")[0];

    List<WebElement> badges = lastMovie.findElements(By.xpath(".//ytd-badge-supported-renderer[contains(@class,'badges')]//badge-shape"));
    String movieBadge = badges.get(badges.size() - 1).getAttribute("aria-label");

    List<String> movieDetails = new ArrayList<>();
    movieDetails.add(movieCategory);
    movieDetails.add(movieBadge);

    return movieDetails;
        
    } catch (Exception e) {
        System.out.println("Unable to get movie details: " + e.getMessage());
        return null;
    }  
    
}

public int getMusicDetails(WebElement firstSection) {
    try {
        List<WebElement> musicList = firstSection.findElements(By.xpath(".//ytd-rich-item-renderer"));
        WebElement lastPlaylist = musicList.get(musicList.size() - 1);

        String playlistName = lastPlaylist.findElement(By.xpath(".//a[contains(@class,'ytLockupMetadataViewModelTitle')]")).getText();
        System.out.println("Playlist Name: " + playlistName);

        String songCount = lastPlaylist.findElement(By.xpath(".//div[contains(@class,'ytBadgeShapeText')]")).getText();

        return Integer.parseInt(songCount.split(" ")[0]);

    } catch (Exception e) {
        System.out.println("Unable to get music details: " + e.getMessage());
        throw e;
    }
}

public long getLiveNewsDetails(WebElement video) {
    try {
        String title = video.findElement(By.xpath(".//a[@id='video-title-link']")).getText();

        System.out.println("Video Title: " + title);
        List<WebElement> voteElement = video.findElements(By.xpath(".//span[contains(@class,'inline-metadata-item')]"));

        if (voteElement.isEmpty()) {
            System.out.println("Votes: 0");
            return 0;
        }

        String votes = voteElement.get(0).getText();
        System.out.println("Votes: " + votes);

        String count = votes.split(" ")[0];

        return convertCount(count);
    } catch (Exception e) {
        System.out.println("Unable to get live news details: " + e.getMessage());
        throw e;
    }
}

public long convertCount(String count) {
    char lastChar = count.charAt(count.length() - 1);

    String value = count;
    long multiplier = 1;

    if (lastChar == 'K' || lastChar == 'M' || lastChar == 'B') {
        value = count.substring(0, count.length() - 1);

        switch (lastChar) {
            case 'K':
                multiplier = 1000;
                break;
            case 'M':
                multiplier = 1000000;
                break;
            case 'B':
                multiplier = 1000000000;
                break;
        }
    }

    return (long) (Double.parseDouble(value) * multiplier);
}

public void sendInput(WebElement element, String text) {
    element.sendKeys(text);
}

public long getVideoViews(WebElement video) {
    List<WebElement> viewElements = video.findElements(
        By.xpath(".//span[contains(@class,'inline-metadata-item')]")
    );

    if (viewElements.isEmpty()) {
        return 0;
    }

    String views = viewElements.get(0).getText();

    if (views.contains("No views")) {
        return 0;
    }

    String count = views.split(" ")[0].replace(",", "");

    return convertCount(count);
}
    
}
