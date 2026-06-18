package reusableComponents;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;



/**
 * Utility class to handle Excel file operations such as reading and writing data.
 * Provides methods to read/write single cells, fetch numeric or string data,
 * and retrieve multiple cells data in a 2D Object array.
 * <p>
 * This class uses Apache POI library to manipulate Excel files (.xls and .xlsx).
 * </p>
 * 
 * @author Debasish
 * @version 1.0
 */
public class ExcelFileUtility {

   // private static final Logger logger = LogManager.getLogger(ExcelFileUtility.class);
    static String className = ExcelFileUtility.class.getName();
   // private static final Logger errorLogger = LogManager.getLogger(IpathConstant.error); // For ERROR logs

    static FileInputStream fis;
    static Workbook wb;
    static Sheet sh;
    static FileOutputStream fos;
    String cellValue;

    /**
     * Writes data into a specified cell of an Excel sheet.
     *
     * @param filepath  The full path to the Excel file.
     * @param sheetname The sheet name to write data into.
     * @param rowNo     The zero-based row number where data should be written.
     * @param cellNo    The zero-based cell number in the row.
     * @param cellvalue The string value to write into the cell.
     */
    public void writeDataIntoExcel(String filepath, String sheetname, int rowNo, int cellNo, String cellvalue) {
        try {
            fis = new FileInputStream(filepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + " FileNotFoundException occurred while reading excel file path:", e);
        }
        try {
            wb = WorkbookFactory.create(fis);
        } catch (EncryptedDocumentException e) {
        	BaseTest.getErrorLogger().error(className + " Failed to create workbook instance", e);
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception occurred while reading excel file path:", e);
        }
        sh = wb.getSheet(sheetname);
        sh.createRow(rowNo).createCell(cellNo).setCellValue(cellvalue);
        try {
            fos = new FileOutputStream(filepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + " FileNotFoundException occurred while reading excel file path:", e);
        }
        try {
            wb.write(fos);
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception occurred while reading excel file path:", e);
        }
    }

    /**
     * Fetches data (both numeric and string) from the specified cell in an Excel sheet.
     *
     * @param excelFilePath The full path to the Excel file.
     * @param sh            The sheet name from which to fetch data.
     * @param rowIndex      The zero-based row index of the desired cell.
     * @param cellIndex     The zero-based cell index in the row.
     * @return The cell data as a String.
     */
    public String fetchExcelData(String excelFilePath, String sh, int rowIndex, int cellIndex) {
        try {
            fis = new FileInputStream(excelFilePath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + " FileNotFoundException occurred while reading excel file path:", e);
        }
        try {
            wb = WorkbookFactory.create(fis);
        } catch (EncryptedDocumentException e) {
        	BaseTest.getErrorLogger().error(className + " Failed to create workbook instance", e);
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception occurred while reading excel file path:", e);
        }
        Cell cell = wb.getSheet(sh).getRow(rowIndex).getCell(cellIndex);
        if (cell.getCellType() == CellType.STRING) {
            cellValue = cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            double cellV = cell.getNumericCellValue();
            cellValue = String.format("%.0f", cellV);
        }
        return cellValue;
    }

    /**
     * Retrieves data from an Excel sheet cell, converting all cell types into String format.
     *
     * @param filepath  The full path to the Excel file.
     * @param sh        The sheet name to read data from.
     * @param rowIndex  The zero-based row index of the cell.
     * @param cellIndex The zero-based cell index in the row.
     * @return The formatted cell value as a String.
     */
    public String getExcelData(String filepath, String sh, int rowIndex, int cellIndex) {
        try {
            fis = new FileInputStream(filepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + " FileNotFoundException occurred while reading excel file path:", e);
        }
        try {
            wb = WorkbookFactory.create(fis);
        } catch (EncryptedDocumentException | IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception and Document exception occurred while creating workbook:", e);
        }
        DataFormatter df = new DataFormatter();
        String value = df.formatCellValue(wb.getSheet(sh).getRow(rowIndex).getCell(cellIndex));
        return value;
    }

    /**
     * Retrieves numeric data from an Excel cell as a String.
     * Useful for reading large numbers (more than 10 digits) without scientific notation.
     *
     * @param filepath  The full path to the Excel file.
     * @param sh        The sheet name to read from.
     * @param rowIndex  The zero-based row index.
     * @param cellIndex The zero-based cell index.
     * @param size      The maximum length of the numeric string expected.
     * @return The numeric cell value formatted as a String.
     */
    public String getNumericCellData(String filepath, String sh, int rowIndex, int cellIndex, int size) {
        try (FileInputStream fis = new FileInputStream(filepath);
             HSSFWorkbook workbook = new HSSFWorkbook(fis)) {

            HSSFSheet sheet = workbook.getSheet(sh);
            Row row = sheet.getRow(rowIndex);
            Cell cell = row.getCell(cellIndex);

            if (cell.getCellType() == CellType.NUMERIC) {
                double numericCellValue = cell.getNumericCellValue();
                cellValue = String.format("%.0f", numericCellValue);
                if (cellValue.length() <= size) {
                    // Optional: logic for handling numbers within size limit
                } else {
                    // Optional: logic for numbers exceeding size limit
                }
            }
        } catch (IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception occurred while reading excel file path:", e);
        }
        return cellValue;
    }
    
    /**
     * Writes a string value to the next available row in the specified Excel sheet and column (cell number).
     * <p>
     * This method appends the given data (`dataName`) to the specified sheet in an existing Excel file.
     * It assumes that the Excel file and sheet already exist. It writes the data to the next empty row
     * in the specified column (cellNo).
     * </p>
     *
     * @param sheetName     the name of the sheet in the Excel file where the data will be written
     * @param Excelfilepath the full path to the existing Excel (.xlsx) file
     * @param dataName      the actual data (e.g., category name) to be written into the cell
     * @param cellNo        the column index (starting from 0) where the data should be written in the new row
     *
     * @implNote The method uses Apache POI to handle Excel file operations. It uses the BaseTest logger
     *           for logging success and error information. Make sure the Excel file exists, and the sheet
     *           name is valid before calling this method.
     *
     * @throws None — any I/O or runtime exceptions are caught and logged using the error logger.
     */
    
    public  void writeDataToNextRow(String sheetName, String Excelfilepath,String dataName,int cellNo) {
    	//XSSFWorkbook wb = null;
    	//FileInputStream fis = null;
       // FileOutputStream fos = null;

        try {
            fis = new FileInputStream(Excelfilepath);
            wb = WorkbookFactory.create(fis);
            Sheet sheet = wb.getSheet(sheetName);

            if (sheet == null) {
                BaseTest.getErrorLogger().error("Sheet \"" + sheetName + "\" not found in Excel file.");
                return;
            }

            int lastRowNum = sheet.getLastRowNum();
            Row newRow = sheet.createRow(lastRowNum + 1);
            newRow.createCell(cellNo).setCellValue(dataName);

            fos = new FileOutputStream(Excelfilepath);
            wb.write(fos);
            BaseTest.getErrorLogger().info("Category name \"" + dataName + "\" written successfully to Excel at row: " + (lastRowNum + 1));

        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Error while writing category to Excel: " + e.getMessage(), e);
        } finally {
            try {
                if (wb != null) wb.close();
                if (fis != null) fis.close();
                if (fos != null) fos.close();
            } catch (IOException e) {
            	BaseTest.getErrorLogger().error("Error while closing Excel file streams: " + e.getMessage(), e);
            }
        }
    }
    
    
    /**
     * Reads and returns the string value from the last non-empty row in the specified Excel sheet and cell.
     * <p>
     * This method is typically used to fetch the most recently written value (e.g., a category name)
     * from a specific column in an Excel sheet. It assumes the Excel file and the specified sheet already exist.
     * The method reads the value from the given column index (`cellNumber`) of the last populated row.
     * </p>
     *
     * @param sheetName     the name of the sheet in the Excel file to read from
     * @param excelFilepath the full path to the existing Excel (.xlsx) file
     * @param cellNumber    the column index (starting from 0) in which the data is expected to be present
     * @return the string value from the specified cell in the last row, or {@code null} if not found or if any error occurs
     *
     * @implNote Uses Apache POI to read Excel files. Logs error messages if the file, sheet,
     *           or cell is not found or accessible. Also logs the successfully read value.
     *
     * @throws None — all exceptions are caught and logged internally using {@code BaseTest.getErrorLogger()}.
     */
    
    public  String readLastData(String sheetName,String excelFilepath,int cellNumber) {
    	//XSSFWorkbook wb = null;
    	//FileInputStream fis = null;
       

        String lastRecord = null;

        try {
            fis = new FileInputStream(excelFilepath);
            wb = WorkbookFactory.create(fis);
            Sheet sheet = wb.getSheet(sheetName);

            if (sheet == null || sheet.getLastRowNum() < 0) {
            	BaseTest.getErrorLogger().error("Sheet \"" + sheetName + "\" is empty or does not exist.");
                return null;
            }

            int lastRowNum = sheet.getLastRowNum();
            Row row = sheet.getRow(lastRowNum);
            Cell cell = row.getCell(cellNumber);

            if (cell != null) {
            	lastRecord = cell.getStringCellValue();
                BaseTest.getLogger(ExcelFileUtility.class).info("Last category read from Excel: " + lastRecord);
            } else {
            	BaseTest.getErrorLogger().warn("No category value found in the last row.");
            }

        } catch (Exception e) {
        	BaseTest.getErrorLogger().error("Error while reading category from Excel: " + e.getMessage(), e);
        } finally {
            try {
                if (wb != null) wb.close();
                if (fis != null) fis.close();
            } catch (IOException e) {
            	BaseTest.getErrorLogger().error("Error while closing Excel file streams: " + e.getMessage(), e);
            }
        }

        return lastRecord;
    }

    
    
    
    

    /**
     * Reads all the data from an Excel sheet and returns it as a 2D Object array.
     * Numeric values are converted to String formatted numbers.
     *
     * @param filepath The full path to the Excel file.
     * @param sheet    The sheet name to read data from.
     * @return A 2D Object array containing all cell data from the sheet.
     */
    public Object[][] getMultipleCellData(String filepath, String sheet) {
        try {
            fis = new FileInputStream(filepath);
        } catch (FileNotFoundException e) {
        	BaseTest.getErrorLogger().error(className + " FileNotFoundException occurred while reading excel file path:", e);
        }
        try {
            wb = WorkbookFactory.create(fis);
        } catch (EncryptedDocumentException | IOException e) {
        	BaseTest.getErrorLogger().error(className + " IO Exception occurred while reading excel file path:", e);
        }

        sh = wb.getSheet(sheet);
        int rowcount = sh.getLastRowNum() + 1;
        int cellcount = sh.getRow(0).getLastCellNum();
        Object[][] data = new Object[rowcount][cellcount];
        for (int i = 0; i < rowcount; i++) {
            Row row = sh.getRow(i);
            for (int j = 0; j < cellcount; j++) {
                Cell cell = row.getCell(j);
                if (cell.getCellType() == CellType.NUMERIC) {
                    double value = cell.getNumericCellValue();
                    data[i][j] = String.format("%.0f", value);
                } else if (cell.getCellType() == CellType.STRING) {
                    data[i][j] = cell.getStringCellValue();
                }
            }
        }
        return data;
    }
    
    
    
    public static String fn_Get_Expected_Cell_Value_based_on_Execution_Status(String strExcelPathString,
			String strSheetName, String StrExecutionColumnHeader, String strExecutionStatus,
			String strColHeaderOfExpectedColumnValue) {

		String getValue = null;

		FileInputStream refExcel;
		try {
			refExcel = new FileInputStream(strExcelPathString);
			XSSFWorkbook refWB = new XSSFWorkbook(refExcel);
			XSSFSheet refSheet = refWB.getSheet(strSheetName);
			XSSFRow refRow = refSheet.getRow(0);

			for (int ColHeaderNum = 0; ColHeaderNum < refRow.getLastCellNum(); ColHeaderNum++) {
				String Colvalue;
				Colvalue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName, 0, ColHeaderNum);
				if (Colvalue.toLowerCase().trim().equals(StrExecutionColumnHeader.toLowerCase().trim())) {

					for (int RowNum = 0; RowNum < 100; RowNum++) {

						String RowCellvalue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName, RowNum,
								ColHeaderNum);

						if (RowCellvalue.toLowerCase().trim().equals(strExecutionStatus.toLowerCase().trim())) {

							for (int ColNumURL = 0; ColNumURL < refRow.getLastCellNum(); ColNumURL++) {
								String ColHeaderURL = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
										0, ColNumURL);

								if (ColHeaderURL.toLowerCase().trim()
										.equals(strColHeaderOfExpectedColumnValue.toLowerCase().trim())) {
									switch (strColHeaderOfExpectedColumnValue.toLowerCase().trim()) {
									case "url":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "username":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "password":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "organisationcode":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "accountid":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "subscriptioncode":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "installername":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "editfieldoldvalue":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---1-May-2018---Added by Moumita
									case "editfieldname":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "editedvalue":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "paymentmode":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "vouchertype":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "wallettype":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---4-May-2018---Added by Moumita
									case "startingrownumber":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;

									case "lastrownumber":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;

									case "rownumbernewcustomer":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumberexistingcustomer":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_bankaccountdetails":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_advancereceived":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_creditnote":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_voucherdetails":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumberadvancereceiveddetails":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;

									case "rownumber_sotype":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;

									case "pricelist":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_modifiedprice":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_taxgroup":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_discountrule":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---8-May-2018---Added by Moumita
									case "startingrownumber_paymentmode":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "lastrownumber_paymentmode":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_discount_invoice":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_discount_item":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "rownumber_tax_item":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---10-May-2018---Added by Moumita
									case "rownumber_tax_invoice":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---11-May-2018---Added by Moumita
									case "lastrownumber_exchange":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									// ---16-May-2018---Added by Moumita
									case "startingrownumber_newproduct":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									case "lastrownumber_newproduct":
										getValue = ExcelFileUtility.fnGetExcelCellValue(strExcelPathString, strSheetName,
												RowNum, ColNumURL);
										break;
									}
									break;
								}
							}
							break;
						}
					}
					break;
				}
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return getValue;
	}
    
    public static String fnGetExcelCellValue(String StrExcelPath, String StrSheetName, int intRowindex, int intCellindex) {
        String CellValue = null;
        try (FileInputStream fis = new FileInputStream(StrExcelPath);
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = workbook.getSheet(StrSheetName);
            Row row = sheet.getRow(intRowindex);
            if (row != null) {
                Cell cell = row.getCell(intCellindex);
                if (cell != null) {
                    if (cell.getCellType() == CellType.STRING) {
                        CellValue = cell.getStringCellValue();
                    } else if (cell.getCellType() == CellType.NUMERIC) {
                        CellValue = NumberToTextConverter.toText(cell.getNumericCellValue());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return CellValue;
    }
}
