    package api.utilities;

    import org.apache.poi.ss.usermodel.DataFormatter;
    import org.apache.poi.xssf.usermodel.XSSFCell;
    import org.apache.poi.xssf.usermodel.XSSFRow;
    import org.apache.poi.xssf.usermodel.XSSFSheet;
    import org.apache.poi.xssf.usermodel.XSSFWorkbook;

    import java.io.FileInputStream;
    import java.io.IOException;

    public class ExcelUtility {

        private String path;
        private FileInputStream fi;
        private XSSFWorkbook wb;
        private XSSFSheet ws;
        private XSSFRow row;
        private XSSFCell cell;

        // Constructor
        public ExcelUtility(String path) {
            this.path = path;
        }

        // Get Total Number of Rows
        public int getRowCount(String sheetName) throws IOException {
            fi = new FileInputStream(path);
            wb = new XSSFWorkbook(fi);
            ws = wb.getSheet(sheetName);
            int rowCount = ws.getLastRowNum();
            wb.close();
            fi.close();
            return rowCount;
        }

        // Get Total Number of Cells in a Row
        public int getCellCount(String sheetName, int rowNum) throws IOException {
            fi = new FileInputStream(path);
            wb = new XSSFWorkbook(fi);
            ws = wb.getSheet(sheetName);
            row = ws.getRow(rowNum);
            int cellCount = row.getLastCellNum();
            wb.close();
            fi.close();
            return cellCount;
        }

        // Read Cell Data
        public String getCellData(String sheetName, int rowNum, int colNum) throws IOException {

            fi = new FileInputStream(path);
            wb = new XSSFWorkbook(fi);
            ws = wb.getSheet(sheetName);
            row = ws.getRow(rowNum);
            cell = row.getCell(colNum);
            DataFormatter formatter = new DataFormatter();
            String data;
            try {
                data = formatter.formatCellValue(cell);
            } catch (Exception e) {
                data = "";
            }
            wb.close();
            fi.close();
            return data;
        }

    }