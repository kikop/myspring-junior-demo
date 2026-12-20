package com.kikop3.demo.model;

public class PictureData {
    private String url;
    private String name;

    public PictureData(String name, String url) {
        this.url = url;
        this.name = name;
    }

    // poi-tl 靠反射 getter 取值，必须有
    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }
}
