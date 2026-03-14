package test;

/**
 * Simple Unit Test Framework using Java Core
 * No external dependencies - Pure Java assertions and test utilities
 */
public class CoreTestFramework {
    
    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;
    
    /**
     * Assert that two objects are equal
     */
    public static void assertEquals(Object expected, Object actual) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError(
                String.format("Expected: %s, but got: %s", expected, actual)
            );
        }
    }
    
    /**
     * Assert that a value is true
     */
    public static void assertTrue(boolean condition) {
        if (condition) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError("Expected true but got false");
        }
    }
    
    /**
     * Assert that a value is false
     */
    public static void assertFalse(boolean condition) {
        if (!condition) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError("Expected false but got true");
        }
    }
    
    /**
     * Assert that an object is null
     */
    public static void assertNull(Object obj) {
        if (obj == null) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError("Expected null but got: " + obj);
        }
    }
    
    /**
     * Assert that an object is not null
     */
    public static void assertNotNull(Object obj) {
        if (obj != null) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError("Expected non-null value");
        }
    }
    
    /**
     * Assert that a numeric value is greater than expected
     */
    public static void assertGreaterThan(int expected, int actual) {
        if (actual > expected) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError(
                String.format("Expected %d to be greater than %d", actual, expected)
            );
        }
    }
    
    /**
     * Assert that a numeric value is less than expected
     */
    public static void assertLessThan(int expected, int actual) {
        if (actual < expected) {
            passedTests++;
        } else {
            failedTests++;
            throw new AssertionError(
                String.format("Expected %d to be less than %d", actual, expected)
            );
        }
    }
    
    /**
     * Run a test case and catch exceptions
     */
    public static void runTest(String testName, TestCase testCase) {
        totalTests++;
        try {
            testCase.run();
            System.out.println("✓ PASSED: " + testName);
        } catch (AssertionError e) {
            System.out.println("✗ FAILED: " + testName);
            System.out.println("  Reason: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ ERROR: " + testName);
            System.out.println("  Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Functional interface for test cases
     */
    @FunctionalInterface
    public interface TestCase {
        void run() throws Exception;
    }
    
    /**
     * Print test summary
     */
    public static void printTestSummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEST SUMMARY");
        System.out.println("=".repeat(60));
        System.out.println("Total Tests:  " + totalTests);
        System.out.println("Passed:       " + passedTests);
        System.out.println("Failed:       " + failedTests);
        System.out.println("Success Rate: " + (totalTests > 0 ? (passedTests * 100 / totalTests) + "%" : "N/A"));
        System.out.println("=".repeat(60));
    }
    
    /**
     * Reset test counters
     */
    public static void resetCounters() {
        totalTests = 0;
        passedTests = 0;
        failedTests = 0;
    }
    
    /**
     * Get total tests run
     */
    public static int getTotalTests() {
        return totalTests;
    }
    
    /**
     * Get passed tests count
     */
    public static int getPassedTests() {
        return passedTests;
    }
    
    /**
     * Get failed tests count
     */
    public static int getFailedTests() {
        return failedTests;
    }
}
