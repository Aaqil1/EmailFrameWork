package com.cantor.cfsecured.portal.testserver.model;


// for Mapping and Getting name from front end
public class Person {

	private String name;

	public Person() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "Person [name=" + name + "]";
	}

}
