package com.kikop3.demo.model;

public class PhoneData {
    private String name;
    private String address;

    public PhoneData(String name, String address) {
        this.name = name;
        this.address = address;
    }

    // poi-tl 靠反射 getter 取值，必须有
    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }
}
