package ui.page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ResumePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By fullNameInput = By.id("fullName");
    private final By emailInput = By.id("email");
    private final By experienceInput = By.id("experience");
    private final By createButton = By.xpath("//button[text()='Создать']");
    private final By message = By.id("message");

    public ResumePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    public void open() {
        driver.get("http://localhost:8080/resume-storage/");
    }

    public void createResume(String name, String email, int experience) {
        driver.findElement(fullNameInput).sendKeys(name);
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(experienceInput).sendKeys(String.valueOf(experience));
        driver.findElement(createButton).click();
    }

    public String getMessage() {
        // ждём, пока сообщение станет видимым
        WebElement messageElement =
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(message)
                );

        return messageElement.getText();
    }
}
