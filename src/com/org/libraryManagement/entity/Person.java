package com.org.libraryManagement.entity;

import com.org.libraryManagement.utils.IdGenerator;
import com.org.libraryManagement.utils.InputValidator;

public abstract class Person {
    private String id;
    private String prefix;
    private String name;
    private String mobileNo;
    private String emailAddress;

    public Person(String prefix, String name, String mobileNo, String emailAddress) {
        this.prefix = prefix;
        this.name = InputValidator.requireNonBlank(name, "name");
        this.mobileNo = InputValidator.requireNonBlank(mobileNo, "mobie no.");
        this.emailAddress = InputValidator.requireNonBlank(emailAddress, "email address");

        this.id = IdGenerator.getInstance().nextId(prefix);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }
}
