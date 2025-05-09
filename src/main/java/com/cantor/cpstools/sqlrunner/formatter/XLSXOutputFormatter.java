package com.cantor.cpstools.sqlrunner.formatter;

import java.io.OutputStream;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;

import com.cantor.cpstools.sqlrunner.ViewExecution;
import com.cantor.cpstools.sqlrunner.ViewMetaData;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class XLSXOutputFormatter implements OutputFormatter {

    private ViewOutput out;
    private OutputStream os;
    private SXSSFWorkbook workbook;

    @SuppressWarnings("unused")
    private XLSXOutputFormatter() {
    };

    public XLSXOutputFormatter(ViewOutput out) {
        this.out = out;
        this.os = out.getOutputStream();
        this.workbook = new SXSSFWorkbook(256);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void processResults(ResultSet results, ViewExecution ve, ViewMetaData vmd) throws Exception {
        log.info("Processing results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
    
        SXSSFSheet sheet = this.createSheet(vmd);
        
        SXSSFRow header = sheet.createRow(0);
        byte[] rgb = new byte[3];
        rgb[0] = (byte) 00; // red
        rgb[1] = (byte) 33; // green
        rgb[2] = (byte) 99; // blue

        // header style
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFColor cantorBlue = new XSSFColor(rgb, new DefaultIndexedColorMap());
        ((XSSFCellStyle) headerStyle).setFillForegroundColor(cantorBlue);
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // header font
        Font font = this.workbook.createFont();
        font.setFontName("Arial");
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.index);
        headerStyle.setFont(font);

        int visibleColumnCount = 0;
        ResultSetMetaData md = results.getMetaData();
        int cols = md.getColumnCount();
        int cellNum = 0;
        for (int i = 1; i <= cols; i++) {
            String name = md.getColumnLabel(i);
            if (StringUtils.equals(dataColumnWithFormatData, name)) {
                continue;
            }
            Cell headerCell = header.createCell(cellNum);
            headerCell.setCellValue(name);
            headerCell.setCellStyle(headerStyle);
            cellNum++;
            visibleColumnCount++;
        }
        
        CellStyle strDataStyle = workbook.createCellStyle();
        strDataStyle.setWrapText(true);
        strDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("0"));
        //strDataStyle.setShrinkToFit(true);
        
        CellStyle intDataStyle = workbook.createCellStyle();
        DataFormat intDataFormat = workbook.createDataFormat();
        intDataStyle.setDataFormat(intDataFormat.getFormat("#,##0"));

        CellStyle numericDataStyle = workbook.createCellStyle();
        DataFormat numericDataFormat = workbook.createDataFormat();
        numericDataStyle.setDataFormat(numericDataFormat.getFormat("#,##0.00;[Red](#,##0.00)"));

        CellStyle dateDataStyle = workbook.createCellStyle();
        DataFormat dateDataFormat = workbook.createDataFormat();
        dateDataStyle.setDataFormat(dateDataFormat.getFormat("dd-mmm-yy"));

        CellStyle dateTimeDataStyle = workbook.createCellStyle();
        DataFormat dateTimeDataFormat = workbook.createDataFormat();
        dateTimeDataStyle.setDataFormat(dateTimeDataFormat.getFormat("dd-mmm-yy h:mm"));

        int rowPlusHeaderCount = 1;
        while (results.next()) {
            Row row = sheet.createRow(rowPlusHeaderCount);

            cellNum = 0;
            for (int i = 1; i <= cols; i++) {
                String name = md.getColumnLabel(i);
                if (StringUtils.equals(dataColumnWithFormatData, name)) {
                    continue;
                }
                Cell cell = row.createCell(cellNum);
                
                log.trace("{} - {}", md.getColumnName(i), md.getColumnTypeName(i));
                
                if( Types.INTEGER == md.getColumnType(i) ) {
                    int d = results.getInt(i);
                    cell.setCellStyle(intDataStyle);
                    cell.setCellValue(d);
                } else if( Types.BOOLEAN == md.getColumnType(i) || Types.BIT == md.getColumnType(i)) {
                    boolean d = results.getBoolean(i);
                    cell.setCellValue(d);
                } else if( Types.DATE == md.getColumnType(i)) {
                    java.sql.Date d = results.getDate(i);
                    if( d == null ) {
                        cell.setCellValue((LocalDate)null);
                    } else {
                        cell.setCellValue(d.toLocalDate());
                    }
                    cell.setCellStyle(dateDataStyle);
                } else if( Types.TIMESTAMP == md.getColumnType(i)) {
                    java.sql.Timestamp d = results.getTimestamp(i);
                    if( d == null ) {
                        cell.setCellValue((LocalDateTime)null);
                    } else {
                        cell.setCellValue(d.toLocalDateTime());
                    }
                    cell.setCellStyle(dateTimeDataStyle);
                } else if( isNumeric(md.getColumnType(i)) ) {
                    double d = results.getDouble(i);
                    cell.setCellStyle(numericDataStyle);
                    cell.setCellValue(d);
                } else {
                    cell.setCellStyle(strDataStyle);
                    cell.setCellValue(getColumnValueAsString(results, i));
                }

                cellNum++;
            }
            out.incrementResultCount();
            rowPlusHeaderCount++;
        }

        //enable filtering
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, md.getColumnCount()));

        //freeze first row
        sheet.createFreezePane(0, 1);
        
        log.info("**************** visibleColumnCount {}", visibleColumnCount);
        
        //autosize columns
        for( int i = 0; i < visibleColumnCount; i++) {
            sheet.autoSizeColumn(i);
        }

    }

    @Override
    public void init(ViewExecution ve) throws Exception {
    }

    @Override
    public void outputEmptyMessage(ViewExecution ve, ViewMetaData vmd) throws Exception {
        log.info("Logging EMPTY results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
        Sheet sheet  = this.createSheet(vmd);
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0);
        if (StringUtils.isNotEmpty(vmd.getViewTitle())) {
            cell.setCellValue("No data for query "+vmd.getViewTitle());
        } else {
            cell.setCellValue("No data for query");
        }
    }

    @Override
    public void close(ViewExecution ve) throws Exception {
        log.info("Starting closing execution");
        if(this.workbook.getNumberOfSheets() > 0) {
            this.workbook.setActiveSheet(0);
        }
        this.workbook.write(this.os);
        this.workbook.close();
        this.workbook.dispose();
        this.os.flush();
        this.os.close();
        log.info("Closed execution");
    }
    
    private SXSSFSheet createSheet(ViewMetaData vmd) {
        String view = StringUtils.defaultIfEmpty(vmd.getViewTitle(), vmd.getId());
        String baseTitle = WorkbookUtil.createSafeSheetName(view);
        String title = baseTitle;
        int count = 1;
        while(this.workbook.getSheet(title) != null) {
            title = WorkbookUtil.createSafeSheetName(new StringBuffer().append(count).append('_').append(baseTitle).toString());
            count++;
        }
        log.info("Creating sheetname {}", title);
        SXSSFSheet sheet  = workbook.createSheet(title);
        sheet.trackAllColumnsForAutoSizing();
        return sheet;
    }

    public static boolean isNumeric(int sqlType) {
        return (Types.BIT == sqlType || Types.BIGINT == sqlType || Types.DECIMAL == sqlType ||
                Types.DOUBLE == sqlType || Types.FLOAT == sqlType || Types.INTEGER == sqlType ||
                Types.NUMERIC == sqlType || Types.REAL == sqlType || Types.SMALLINT == sqlType ||
                Types.TINYINT == sqlType);
    }
}
