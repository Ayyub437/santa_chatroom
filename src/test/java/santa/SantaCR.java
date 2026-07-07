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

    // ===================== TEST DATA / CONFIG =====================
    // Centralizing all the values used across tests here so they only
    // need to be changed in one place if the app or test data changes.

    private static final String BASE_URL = "https://santa-chat-dev.santabrowser.com/";

    private static final String COOKIE_NAME = "clid";
    private static final String COOKIE_VALUE = "3d538fdd3af99d9";

    private static final String CHAT_ROOM_NAME = "Power Rangers";
    private static final String NEW_ROOM_NAME = "automated1";

    private static final String CHAT_MESSAGE = "hey this is automated!!";

    private static final String UPLOAD_FILE_RELATIVE_PATH = "/testdata/sample.jpg";

    private static final Duration DEFAULT_WAIT_TIMEOUT = Duration.ofSeconds(10);
    private static final long SCROLL_PAUSE_MS = 500;

    // ---- Locators (kept as constants so they aren't duplicated/hardcoded inline) ----
    private static final By LOGIN_BUTTON = By.xpath("//button[@class='sc-gLaqbQ gesuzr']");
    private static final By CHAT_ROOM_HEADER = By.xpath("//h3[normalize-space()='" + CHAT_ROOM_NAME + "']");
    private static final By MESSAGE_TEXTAREA = By.xpath("//textarea[@placeholder='Write your message...']");
    private static final By SEND_MESSAGE_BUTTON = By.xpath("//button[@class='sc-jXYsCF kphlvr']");

    private static final By ATTACH_BUTTON = By.xpath(
            "//img[@alt='Attachment'] | //input[@type='file']/..//button | //label[@for='fileInput']");
    private static final By FILE_INPUT = By.xpath("//input[@type='file']");
    private static final By ATTACHMENT_PREVIEW = By.xpath(
            "//div[contains(@class,'preview') or contains(@class,'attachment')]");
    private static final By SEND_ICON_BUTTON = By.xpath("//img[@alt='Send']");
    private static final By UPLOADED_FILE_IN_CHAT = By.xpath(
            "//div[contains(@class,'message')]//img | //div[contains(@class,'message')]//a[contains(@href,'.jpg')]");

    //private static final By CHAT_OPTIONS_BUTTON = By.xpath("//button[@title='Chat options']");
    private static final By CREATE_NEW_ROOM_OPTION = By.xpath("//button[text()='Create room']");
    private static final By ROOM_NAME_INPUT = By.xpath("//input[@id='roomName']");
    private static final By SUBMIT_BUTTON = By.xpath("//button[@type='submit']");

    // Tabs shown above the chat list: All / DM / Unreads / Starred / Archived
    private static final String[] FILTER_TABS = {"All", "DM", "Unreads", "Starred", "Archived"};
    // ================================================================

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        // Initialize wait once here for all tests to use
        wait = new WebDriverWait(driver, DEFAULT_WAIT_TIMEOUT);
    }

    @Test(priority = 1)
    public void Login() {
        try {
            driver.get(BASE_URL);
            driver.manage().addCookie(new Cookie(COOKIE_NAME, COOKIE_VALUE));
            driver.findElement(LOGIN_BUTTON).click();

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
                ExpectedConditions.visibilityOfElementLocated(CHAT_ROOM_HEADER));

        // STEP 2: Always scroll to the CENTER of the viewport (not the top).
        // Scrolling to the top can leave the element sitting directly under
        // a sticky/fixed header, which causes ElementClickInterceptedException
        // even though the element technically satisfies "in viewport" checks.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);

        // Small pause to let scroll animation finish before clicking
        try {
            Thread.sleep(SCROLL_PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Sleep interrupted: " + e.getMessage());
        }

        // STEP 3: Wait until element is clickable before clicking
        wait.until(ExpectedConditions.elementToBeClickable(element));

        // STEP 4: Click the chat room, falling back to a JS click if a
        // sticky header/overlay still intercepts the native click.
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            System.out.println("Native click intercepted, retrying with JS click.");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }

        System.out.println("Clicked on chat room: " + CHAT_ROOM_NAME);
    }

    @Test(priority = 3, dependsOnMethods = "chat")
    public void msg() {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(MESSAGE_TEXTAREA));

        element.sendKeys(CHAT_MESSAGE);
        driver.findElement(SEND_MESSAGE_BUTTON).click();
    }

    @Test(priority = 4, dependsOnMethods = "msg")
    public void uploadFile() {
        // STEP 1: Click the attachment/file button to reveal the file input
        WebElement attachBtn = wait.until(
                ExpectedConditions.elementToBeClickable(ATTACH_BUTTON));
        attachBtn.click();

        // STEP 2: Locate the hidden file input element
        WebElement fileInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(FILE_INPUT));

        // STEP 3: Make the input visible if it's hidden (common in chat apps)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].style.display='block';" +
                        "arguments[0].style.visibility='visible';" +
                        "arguments[0].style.opacity='1';",
                fileInput);

        // STEP 4: Send the absolute file path
        String filePath = System.getProperty("user.dir") + UPLOAD_FILE_RELATIVE_PATH;
        fileInput.sendKeys(filePath);

        // STEP 5: Wait for file preview to appear in the chat input area
        wait.until(ExpectedConditions.visibilityOfElementLocated(ATTACHMENT_PREVIEW));

        // STEP 6: Click send
        driver.findElement(SEND_ICON_BUTTON).click();

        // STEP 7: Verify file appears in chat
        WebElement uploadedFile = wait.until(
                ExpectedConditions.visibilityOfElementLocated(UPLOADED_FILE_IN_CHAT));

        System.out.println("File uploaded and visible in chat: " + uploadedFile.isDisplayed());
    }

    @Test(priority = 5, dependsOnMethods = "Login")
    public void checkFilterTabs() {
        for (String tabName : FILTER_TABS) {
            checkAndClickTab(tabName);
        }
    }

    /**
     * Clicks a filter tab (All/DM/Unreads/Starred/Archived) and prints its
     * count badge if present, e.g. "1 dm", "2 unreads", or "no starred"
     * if there is no badge/count for that tab.
     */
    private void checkAndClickTab(String tabName) {
        // Locate the tab by its visible label text (confirmed: e.g. //button[text()='DM'])
        By tabLocator = By.xpath("//button[text()='" + tabName + "']");

        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabLocator));

        // Look for a numeric badge inside the tab BEFORE clicking
        // (badge reflects the unclicked/unread state)
        String countText = null;
        for (WebElement child : tab.findElements(By.xpath(".//*"))) {
            String text = child.getText().trim();
            if (text.matches("\\d+")) {
                countText = text;
                break;
            }
        }

        if (countText != null) {
            System.out.println(countText + " " + tabName.toLowerCase());
        } else {
            System.out.println("no " + tabName.toLowerCase());
        }

        tab.click();
    }

    @Test(priority = 6, dependsOnMethods = {"Login", "chat", "msg", "checkFilterTabs"})
    public void createroom() {
        // Refresh the page first so the create-room flow starts from a clean state
        driver.navigate().refresh();
        wait.until(webDriver ->
                ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete"));

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(CREATE_NEW_ROOM_OPTION));
        element.click();

        // driver.findElement(CREATE_NEW_ROOM_OPTION).click();
        driver.findElement(ROOM_NAME_INPUT).click();
        driver.findElement(ROOM_NAME_INPUT).sendKeys(NEW_ROOM_NAME);
        driver.findElement(SUBMIT_BUTTON).click();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            // Refresh the page as the final step before closing the browser
            try {
                driver.navigate().refresh();
                // Optional: wait for the page to reload before quitting
                wait.until(webDriver ->
                        ((JavascriptExecutor) webDriver)
                                .executeScript("return document.readyState").equals("complete"));
            } catch (Exception e) {
                System.out.println("Refresh before teardown failed: " + e.getMessage());
            }

            driver.quit();
        }
    }
}