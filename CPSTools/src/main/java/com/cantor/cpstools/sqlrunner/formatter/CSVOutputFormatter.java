package com.cantor.cpstools.sqlrunner.formatter;

import java.io.OutputStreamWriter;
import java.io.Writer;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;

import com.cantor.cpstools.sqlrunner.ViewExecution;
import com.cantor.cpstools.sqlrunner.ViewMetaData;
import com.cantor.cpstools.sqlrunner.output.ViewOutput;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CSVOutputFormatter implements OutputFormatter {

	//private static final String DELIMITER = ",";
	private static final String LINEEND = "\n";

	private ViewOutput out;
	private Writer wOut;

	@SuppressWarnings("unused")
	private CSVOutputFormatter() {
	};

	public CSVOutputFormatter(ViewOutput out) {
		this.out = out;
		this.wOut = new OutputStreamWriter(out.getOutputStream());
	}

	// TODO use CSV FOrmatter package.

	@Override
	public void processResults(ResultSet results, ViewExecution ve, ViewMetaData vmd) throws Exception {
		log.info("Processing results for {}, {}, {}",vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
		
		
		List<String> header = new ArrayList<>();
		ResultSetMetaData md = results.getMetaData();
		int cols = md.getColumnCount();
		for (int i = 1; i <= cols; i++) {
			String name = md.getColumnLabel(i);
			if(StringUtils.equals(dataColumnWithFormatData, name)) {
				continue;
			}

			header.add(name);
		}
		
        @SuppressWarnings("resource")
		CSVPrinter csvPrinter = new CSVPrinter(wOut, CSVFormat.EXCEL.withHeader(header.toArray(new String[0])));
        
		while (results.next()) {
			List<Object> record = new ArrayList<>();
			for (int i = 1; i <= cols; i++) {
				String name = md.getColumnLabel(i);
				if(StringUtils.equals(dataColumnWithFormatData, name)) {
					continue;
				}
				//String value = getColumnValueAsString(results,i);
				
				record.add(getColumnValueAsString(results,i));
				//wOut.write(StringUtils.remove(StringUtils.stripToEmpty(value), DELIMITER));
				//wOut.write(DELIMITER);
			}
			csvPrinter.printRecord(record);
			out.incrementResultCount();
		}
		csvPrinter.println();
		csvPrinter.flush();
	}

	@Override
	public void init(ViewExecution ve) throws Exception {
	}

	@Override
	public void outputEmptyMessage(ViewExecution ve, ViewMetaData vmd) throws Exception {
		log.info("Logging EMPTY results for {}, {}, {}", vmd.getId(), vmd.getOutputFormat(), vmd.getOutputGrouping());
		wOut.write("No data for query ");
		if (StringUtils.isNotEmpty(vmd.getViewTitle())) {
			wOut.write(vmd.getViewTitle());
		}
		wOut.write(LINEEND);
	}

	@Override
	public void close(ViewExecution ve) throws Exception {
		wOut.flush();
		wOut.close();
	}

}
