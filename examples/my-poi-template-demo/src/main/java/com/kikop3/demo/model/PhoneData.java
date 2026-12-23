package com.kikop3.demo.model;

public class PhoneData {
    private String name;
    private String address;
    /**
     * 是否行合并
     */
    private boolean isMerge = false;

    public PhoneData(String name, String address, boolean isMerge) {
        this.name = name;
        this.address = address;
        this.isMerge = isMerge;
    }

    // poi-tl 靠反射 getter 取值，必须有
    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean getIsMerge() {
        return isMerge;
    }
}
