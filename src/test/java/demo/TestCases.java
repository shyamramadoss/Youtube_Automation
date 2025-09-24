package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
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

import java.beans.Transient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import javax.swing.text.Utilities;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;
import dev.failsafe.internal.util.Assert;

public class TestCases extends ExcelDataProvider { // Lets us read the data
        ChromeDriver driver;
        WebDriverWait wait;
        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        //Adding a wait to page load to avoid page load exception.
        private void waitForPageToLoad() {
                wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete"));
            }
        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
                wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        }


        @Test(description = "Assert correct URL, Click on 'About' at the bottom of the sidebar, and print the message on the screen")
        public void testCase01() {
                driver.get("https://www.youtube.com/");
                waitForPageToLoad();
                String url = driver.getCurrentUrl();
                Assert.isTrue(url.contains("youtube"), "Url does not match");
                WebElement aboutElement = wait.until(ExpectedConditions
                                .elementToBeClickable(By.xpath("//a[@href='https://www.youtube.com/about/']")));
                aboutElement.click();
                WebElement aboutMessage = driver.findElement(By.xpath("//section[@class='ytabout__content']"));

                System.out.println("About message in the page is :" + aboutMessage.getText() + "And the title is "
                                + driver.getTitle());
        }

        @Test(description = "")
        public void testCase02() {
                driver.get("https://www.youtube.com/");
                waitForPageToLoad();
                wait.until(ExpectedConditions
                                .elementToBeClickable(By.xpath("//a[@title='Films']"))).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                                "//h3[@class='style-scope ytd-grid-movie-renderer']/ancestor::ytd-grid-movie-renderer[@class='style-scope yt-horizontal-list-renderer']")));
                

                WebElement rightArrow = driver.findElement(By.xpath(
                                "//span[@id='title' and contains(text(), 'Top selling')]/ancestor::div[@id='dismissible']//button[@aria-label='Next']"));
                while (rightArrow.isDisplayed()) {
                        rightArrow.click();
                }
                List<WebElement> parentMovieselement = driver.findElements(By.xpath(
                                "//h3[@class='style-scope ytd-grid-movie-renderer']/ancestor::ytd-grid-movie-renderer[@class='style-scope yt-horizontal-list-renderer']"));

                WebElement Lastelement = parentMovieselement.get(parentMovieselement.size() - 1);
                SoftAssert softAssert = new SoftAssert();
                WebElement contentRating = Lastelement.findElement(
                                By.xpath("(.//p[@class='style-scope ytd-badge-supported-renderer'])[ last()]"));

                String Ratings = contentRating.getText();
                System.out.println(Ratings);
                softAssert.assertFalse(Ratings.equals("A"), "This movie is not A for the last movie element");

                WebElement lastElementGenre = Lastelement
                                .findElement(By.xpath(".//span[contains(@class, 'grid-movie-renderer-metadata')]"));
                String lastGenretText = lastElementGenre.getText();
                System.out.println(lastGenretText);
                boolean Genre = lastGenretText.contains("Comedy") || lastGenretText.contains("Animation")
                                || lastGenretText.contains("Drama");
                softAssert.assertTrue(Genre, "The genre doesnt exists in Comedy, Animation, Drama");
                softAssert.assertAll();

        }

        @Test(description = "")
        // thread sleep was present here, would have passed because of this
        public void testCase03() {
                driver.get("https://www.youtube.com/");
                waitForPageToLoad();
                try {
                        wait.until(ExpectedConditions
                                        .elementToBeClickable(By.xpath("//a[@title='Music']"))).click();
                        wait.until(ExpectedConditions
                                        .elementToBeClickable(By.xpath(
                                                        "(//div[@class='style-scope ytd-rich-item-renderer']//ancestor::div[@class='style-scope ytd-rich-section-renderer'])[1]")));


                       
                                  
                        List <WebElement> songSection = driver.findElements(By.xpath("(//div[@id='contents-container'])[1]//ytd-rich-item-renderer[@class='style-scope ytd-rich-shelf-renderer'][not(@hidden)]"));
                        WebElement lastSongelement = songSection.get(songSection.size()-1);
                        String songName = lastSongelement.findElement(By.xpath(".//span[@class='yt-core-attributed-string yt-core-attributed-string--white-space-pre-wrap']")).getText();
                        System.out.println("The name of the last visible song is "+songName);
                        WebElement songCount = lastSongelement.findElement(By.xpath(".//div[@class='yt-badge-shape__text']"));
                        String songStr = songCount.getText();
                        songStr = songStr.replaceAll("[^0-9]", "");
                        int songNum = Integer.parseInt(songStr);
                        SoftAssert softAssert = new SoftAssert();
                        softAssert.assertTrue(songNum<=50);
                        System.out.println("The number of the last visible song count is "+songNum);



                } catch (Exception e) {
                        System.out.println(e.getMessage());
                }

        }

        @Test(description = "")
        public void testCase04() {
                driver.get("https://www.youtube.com/");
                waitForPageToLoad();
                try {
                        wait.until(ExpectedConditions
                                        .elementToBeClickable(By.xpath("//a[@title='News']"))).click();
                        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                                        "(//span[contains(@class, 'ytd-rich-shelf-renderer') and contains(text(), 'Latest news posts')]/../following::ytd-post-renderer[@class='style-scope ytd-rich-item-renderer'])")));

                        List<WebElement> parentlatestNewspost = driver.findElements(By.xpath(
                                        "(//span[contains(@class, 'ytd-rich-shelf-renderer') and contains(text(), 'Latest news posts')]/../following::ytd-post-renderer[@class='style-scope ytd-rich-item-renderer'])"));

                        int sum = 0;

                        for (int i = 0; i < 3; i++) {
                                WebElement element = parentlatestNewspost.get(i);
                                String  titleElement = element.findElement(By.xpath(".//span[@class='style-scope ytd-post-renderer']")).getText();
                               String Bodyelement = element.findElement(By.xpath(".//div[@id='post-text']")).getText();
                                WebElement likeElement = element
                                                .findElement(By.xpath(".//span[@id='vote-count-middle']"));
                                String likesStr = likeElement.getText();
                                int likes = Integer.parseInt(likesStr);
                                sum = sum + likes;
                                // String newText = element.getText();
                                System.out.println("The title is :"+titleElement+"and the body is :"+Bodyelement);

                        }
                        System.out.println("The sum of first 3 are : " + sum);
                } catch (Exception e) {
                        System.out.println("Error getting sum of first 3 likes and the title :" + e.getMessage());
                }
        }

        @AfterTest
        public void endTest() {
                driver.quit();

        }
}
