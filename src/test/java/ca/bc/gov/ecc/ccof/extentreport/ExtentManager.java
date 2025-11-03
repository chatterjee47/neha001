package ca.bc.gov.ecc.ccof.extentreport;

import java.io.File;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {

	public static final ExtentReports extentReports = new ExtentReports();

	private ExtentManager() {
	}

	static {
		try {
			String outDir = System.getProperty("user.dir") + File.separator + "test-output" + File.separator + "extent-reports";
			File dir = new File(outDir);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			String reportPath = outDir + File.separator + "extent-report.html";
			ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath);
			reporter.config().setReportName("Extent Report");
			extentReports.attachReporter(reporter);
			extentReports.setSystemInfo("Project Name", "CCOF");
			extentReports.setSystemInfo("Author", "QA");
		} catch (Exception e) {
			// If reporter setup fails, log to stderr; do not throw to prevent test startup failures
			System.err.println("Failed to initialize ExtentReports reporter: " + e.getMessage());
		}
	}

	public static synchronized ExtentReports createExtentReports() {
		// kept for backward compatibility; the static initializer already configures extentReports
		return extentReports;
	}
}