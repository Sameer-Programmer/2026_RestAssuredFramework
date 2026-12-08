package api.utilities;

import org.testng.annotations.DataProvider;

import java.io.IOException;

public class DataProviders {

    @DataProvider(name = "Data")
    public String[][] getAllData() throws IOException {

        String path = System.getProperty("user.dir") + "/TestData/API_Automation_TestData.xlsx";
        ExcelUtility xlUtil = new ExcelUtility(path);

        int totalRows = xlUtil.getRowCount("Sheet1");
        int totalCols = xlUtil.getCellCount("Sheet1", 1);

        String[][] apidata = new String[totalRows][totalCols];
        for (int i = 1; i <= totalRows; i++) {
            for (int j = 0; j < totalCols; j++) {
                apidata[i - 1][j] = xlUtil.getCellData("Sheet1", i, j);

            }
        }

        return apidata;
    }
    @DataProvider(name="UserNames")
    public String[] getUserNames() throws IOException {

        String path = System.getProperty("user.dir") + "/TestData/API_Automation_TestData.xlsx";
        ExcelUtility xlUtil = new ExcelUtility(path);

        int rownum = xlUtil.getRowCount("Sheet1");

        String apidata[] = new String[rownum];

        for (int i = 1; i <= rownum; i++) {
            apidata[i - 1] = xlUtil.getCellData("Sheet1", i, 1);
        }

        return apidata;
    }


    @DataProvider(name = "PetData", parallel = true)
    public Object[][] getPetData() throws IOException {

        String path = System.getProperty("user.dir")
                + "/TestData/API_Automation_TestData.xlsx";

        ExcelUtility excel = new ExcelUtility(path);

        String sheetName = "PetData";

        int rowCount = excel.getRowCount(sheetName);
        int cellCount = excel.getCellCount(sheetName, 0);

        Object[][] data = new Object[rowCount][cellCount];

        for (int i = 1; i <= rowCount; i++) {

            for (int j = 0; j < cellCount; j++) {

                data[i - 1][j] =
                        excel.getCellData(sheetName, i, j);
            }
        }

        return data;
    }
    //We wrote parallel = true because we want TestNG
    // to execute multiple Pet test-data rows simultaneously instead of executing them one after another.

    @DataProvider(name = "StoreOrderData")
    public Object[][] getStoreOrderData() throws IOException {

        String path = System.getProperty("user.dir")
                + "/TestData/API_Automation_TestData.xlsx";

        ExcelUtility excel = new ExcelUtility(path);
        String sheetName = "StoreOrderData";
        int rowCount = excel.getRowCount(sheetName);
        Object[][] data = new Object[rowCount][4];

        for (int i = 1; i <= rowCount; i++) {
            for (int j = 0; j < 4; j++) {
                data[i - 1][j] = excel.getCellData(sheetName, i, j + 1);
            }
        }

        return data;
    }

    @DataProvider(name = "StoreOrderByPetData", parallel = true)
    public Object[][] getStoreOrderDataByPet() throws IOException {

        String path = System.getProperty("user.dir")
                + "/TestData/API_Automation_TestData.xlsx";
        ExcelUtility excel = new ExcelUtility(path);
        int petRowCount = excel.getRowCount("PetData");
        int orderRowCount = excel.getRowCount("StoreOrderData");
        Object[][] data = new Object[petRowCount * orderRowCount][5];

        int dataRow = 0;
        for (int petRow = 1; petRow <= petRowCount; petRow++) {
            String caseId = excel.getCellData("PetData", petRow, 0);
            for (int orderRow = 1; orderRow <= orderRowCount; orderRow++) {
                data[dataRow][0] = caseId;
                for (int column = 1; column < 5; column++) {
                    data[dataRow][column] =
                            excel.getCellData("StoreOrderData", orderRow, column);
                }
                dataRow++;
            }
        }

        return data;
    }

}