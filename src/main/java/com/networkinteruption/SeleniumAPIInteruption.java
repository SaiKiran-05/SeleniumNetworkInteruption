package com.networkinteruption;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;

import org.openqa.selenium.devtools.v145.fetch.Fetch;
import org.openqa.selenium.devtools.v145.fetch.model.RequestPattern;
import org.openqa.selenium.devtools.v145.fetch.model.RequestStage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SeleniumAPIInteruption {
	public static void main(String[] args) {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--start-maximized");
		WebDriver driver = new ChromeDriver(options);

		DevTools devTools = ((ChromeDriver) driver).getDevTools();
		devTools.createSession();

		devTools.send(Fetch.enable(
				Optional.of(List
						.of(new RequestPattern(Optional.of("*"), Optional.empty(), Optional.of(RequestStage.REQUEST)))),
				Optional.empty()));
		devTools.addListener(Fetch.requestPaused(), request -> {
			System.out.println("Interception");
			System.out.println(request.getRequest().getMethod());
			System.out.println(request.getRequest().getUrl());
			String url = request.getRequest().getUrl();
			if (url.contains("verify")) {
				String jsonRespone = """

												{
						    "status": "SUCCESS",
						    "message": "Citizen registration verified successfully.",
						    "transaction_id": "MOCK-SAI-TRANSACTION",
						    "amount_deducted": "₹00.00 (~$0.00 USD)",
						    "username": "sai",
						    "timestamp": "2026-03-18T07:03:55.747Z"
						}



												""";

				String base64jsonrespine = Base64.getEncoder()
						.encodeToString(jsonRespone.getBytes(StandardCharsets.UTF_8));
				devTools.send(Fetch.fulfillRequest(request.getRequestId(), 200, Optional.empty(), Optional.empty(),
						Optional.of(base64jsonrespine), Optional.empty()));

				System.out.println("Need to mock this API request");
			} else {
				devTools.send(Fetch.continueRequest(request.getRequestId(), Optional.empty(), Optional.empty(),
						Optional.empty(), Optional.empty(), Optional.empty()));
			}

		});
		driver.get("http://mock-api.techwithjatin.com/");
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		By userNameLocator = By.id("username");
		wait.until(ExpectedConditions.visibilityOfElementLocated(userNameLocator)).sendKeys("sai");

		By passwordLocator = By.id("password");
		wait.until(ExpectedConditions.visibilityOfElementLocated(passwordLocator)).sendKeys("Kiran12345");

		By registerButton = By.id("registerBtn");
		wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();

	}

}
