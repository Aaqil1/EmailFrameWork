package com.cantor.cpstools.sqlrunner.formatter;

import java.io.OutputStream;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.cantor.cpstools.sqlrunner.ViewExecution;
import com.cantor.cpstools.sqlrunner.ViewMetaData;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class XLSXOutputFormatter implements OutputFormatter {

    private ViewOutput out;
    private OutputStream os;
    private Workbook workbook;
    private Sheet sheet;

    @SuppressWarnings("unused")
    private XLSXOutputFormatter() {
    };

    public XLSXOutputFormatter(ViewOutput out) {
        this.out = out;
        this.os = out.getOutputStream();
        this.workbook = new XSSFWorkbook();
        this.sheet = workbook.createSheet("Report");
    }

    @Override
    public void processResults(ResultSet results, ViewExecution ve, ViewMetaData vmd) throws Exception {
        log.info("Processing results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());

        Row header = sheet.createRow(0);

        // header style
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFColor cantorBlue = new XSSFColor(new java.awt.Color(00,33,99));
        ((XSSFCellStyle) headerStyle).setFillForegroundColor(cantorBlue);
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // header font
        XSSFFont font = ((XSSFWorkbook) workbook).createFont();
        font.setFontName("Arial");
        font.setBold(true);
        font.setColor(new XSSFColor(new java.awt.Color(255,255,255)));//white
        headerStyle.setFont(font);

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
        }

        CellStyle strDataStyle = workbook.createCellStyle();
        strDataStyle.setWrapText(true);
        strDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("0"));
        
//        CellStyle intDataStyle = workbook.createCellStyle();
//        intDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("1"));
//
//        CellStyle numericDataStyle = workbook.createCellStyle();
//        numericDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("4"));
//
//        CellStyle dateDataStyle = workbook.createCellStyle();
//        dateDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("0xf"));
//
//        CellStyle dateTimeDataStyle = workbook.createCellStyle();
//        dateTimeDataStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat("0x16"));

        
        int rowNum = 1;
        while (results.next()) {
            Row row = sheet.createRow(rowNum);

            cellNum = 0;
            for (int i = 1; i <= cols; i++) {
                String name = md.getColumnLabel(i);
                
                
                if (StringUtils.equals(dataColumnWithFormatData, name)) {
                    continue;
                }
                Cell cell = row.createCell(cellNum);
                
// dont have time for this crap
//                if( Types.INTEGER == md.getColumnType(i) ) {
//                    int d = results.getInt(i);
//                    cell.setCellValue(d);
//                    cell.setCellStyle(intDataStyle);
//                } else if( JdbcUtils.isNumeric(md.getColumnType(i)) ) {
//                    double d = results.getDouble(i);
//                    cell.setCellValue(d);
//                    cell.setCellStyle(numericDataStyle);
//                } else if( Types.DATE == md.getColumnType(i)) {
//                    java.sql.Date d = results.getDate(i);
//                    if( d == null ) {
//                        cell.setCellValue((LocalDate)null);
//                    } else {
//                        cell.setCellValue(d.toLocalDate());
//                    }
//                    cell.setCellStyle(dateDataStyle);
//                } else if( Types.TIMESTAMP == md.getColumnType(i)) {
//                    java.sql.Timestamp d = results.getTimestamp(i);
//                    if( d == null ) {
//                        cell.setCellValue((LocalDateTime)null);
//                    } else {
//                        cell.setCellValue(d.toLocalDateTime());
//                    }
//                    cell.setCellStyle(dateTimeDataStyle);
//                } else if( Types.BOOLEAN == md.getColumnType(i)) {
//                    boolean d = results.getBoolean(i);
//                    cell.setCellValue(d);
//                } else {
                    cell.setCellValue(getColumnValueAsString(results, i));
                    cell.setCellStyle(strDataStyle);
//                }

                cellNum++;
            }
            out.incrementResultCount();
            rowNum++;
        }

        cols = md.getColumnCount();
        for( int i = 0; i < cols; i++) {
            sheet.autoSizeColumn(i);
        }
        
        workbook.write(this.os);
        this.os.flush();
        //workbook.close();
    }

    @Override
    public void init(ViewExecution ve) throws Exception {
    }

    @Override
    public void outputEmptyMessage(ViewExecution ve, ViewMetaData vmd) throws Exception {
        log.info("Logging EMPTY results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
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
        this.os.flush();
        this.os.close();
    }

}
