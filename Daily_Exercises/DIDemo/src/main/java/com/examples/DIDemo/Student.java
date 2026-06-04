package com.examples.DIDemo;

public class Student {
	
	
  private String id;
  private String name;
  private Address address;


  public Student(String id, String name, Address address) {
      this.id = id;
      this.name = name;
      this.address = address;
  }

  public Student() {
  }



  public void show() {
      System.out.println("ID: " + id);
      System.out.println("Name: " + name);
      address.show();
  }

}











