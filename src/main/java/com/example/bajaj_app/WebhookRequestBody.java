package com.example.bajaj_app;

public class WebhookRequestBody {

	private String name;
	private String regNo;
	private String email;

	// Constructors, getters, aur setters banayein
	public WebhookRequestBody(String name, String regNo, String email) {
		this.name = name;
		this.regNo = regNo;
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public String getRegNo() {
		return regNo;
	}

	public String getEmail() {
		return email;
	}
}