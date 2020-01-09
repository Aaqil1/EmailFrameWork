package com.cantor.cpstools.sqlrunner.output;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Data @Builder
@Slf4j
public class BasicViewOutput implements ViewOutput {
	
	private int resultCount;
	
	@Getter(AccessLevel.PRIVATE)
	@Setter(AccessLevel.PRIVATE)
	private File tmpOutputFile;
	
	// consider dumping this to filesystem instead of in memory
	//
	// apache ByteArrayOutputStream is more memory efficient for 
	// constantly growing byte streams.
	@Getter(lazy = true)
	private final OutputStream outputStream = openOutput();
	
	@Override
	public File getViewData() {
	    return this.tmpOutputFile;
	}

	@Override
	public void incrementResultCount() {
		setResultCount(getResultCount() + 1);
	}

	private OutputStream openOutput() {
	    try {
            this.tmpOutputFile = File.createTempFile("viewOut", null);
            this.tmpOutputFile.deleteOnExit();
            log.info("Temp file = {}", this.tmpOutputFile);
            return new FileOutputStream(this.tmpOutputFile);
	    } catch (IOException e) {
            throw new RuntimeException(e.toString(),e);
        }
	}
	
	
}
