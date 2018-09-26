package com.cantor.cpstools.sqlrunner.output;

import org.apache.commons.io.output.ByteArrayOutputStream;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class BasicViewOutput implements ViewOutput {
	
	private int resultCount;
	
	// consider dumping this to filesystem instead of in memory
	//
	// apache ByteArrayOutputStream is more memory efficient for 
	// constantly growing byte streams.
	private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	
	@Override
	public byte[] getViewData() {
		return getOutputStream().toByteArray();
	}

	@Override
	public void incrementResultCount() {
		setResultCount(getResultCount() + 1);
	}

}
