package org.example;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URL;
import java.time.Duration;

public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("***** DEFINITELY NEW BUILD *****");
        UiAutomator2Options options = new UiAutomator2Options();

        options.setPlatformName("Android");
        options.setDeviceName("emulator-5554");
        options.setAppPackage("com.google.android.calculator");
        options.setAppActivity("com.android.calculator2.Calculator");

        // 🔥 stability
        options.setNoReset(true);
        options.setAutoGrantPermissions(true);
        options.setNewCommandTimeout(Duration.ofSeconds(300));

        AndroidDriver driver =
                new AndroidDriver(new URL("http://127.0.0.1:4723"), options);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        Thread.sleep(3000);

        // ================= TEST CASES =================

        runTest(driver, wait, "10", "+", "3", "999"); // ❌ should FAIL
        runTest(driver, wait, "5", "*", "2", "10");   // ✅ pass
        runTest(driver, wait, "20", "-", "4", "16");  // ✅ pass
        runTest(driver, wait, "8", "/", "2", "4");    // ✅ pass

        System.out.println("\n✅ All tests executed.");
        System.out.println("Calculator will stay open. Press Ctrl+C to stop.");

        while (true) {
            Thread.sleep(1000);
        }
    }

    // =====================================================
    // 🔥 REUSABLE TEST METHOD
    // =====================================================
    public static void runTest(AndroidDriver driver,
                               WebDriverWait wait,
                               String num1,
                               String operator,
                               String num2,
                               String expected) throws Exception {

        System.out.println("\n========== NEW TEST ==========");
        System.out.println("Operation: " + num1 + " " + operator + " " + num2);

        // 🧹 STRONG CLEAR
        clearCalculator(driver, wait);
        ensureCleanDisplay(driver);

        // 🔢 Perform calculation
        pressNumber(driver, wait, num1);
        pressOperator(driver, wait, operator);
        pressNumber(driver, wait, num2);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("com.google.android.calculator:id/eq"))).click();

        Thread.sleep(1200);

        String actual = getResult(driver);

        // 🔍 Debug raw value
        System.out.println("Raw actual: [" + actual + "]");

        // ✅ Clean numbers
        String actualClean = actual.replaceAll("[^0-9.\\-]", "").trim();
        String expectedClean = expected.replaceAll("[^0-9.\\-]", "").trim();

        System.out.println("Expected: " + expectedClean);
        System.out.println("Actual: " + actualClean);

        boolean passed = false;

        try {
            double actualVal = Double.parseDouble(actualClean);
            double expectedVal = Double.parseDouble(expectedClean);

            double tolerance = 0.0001;
            passed = Math.abs(actualVal - expectedVal) < tolerance;

        } catch (Exception e) {
            System.out.println("⚠️ Could not parse numbers");
        }

        // ✅ Final result
        if (passed) {
            System.out.println("✅ TEST PASSED");
        } else {
            System.out.println("❌ TEST FAILED");
        }

        System.out.println("================================");
    }

    // =====================================================
    // 🔢 PRESS NUMBER (multi-digit safe)
    // =====================================================
    public static void pressNumber(AndroidDriver driver,
                                   WebDriverWait wait,
                                   String number) throws Exception {

        for (char ch : number.toCharArray()) {

            String digitId = "com.google.android.calculator:id/digit_" + ch;

            WebElement digitBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id(digitId)));

            digitBtn.click();
            Thread.sleep(150);
        }
    }

    // =====================================================
    // ➕ PRESS OPERATOR
    // =====================================================
    public static void pressOperator(AndroidDriver driver,
                                     WebDriverWait wait,
                                     String operator) {

        String opId;

        switch (operator) {
            case "+":
                opId = "com.google.android.calculator:id/op_add";
                break;
            case "-":
                opId = "com.google.android.calculator:id/op_sub";
                break;
            case "*":
                opId = "com.google.android.calculator:id/op_mul";
                break;
            case "/":
                opId = "com.google.android.calculator:id/op_div";
                break;
            default:
                throw new RuntimeException("Unsupported operator: " + operator);
        }

        wait.until(ExpectedConditions.elementToBeClickable(By.id(opId))).click();
    }

    // =====================================================
    // 📊 GET RESULT
    // =====================================================
    public static String getResult(AndroidDriver driver) {
        try {
            return driver.findElement(
                    By.id("com.google.android.calculator:id/result_final"))
                    .getText();
        } catch (Exception e) {
            return "Result not found";
        }
    }

    // =====================================================
    // 🧹 STRONG CLEAR (VERY IMPORTANT)
    // =====================================================
    public static void clearCalculator(AndroidDriver driver,
                                       WebDriverWait wait) {

        By clrBtn = By.id("com.google.android.calculator:id/clr");

        try {
            for (int i = 0; i < 5; i++) {
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(clrBtn)).click();
                    Thread.sleep(200);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {
        }
    }

    // =====================================================
    // 🔍 DEBUG DISPLAY
    // =====================================================
    public static void ensureCleanDisplay(AndroidDriver driver) {
        try {
            String text = driver.findElement(
                    By.id("com.google.android.calculator:id/result_final"))
                    .getText();

            System.out.println("Display before test: " + text);
        } catch (Exception ignored) {
        }
    }
}