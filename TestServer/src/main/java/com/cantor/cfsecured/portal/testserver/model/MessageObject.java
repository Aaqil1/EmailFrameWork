package com.cantor.cfsecured.portal.testserver.model;

// following object is used to echoback the content
public class MessageObject {

	private String content;

	//CONSTRUCTOR
	public MessageObject() {
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	@Override
	public String toString() {
		return "MessageObject [content=" + content + "]";
	}

}
