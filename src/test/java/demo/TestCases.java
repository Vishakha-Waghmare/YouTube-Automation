package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import org.testng.Assert;
import org.openqa.selenium.WebDriver;

import org.testng.Assert;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ 
        WebDriver driver;
        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

       @AfterTest
        public void endTest() {
            driver.quit();

        }

@Test
public void testCase01() 
{

    Wrappers wrapper = new Wrappers(driver);
    wrapper.openUrl();
    Assert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/");

    WebElement about = wrapper.waitForElement(By.xpath("//a[contains(@href,'/about')]"));
    wrapper.clickElement(about);

    WebElement message = wrapper.waitForVisibility(By.xpath("//div[contains(@class,'glue-content')]"));
    System.out.println("About Message: " + message.getText());

}

@Test
public void testCase02() throws InterruptedException {
    Wrappers wrapper = new Wrappers(driver);
    SoftAssert softAssert = new SoftAssert();

    wrapper.openUrl();
    Thread.sleep(3000);

    WebElement topSellingSection = wrapper.goToTopSelling();

    wrapper.clickUntilDisable(By.xpath(
        "//span[contains(text(),'Top selling')]/ancestor::ytd-shelf-renderer//div[@id='right-arrow']//button"));

    // last movie in the list = extreme right
    List<WebElement> movieList = wrapper.getMovies(topSellingSection);
    WebElement lastMovie = movieList.get(movieList.size() - 1);
    Thread.sleep(3000);
    
    List<String> movieDetails = wrapper.getMovieDetails(lastMovie);

    String movieCategory = movieDetails.get(0);
    String movieBadge = movieDetails.get(1);

    System.out.println("Movie Category: " + movieCategory);
    System.out.println("Movie Badge: " + movieBadge);

    boolean categoryFound = movieCategory.equals("Comedy")
        || movieCategory.equals("Animation")
        || movieCategory.equals("Drama")
        || movieCategory.equals("Romance")
        || movieCategory.equals("Action")
        || movieCategory.equals("Thriller");

    softAssert.assertTrue(categoryFound, "Movie category not found");

    boolean badgeFound = movieBadge.equals("A")
        || movieBadge.equals("U/A 13+")
        || movieBadge.equals("U/A");

    softAssert.assertTrue(badgeFound, "Movie badge is not valid");

    softAssert.assertAll();

}

@Test
public void testCase03() {
    Wrappers wrapper = new Wrappers(driver);
    SoftAssert softAssert = new SoftAssert();

    wrapper.openUrl();

    WebElement musicTab = wrapper.waitForElement(
        By.xpath("//tp-yt-paper-item[@role='link'][.//yt-formatted-string[normalize-space()='Music']]"));

    wrapper.clickElement(musicTab);

    WebElement firstSection = wrapper.waitForVisibility(
        By.xpath("(//ytd-rich-shelf-renderer[.//a[contains(@href,'/playlist?list=')]])[1]"));

    wrapper.scrollTo(firstSection);

    int tracks = wrapper.getMusicDetails(firstSection);

    System.out.println("Total Tracks: " + tracks);

    softAssert.assertTrue(tracks <= 50,"Playlist contains more than 50 tracks");
    softAssert.assertAll();

    System.out.println("Test Case 03 Passed!");
}

@Test 
public void testCase04() throws InterruptedException {
    Wrappers wrapper = new Wrappers(driver);

    wrapper.openUrl();
    Thread.sleep(3000);
     WebElement LiveTab = wrapper.waitForElement(
        By.xpath("//a[@id='endpoint' and .//yt-formatted-string[contains(text(),'Live')]]"));

    wrapper.clickElement(LiveTab);
    Thread.sleep(10000);

    WebElement liveNewsSection = wrapper.waitForVisibility(
    By.xpath("//ytd-rich-shelf-renderer[.//span[@id='title' and contains(text(),'Live Now - News')]]"));
    wrapper.scrollTo(liveNewsSection);

    List<WebElement> videos = liveNewsSection.findElements(By.xpath(".//ytd-rich-grid-media"));
    Assert.assertTrue(videos.size() >= 3,
    "Less than 3 Live News videos found");
    long totalVotes = 0;

    for (int i = 0; i < 3; i++) {
        long votes = wrapper.getLiveNewsDetails(videos.get(i));
        totalVotes = totalVotes + votes;
    }
    System.out.println("Total Votes: " + totalVotes);

    Assert.assertTrue(totalVotes >= 0,"Invalid total vote count");
    System.out.println("Test Case 04 Passed!");   
    
}

@Test(dataProvider = "excelData")
public void testCase05(String searchItem) throws InterruptedException {

    Wrappers wrapper = new Wrappers(driver);
    wrapper.openUrl();

    WebElement searchBox = wrapper.waitForVisibility(By.name("search_query"));
    wrapper.sendInput(searchBox, searchItem);
    searchBox.sendKeys(Keys.ENTER);
    wrapper.waitForVisibility(By.xpath("//ytd-video-renderer"));

    long totalViews = 0;
    long targetViews = 100000000;
    int calculatedVideos = 0;

    while (totalViews < targetViews) {

        List<WebElement> videos = driver.findElements(By.xpath("//ytd-video-renderer"));

        while (calculatedVideos < videos.size() && totalViews < targetViews) {
            long views = wrapper.getVideoViews(videos.get(calculatedVideos));
            totalViews = totalViews + views;
            calculatedVideos++;
        }

        if (totalViews >= targetViews) {
            break;
        }

        int previousSize = videos.size();
       ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.documentElement.scrollHeight);");
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
        ExpectedConditions.numberOfElementsToBeMoreThan(By.xpath("//ytd-video-renderer"), previousSize));

        videos = driver.findElements(By.xpath("//ytd-video-renderer"));

        if (videos.size() <= previousSize) {
            break;
        }
    }

    System.out.println("Search Item: " + searchItem);
    System.out.println("Total Views: " + totalViews);

    Assert.assertTrue(totalViews >= targetViews,
        "Total views did not reach 10 Crore for: " + searchItem);

    System.out.println("Test Case 05 Passed!");
}
}