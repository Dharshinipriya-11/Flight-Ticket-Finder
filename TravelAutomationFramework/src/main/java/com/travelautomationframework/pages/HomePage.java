package com.travelautomationframework.pages;

import com.travelautomationframework.utils.ConfigReader;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
    private static final By[] SOURCE_TRIGGERS = new By[] {
        By.cssSelector("button[data-testid='search-controls-origin-input']"),
        By.cssSelector("button[aria-label*='From']"),
        By.cssSelector("button[id*='origin']")
    };
    private static final By[] DESTINATION_TRIGGERS = new By[] {
        By.cssSelector("button[data-testid='search-controls-destination-input']"),
        By.cssSelector("button[aria-label*='To']"),
        By.cssSelector("button[id*='destination']")
    };
    private static final By[] SOURCE_INPUTS = new By[] {
        By.cssSelector("input[data-testid='search-controls-origin-input']"),
        By.cssSelector("input[id*='origin']"),
        By.cssSelector("input[type='search'][aria-label*='From']"),
        By.cssSelector("input[aria-label*='Flight origin']"),
        By.cssSelector("input[placeholder*='From']")
    };
    private static final By[] DESTINATION_INPUTS = new By[] {
        By.cssSelector("input[data-testid='search-controls-destination-input']"),
        By.cssSelector("input[id*='destination']"),
        By.cssSelector("input[type='search'][aria-label*='To']"),
        By.cssSelector("input[aria-label*='Flight destination']"),
        By.cssSelector("input[placeholder*='To']")
    };
    private static final By[] SUGGESTION_LOCATORS = new By[] {
        By.cssSelector("ul[role='listbox'] li"),
        By.cssSelector("div[data-testid*='autosuggest']"),
        By.cssSelector("div[class*='AirportSelector'] li"),
        By.cssSelector("div[role='option']"),
        By.cssSelector("button[role='option']")
    };
    private static final By[] DISMISSABLE_POPUPS = new By[] {
        By.id("onetrust-accept-btn-handler"),
        By.cssSelector("button#acceptCookieButton"),
        By.cssSelector("button[data-testid='cookie-policy-accept']"),
        By.cssSelector("button[aria-label*='Accept all']"),
        By.cssSelector("button[data-testid='search-controls-location-dialog-close-button']")
    };
    private static final By DEPARTURE_DATE_INPUT = By.cssSelector("button[data-testid='depart-button'], input[aria-label*='Depart']");
    private static final By DONE_DATE_BUTTON = By.cssSelector("button[data-testid='apply-date-button'],button[type='button'][aria-label='Done']");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit'], button[data-testid='search-controls-search-button']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        int waitSeconds = ConfigReader.getInt("explicit.wait", 20);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
    }

    private void enterAndSelect(String text, By[] triggers, By[] inputLocators) {
        try {
            dismissPopupsIfPresent();
            WebElement input = focusInput(triggers, inputLocators);
            clearInput(input);
            input.sendKeys(text);
            if (!selectSuggestion(text, 0)) {
                input.sendKeys(Keys.ARROW_DOWN);
                input.sendKeys(Keys.ENTER);
            }
        } catch (TimeoutException ex) {
            throw new RuntimeException("Failed to select " + text + " from auto-suggest", ex);
        }
    }

    public void enterSource(String source) {
        enterAndSelect(source, SOURCE_TRIGGERS, SOURCE_INPUTS);
    }

    public void enterDestination(String destination) {
        enterAndSelect(destination, DESTINATION_TRIGGERS, DESTINATION_INPUTS);
    }

    public void selectDateNextMonth(int specificDay) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(DEPARTURE_DATE_INPUT)).click();
            LocalDate nextMonth = LocalDate.now().plusMonths(1);
            int day = specificDay > 0 ? specificDay : Math.min(15, nextMonth.lengthOfMonth());
            LocalDate target = LocalDate.of(nextMonth.getYear(), nextMonth.getMonth(), Math.min(day, nextMonth.lengthOfMonth()));

            String[] selectors = new String[] {
                String.format("//button[contains(@aria-label, '%s')]", target.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy"))),
                String.format("//button[contains(., '%d') and contains(@aria-label, '%s')]", target.getDayOfMonth(), target.getMonth().name()),
                String.format("//div[contains(@class,'Day') and .//p[text()='%d']]", target.getDayOfMonth()),
                String.format("//button[contains(., '%d')]", target.getDayOfMonth())
            };

            boolean clicked = false;
            for (String selector : selectors) {
                try {
                    WebElement element = driver.findElement(By.xpath(selector));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
                    element.click();
                    clicked = true;
                    break;
                } catch (Exception ignored) {
                }
            }

            if (!clicked) {
                List<WebElement> fallback = driver.findElements(By.xpath("//button[.//p and contains(., '" + target.getDayOfMonth() + "')]"));
                if (!fallback.isEmpty()) {
                    fallback.get(0).click();
                }
            }

            try {
                WebElement done = wait.until(ExpectedConditions.elementToBeClickable(DONE_DATE_BUTTON));
                done.click();
            } catch (Exception ignored) {
            }
        } catch (Exception ex) {
            throw new RuntimeException("Failed to select next month date", ex);
        }
    }

    public ResultsPage clickSearch() {
        try {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BUTTON));
            button.click();
        } catch (Exception ex) {
            try {
                driver.findElement(By.cssSelector("form")).submit();
            } catch (Exception submitEx) {
                throw new RuntimeException("Failed to click Search", ex);
            }
        }
        return new ResultsPage(driver);
    }

    private void dismissPopupsIfPresent() {
        for (By locator : DISMISSABLE_POPUPS) {
            List<WebElement> elements = driver.findElements(locator);
            if (elements.isEmpty()) {
                continue;
            }
            for (WebElement element : elements) {
                if (!element.isDisplayed()) {
                    continue;
                }
                try {
                    element.click();
                    wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
                    return;
                } catch (Exception ignored) {
                }
            }
        }
    }

    private WebElement focusInput(By[] triggers, By[] inputs) {
        for (By trigger : triggers) {
            if (trigger == null) {
                continue;
            }
            try {
                WebElement triggerElement = wait.until(ExpectedConditions.elementToBeClickable(trigger));
                triggerElement.click();
                break;
            } catch (TimeoutException ignored) {
            }
        }

        TimeoutException lastException = null;
        for (By locator : inputs) {
            if (locator == null) {
                continue;
            }
            try {
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
                scrollIntoView(element);
                element.click();
                if ("button".equalsIgnoreCase(element.getTagName())) {
                    continue;
                }
                return element;
            } catch (TimeoutException ex) {
                lastException = ex;
            }
        }
        if (lastException != null) {
            throw lastException;
        }
        throw new TimeoutException("Input field not found");
    }

    private void clearInput(WebElement input) {
        try {
            input.clear();
        } catch (Exception ignored) {
        }
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.DELETE);
    }

    private boolean selectSuggestion(String text, int attempt) {
        if (attempt > 2) {
            return false;
        }
        List<WebElement> suggestions = waitForSuggestions();
        if (suggestions.isEmpty()) {
            return false;
        }
        String normalised = text.toLowerCase();
        for (WebElement suggestion : suggestions) {
            try {
                String content = suggestion.getText();
                if (content != null && content.toLowerCase().contains(normalised)) {
                    scrollIntoView(suggestion);
                    suggestion.click();
                    return true;
                }
                String ariaLabel = suggestion.getAttribute("aria-label");
                if (ariaLabel != null && ariaLabel.toLowerCase().contains(normalised)) {
                    scrollIntoView(suggestion);
                    suggestion.click();
                    return true;
                }
            } catch (StaleElementReferenceException stale) {
                return selectSuggestion(text, attempt + 1);
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private List<WebElement> waitForSuggestions() {
        for (By locator : SUGGESTION_LOCATORS) {
            try {
                List<WebElement> elements = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
                if (elements != null && !elements.isEmpty()) {
                    return elements;
                }
            } catch (TimeoutException ignored) {
            }
        }
        return Collections.emptyList();
    }

    private void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        } catch (Exception ignored) {
        }
    }
}
