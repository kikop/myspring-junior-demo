package com.kikop3.designpattern;

public class DivideStrategy implements OperationStrategy {
    @Override
    public int calculate(int a, int b) {
        if (b == 0) throw new IllegalArgumentException("除数不能为0");
        return a / b;
    }

    @Override
    public String getOperator() {
        return "/";
    }
}