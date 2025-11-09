package com.travelautomationframework.pages;

import com.travelautomationframework.utils.ConfigReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ResultsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By SORT_DROPDOWN = By.cssSelector("button[aria-label*='Sort'], div[data-testid='sort-dropdown'] , button[aria-label='Sort']");
    private static final By SORT_CHEAPEST_OPTION = By.xpath("//button//*[contains(text(),'Cheapest')]/ancestor::button | //div[text()='Cheapest'] | //span[text()='Cheapest']");
    private static final By FLIGHT_CARDS = By.cssSelector("div[data-testid='result'] , div[class*='Itinerary'] , div[class*='day-list-item']");
    private static final By PRICE_LOCATOR = By.xpath(".//*[contains(@class,'price') or contains(@class,'Price') or contains(text(),'₹') or contains(text(),'INR')]");
    private static final By AIRLINE_LOCATOR = By.xpath(".//*[contains(@class,'airline') or contains(@class,'carrier') or contains(@class,'operated-by')]");
    private static final By TIME_LOCATOR = By.xpath(".//*[contains(@class,'time') or contains(@class,'departure') or contains(@class,'stops') or contains(@class,'duration')]");

    public ResultsPage(WebDriver driver) {
        this.driver = driver;
        int waitSeconds = ConfigReader.getInt("explicit.wait", 20);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
    }

    public void sortByCheapest() {
        try {
            try {
                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(SORT_DROPDOWN));
                dropdown.click();
            } catch (Exception ignored) {
            }

            WebElement cheapest = wait.until(ExpectedConditions.elementToBeClickable(SORT_CHEAPEST_OPTION));
            cheapest.click();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div[data-testid='loading'],div[class*='Loading']")));
            Thread.sleep(1000);
        } catch (Exception ignored) {
        }
    }

    public List<Map<String, Object>> getTopNFlights(int count) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(FLIGHT_CARDS));
        List<WebElement> cards = driver.findElements(FLIGHT_CARDS);
        List<Map<String, Object>> results = new ArrayList<>();

        for (WebElement card : cards) {
            try {
                String priceText = card.findElement(PRICE_LOCATOR).getText();
                Integer price = extractPrice(priceText);
                if (price == null) {
                    price = extractPrice(card.getText());
                }
                if (price == null) {
                    continue;
                }

                String airline = safeText(card, AIRLINE_LOCATOR);
                String times = safeText(card, TIME_LOCATOR);

                Map<String, Object> info = new HashMap<>();
                info.put("price", price);
                info.put("airline", airline);
                info.put("times", times);
                info.put("raw", priceText);
                results.add(info);
            } catch (StaleElementReferenceException ignored) {
            } catch (Exception ignored) {
            }
            if (results.size() >= 1000) {
                break;
            }
        }

        return results.stream()
            .sorted(Comparator.comparingInt(m -> (Integer) m.get("price")))
            .limit(count)
            .collect(Collectors.toList());
    }

    public void printCheapestTwo() {
        List<Map<String, Object>> flights = getTopNFlights(2);
        if (!flights.isEmpty()) {
            System.out.println("Cheapest: ₹" + flights.get(0).get("price") + " | airline: " + flights.get(0).get("airline"));
        } else {
            System.out.println("No flights found!");
        }
        if (flights.size() >= 2) {
            System.out.println("2nd Cheapest: ₹" + flights.get(1).get("price") + " | airline: " + flights.get(1).get("airline"));
        }
    }

    private Integer extractPrice(String text) {
        if (text == null) {
            return null;
        }
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String safeText(WebElement card, By locator) {
        try {
            return card.findElement(locator).getText();
        } catch (Exception ignored) {
            return "";
        }
    }
}
