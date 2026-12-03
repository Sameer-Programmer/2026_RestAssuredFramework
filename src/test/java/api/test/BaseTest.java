package api.test;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;

public class BaseTest {

    @BeforeClass
    public void setup() {

        System.out.println("Test execution started");
    }

    @AfterClass
    public void tearDown() {

        System.out.println("Test execution completed");
    }
}
