package tests;

import com.travelautomationframework.base.BaseTest;
import com.travelautomationframework.pages.HomePage;
import com.travelautomationframework.pages.ResultsPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class FlightSearchTest extends BaseTest {

    @DataProvider(name = "tripData")
    public Object[][] tripData() {
        return new Object[][] {
            {"Bengaluru", "Chennai", -1}
        };
    }

    @Test(dataProvider = "tripData")
    public void searchAndPrintCheapest(String source, String destination, int dayOfMonth) {
        HomePage homePage = new HomePage(driver);
        homePage.enterSource(source);
        homePage.enterDestination(destination);
        homePage.selectDateNextMonth(dayOfMonth);
        ResultsPage resultsPage = homePage.clickSearch();
        resultsPage.sortByCheapest();
        resultsPage.printCheapestTwo();
    }
}
