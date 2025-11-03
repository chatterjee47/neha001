package ca.bc.gov.ecc.ccof.extentreport;

import java.util.Objects;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.Status;

import ca.bc.gov.ecc.ccof.base.BaseTest;

public class TestListener extends BaseTest implements ITestListener {

	private static String getTestMethodName(ITestResult iTestResult) {
		return iTestResult.getMethod().getConstructorOrMethod().getName();
	}

	@Override
	public void onStart(ITestContext iTestContext) {
		logger.info("I am in onStart method " + iTestContext.getName());
	}

	@Override
	public void onFinish(ITestContext iTestContext) {
		logger.info("I am in onFinish method " + iTestContext.getName());
		ExtentManager.extentReports.flush();
	}

	@Override
	public void onTestStart(ITestResult iTestResult) {
		logger.info(getTestMethodName(iTestResult) + " test is starting.");
	}

	@Override
	public void onTestSuccess(ITestResult iTestResult) {
		logger.info(getTestMethodName(iTestResult) + " test is succeed.");
		// ExtentReports logger operation for passed tests.
		try {
			com.aventstack.extentreports.ExtentTest extentTest = ExtentTestManager.getTest();
			if (extentTest != null) {
				extentTest.log(Status.PASS, "Test passed");
			} else {
				logger.warn("ExtentTest is null in onTestSuccess for: " + getTestMethodName(iTestResult));
			}
		} catch (Throwable t) {
			logger.error("Error logging test success for: " + getTestMethodName(iTestResult), t);
		}
	}

	@Override
	public void onTestFailure(ITestResult iTestResult) {
		logger.info(getTestMethodName(iTestResult) + " test is failed.");
		try {
			// Get the current Extent test safely
			com.aventstack.extentreports.ExtentTest extentTest = ExtentTestManager.getTest();
			if (extentTest == null) {
				logger.warn("ExtentTest is null for failed test: " + getTestMethodName(iTestResult));
				return;
			}

			String base64Screenshot = null;
			try {
				if (this.driver != null && this.driver instanceof TakesScreenshot) {
					base64Screenshot = "data:image/png;base64," + ((TakesScreenshot) this.driver)
						.getScreenshotAs(OutputType.BASE64);
				} else {
					logger.warn("WebDriver is null or does not support screenshots for test: "
						+ getTestMethodName(iTestResult));
				}
			} catch (Exception e) {
				logger.error("Failed to capture screenshot for test: " + getTestMethodName(iTestResult), e);
			}

			if (base64Screenshot != null) {
				extentTest.log(Status.FAIL, "Test Failed",
					extentTest.addScreenCaptureFromBase64String(base64Screenshot).getModel().getMedia().get(0));
			} else {
				extentTest.log(Status.FAIL, "Test Failed (no screenshot available)");
			}
		} catch (Throwable t) {
			// Catch Throwable to prevent the listener from crashing the forked JVM.
			logger.error("Unexpected error in onTestFailure listener for test: " + getTestMethodName(iTestResult), t);
		}
	}

	@Override
	public void onTestSkipped(ITestResult iTestResult) {
		logger.info(getTestMethodName(iTestResult) + " test is skipped.");
		// ExtentReports log operation for skipped tests.
		try {
			com.aventstack.extentreports.ExtentTest extentTest = ExtentTestManager.getTest();
			if (extentTest != null) {
				extentTest.log(Status.SKIP, "Test Skipped");
			} else {
				logger.warn("ExtentTest is null in onTestSkipped for: " + getTestMethodName(iTestResult));
			}
		} catch (Throwable t) {
			logger.error("Error logging test skipped for: " + getTestMethodName(iTestResult), t);
		}
	}

	@Override
	public void onTestFailedButWithinSuccessPercentage(ITestResult iTestResult) {
		logger.info("Test failed but it is in defined success ratio " + getTestMethodName(iTestResult));
	}
}