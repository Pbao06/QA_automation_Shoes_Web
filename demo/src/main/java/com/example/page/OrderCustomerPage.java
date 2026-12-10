package com.example.page;

import com.example.utils.PriceUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class OrderCustomerPage extends BasePage {

    // ===== Locator templates (written ONCE) =====
    private static final String CARD =
            "//h2[starts-with(@data-testid,'order-number-') and normalize-space(.)='Order %s']"
          + "/ancestor::article[1]";

    private static final String NAME   = "//h3[starts-with(@data-testid,'order-item-name-')]";
    private static final String STATUS = "//p[starts-with(@data-testid,'order-status-')]";
    private static final String TOTAL  = "//p[starts-with(@data-testid,'order-total-')]";
    private static final String META   = "//*[starts-with(@data-testid,'order-item-meta-')]";
    private static final String TAB    = "button[data-testid='filter-%s']";

    // ===== Constants =====
    private static final String META_SEPARATOR = "·";
    private static final List<String> STATUS_TABS =
            List.of("pending", "processing", "shipped", "delivered", "cancelled");

    public OrderCustomerPage(WebDriver driver) {
        super(driver);
    }

    // ===== Locator helpers =====
    private By card(String code) {
        return By.xpath(String.format(CARD, code));
    }

    private By field(String code, String ending) {
        return By.xpath(String.format(CARD, code) + ending);
    }

    private By tab(String status) {
        return By.cssSelector(String.format(TAB, status));
    }

    private String text(String code, String ending) {
        return waitForVisible(field(code, ending)).getText().trim();
    }

    // ===== Read data =====
    public String getName(String code)   { return text(code, NAME); }
    public String getStatus(String code) { return text(code, STATUS); }

    public double getTotal(String code) {
       String xpath = String.format(CARD + "//p[starts-with(@data-testid,'order-total-')][2]", code);
       //System.out.println(xpath); // debug
       String text = waitForVisible(By.xpath(xpath)).getText();  // "$31.900"
       System.out.println("RAW: [" + text + "]");                // debug
        return PriceUtils.toNumber(text);
    }

    public String getSize(String code) {
        return metaPart(code, 0).replace("Size:", "").trim();
    }

    public int getQuantity(String code) {
        String text = metaPart(code, 1);               // "QTY: 2"
        return Integer.parseInt(text.replaceAll("\\D+", ""));
    }

    private String metaPart(String code, int index) {
        return text(code, META).split(META_SEPARATOR)[index];
    }

    // ===== Verify: the order appears ONLY in its own tab =====
    public boolean isOrderOnlyInTab(String code, String ownStatus) {
        for (String status : STATUS_TABS) {
            waitForVisible(tab(status)).click();

            if (status.equalsIgnoreCase(ownStatus)) {
                if (!isCardShown(code)) return false;   // must be here
            } else {
                if (isCardShown(code)) return false;    // must NOT be here
            }
        }
        return true;
    }

    private boolean isCardShown(String code) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(card(code)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
