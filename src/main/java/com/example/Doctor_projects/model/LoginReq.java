package com.example.Doctor_projects.model;

public class LoginReq {
	private String phoneNumber;
	private String idWork;
	public LoginReq(){}
	public LoginReq(String phoneNumber, String idWork) {
		super();
		this.phoneNumber = phoneNumber;
		this.idWork = idWork;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getIdWork() {
		return idWork;
	}
	public void setIdWork(String idWork) {
		this.idWork = idWork;
	}
	
	
}
