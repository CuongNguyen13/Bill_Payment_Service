package test;

/**
 * Main Test Suite - Using Java Core (No JUnit)
 * Runs all unit tests in sequence and provides consolidated summary
 */
public class AllTestsCore {
    
    private static int totalTests = 0;
    private static int totalPassed = 0;
    private static int totalFailed = 0;
    
    /**
     * Run all test suites
     */
    public static void runAllTestSuites() {
               
        // Run Account Tests
        runAccountTests();
        
        // Run Bill Tests
        runBillTests();
        
        // Run Bill Service Tests
        runBillServiceTests();
        
        // Run User Service Tests
        runUserServiceTests();
        
        // Print final summary
        printFinalSummary();
    }
    
    /**
     * Run Account Tests
     */
    private static void runAccountTests() {
        AccountTestCore accountTest = new AccountTestCore();
        accountTest.runAllTests();
        collectMetrics();
    }
    
    /**
     * Run Bill Tests
     */
    private static void runBillTests() {
        BillTestCore billTest = new BillTestCore();
        billTest.runAllTests();
        collectMetrics();
    }
    
    /**
     * Run Bill Service Tests
     */
    private static void runBillServiceTests() {
        Bill_serviceTestCore billServiceTest = new Bill_serviceTestCore();
        billServiceTest.runAllTests();
        collectMetrics();
    }
    
    /**
     * Run User Service Tests
     */
    private static void runUserServiceTests() {
        User_serviceTestCore userServiceTest = new User_serviceTestCore();
        userServiceTest.runAllTests();
        collectMetrics();
    }
    
    /**
     * Collect metrics from framework
     */
    private static void collectMetrics() {
        totalTests += CoreTestFramework.getTotalTests();
        totalPassed += CoreTestFramework.getPassedTests();
        totalFailed += CoreTestFramework.getFailedTests();
    }
    
    /**
     * Print final summary of all tests
     */
    private static void printFinalSummary() {
    System.out.println("Total Tests Run:  " + String.format("%-39s", totalTests) + " ");
        System.out.println("Tests Passed:     " + String.format("%-39s", totalPassed) + " ");
        System.out.println("Tests Failed:     " + String.format("%-39s", totalFailed) + " ");
        
        int successPercentage = totalTests > 0 ? (totalPassed * 100 / totalTests) : 0;
        System.out.println("Success Rate:     " + String.format("%-38s", successPercentage + "%") + " ");
                
        if (totalFailed == 0) {
            System.out.println("  Status: " + String.format("%-50s", " ALL TESTS PASSED") + " ");
        } else {
            System.out.println("  Status: " + String.format("%-50s", " SOME TESTS FAILED") + " ");
        }
   
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        try {
            runAllTestSuites();
        } catch (Exception e) {
            System.err.println("Error running tests: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
