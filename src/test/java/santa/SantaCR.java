package santa;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class SantaCR {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        // Initialize wait once here for all tests to use
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test(priority = 1)
    public void Login() {
        try {
            driver.get("https://santa-chat-dev.santabrowser.com/");
            driver.manage().addCookie(new Cookie("clid", "3d538fdd3af99d9"));
            driver.findElement(By.xpath("//button[@class='sc-gLaqbQ gesuzr']")).click();

            System.out.println(" Login Successful!");

        } catch (Exception e) {
            System.out.println(" Login Failed: " + e.getMessage());
            Assert.fail("Login Failed: " + e.getMessage());
        }
    }
    @Test(priority = 2, dependsOnMethods = "Login")
    public void chat() {

        // STEP 1: Wait until element is visible
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h3[normalize-space()='qwertyR1']")));

        // STEP 2: Check if element is already in the viewport
        Boolean isInView = (Boolean) ((JavascriptExecutor) driver)
                .executeScript(
                        "var rect = arguments[0].getBoundingClientRect();" +
                                "return (rect.top >= 0 && rect.bottom <= window.innerHeight);",
                        element);

        // STEP 3: Only scroll if element is NOT in view
        if (!isInView) {
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView(true);", element);

            // Small pause to let scroll animation finish before clicking
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Sleep interrupted: " + e.getMessage());
            }
        }

        // STEP 4: Wait until element is clickable before clicking
        wait.until(ExpectedConditions.elementToBeClickable(element));

        // STEP 5: Click the chat room
        element.click();

        System.out.println("Clicked on chat room: qwertyR1");
    }

    @Test(priority = 3, dependsOnMethods = "chat")
    public void msg() {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//textarea[@placeholder='Write your message ...']")));

        element.sendKeys("hey this is automated!!");
        driver.findElement(By.xpath("//img[@alt='Send']")).click();
    }

    @Test(priority = 4, dependsOnMethods = "msg")
    public void uploadFile() {
        // STEP 1: Click the attachment/file button to reveal the file input
        // (Update this XPath to match your chatroom's attach icon)
        WebElement attachBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//img[@alt='Attachment'] | //input[@type='file']/..//button | //label[@for='fileInput']")));
        attachBtn.click();

        //  Locate the hidden file input element
        WebElement fileInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//input[@type='file']")));

        // STEP 3: Make the input visible if it's hidden (common in chat apps)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].style.display='block';" +
                        "arguments[0].style.visibility='visible';" +
                        "arguments[0].style.opacity='1';",
                fileInput);

        // STEP 4: Send the absolute file path (update path to your file)
        String filePath = System.getProperty("user.dir") + "/testdata/sample.jpg";
        fileInput.sendKeys(filePath);

        // STEP 5: Wait for file preview to appear in the chat input area
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'preview') or contains(@class,'attachment')]")));

        // STEP 6: Click send
        driver.findElement(By.xpath("//img[@alt='Send']")).click();

        // STEP 7: Verify file appears in chat
        WebElement uploadedFile = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'message')]//img | //div[contains(@class,'message')]//a[contains(@href,'.jpg')]")));

        System.out.println("File uploaded and visible in chat: " + uploadedFile.isDisplayed());
    }

    @Test(priority = 5, dependsOnMethods = "chat")
    public void createroom() {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//button[@title='Chat options']")));
        element.click();

        driver.findElement(By.xpath("//div[text()='Create New Room']")).click();
        driver.findElement(By.xpath("//input[@id='roomName']")).sendKeys("automated1");
        driver.findElement(By.xpath("//button[@type='submit']")).click();
    }

    // Always quit driver after all tests finish
    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
