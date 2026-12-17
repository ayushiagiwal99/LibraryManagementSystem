package com.org.libraryManagement.entity;

import com.org.libraryManagement.constants.Constants;
import com.org.libraryManagement.utils.IdGenerator;
import com.org.libraryManagement.utils.InputValidator;

import java.util.Objects;

public class Branch {
    private final String branchId;
    private String name;
    private String address;

    public Branch(String name, String address) {
        this.name = InputValidator.requireNonBlank(name, "name");
        this.address = InputValidator.requireNonBlank(address, "address");
        this.branchId = IdGenerator.getInstance().nextId(Constants.BRANCH_PREFIX);
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireNonBlank(name, "name");
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = InputValidator.requireNonBlank(address, "address");
    }

    @Override
    public String toString() {
        return "Branch{" +
                "branchId='" + branchId + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}