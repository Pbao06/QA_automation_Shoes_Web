package com.example.page.admin;

import com.example.models.Order;
import com.example.page.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

import org.openqa.selenium.By;

public class OrderAdminPage extends BasePage {

    // => so we got -> 3 type to checking at Order admin page
    // => check search NAME -> AND STATUS -> ORDER
    // => check change status -> HIGH PRIORTY
    // => check smoke match information -> between -> Order detail and Order table
    private By selectStatus = By.cssSelector("select[data-testid='orders-status-filter']");
    private By statusActual = By.xpath("//span[@data-testid='admin-order-status-badge']");
    private By selectDetailStatus = By.cssSelector("select[data-testid='admin-order-status-select']");

    private By orderRows = By.xpath("//tr[contains(@data-testid,'order-row')]");

    public OrderAdminPage(WebDriver driver) {
        super(driver);
    }

    public boolean filterStatus(String name) {
        waitForVisible(selectStatus).click();
        String option = "//option[translate(@value, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']";
        String optionXpath = String.format(option, name.toLowerCase());
        waitForVisible(By.xpath(optionXpath)).click();

        String expect = "//span[contains(@data-testid,'order-status') and translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']";
        String actual = String.format(expect, name.toLowerCase());
        try {
            waitForVisible(By.xpath(actual));
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public int findOrderById(int num) {

        List<WebElement> rows = driver.findElements(orderRows);
        for (WebElement row : rows) {
            String actualId = row.findElement(
                    By.xpath(".//p[contains(@data-testid,'order-number')]")).getText().trim();
            int chunksId = Integer.parseInt(actualId.substring(actualId.lastIndexOf('-') + 1));
            if (chunksId == num) {
                String testId = row.getAttribute("data-testid");
                return Integer.parseInt(
                        testId.substring(testId.lastIndexOf('-') + 1));
            }
        }
        return -1;
    }

    public boolean changeStatus(int num, String nameStatus) {
        int id = findOrderById(num);
        String address = "//a[@data-testid='view-order-button" + id + "']";
        System.out.print(address);
        String view = "a[data-testid='view-order-button" + id + "']";
        waitForVisible(By.cssSelector(view)).click();
        waitForVisible(By.cssSelector("h1[data-testid='admin-order-number']")); // wait until any -> element -> in //
                                                                                // detail order page show up
        String previousName = waitForVisible(statusActual).getText().trim();
        waitForVisible(selectDetailStatus).click();
        String option = "//option[ translate(@value, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']";
        By optionElement = By.xpath(String.format(option, nameStatus.toLowerCase()));
        waitForVisible(optionElement).click();
        waitForVisible(By.cssSelector("button[data-testid='admin-order-status-update-button']")).click();
        if (previousName.equalsIgnoreCase("shipped") || previousName.equalsIgnoreCase("cancelled")) {
            // if previousName is shipped or cancelled -> after edit have to return bug ->
            // correct business
            if (!nameStatus.equalsIgnoreCase("shipped") && !nameStatus.equalsIgnoreCase("cancelled")) {

                waitForVisible(By.xpath("//p[contains(text(),'Failed to update order status.')]"));
                return true;
            }
        } else {
            String afterEditName = waitForVisible(statusActual).getText().trim(); // get text cannot go with by ( it
                                                                                  // have to go
            if (afterEditName.equalsIgnoreCase(nameStatus)) {
                return true;
            }
        }
        // and compare it with our name
        return false;
    }

}
