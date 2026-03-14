package test;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

/**
 * Test Suite for Bill Payment Service
 * Run this class to execute all unit tests at once
 */
@RunWith(Suite.class)
@SuiteClasses({
	BillTest.class,
	AccountTest.class,
	Bill_serviceTest.class,
	User_serviceTest.class
})
public class AllTests {
	// This class remains empty, it is used only as a holder for the above annotations
}
