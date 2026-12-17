package com.kikop3.designpattern;

public class MultiplyStrategy implements OperationStrategy {
    @Override
    public int calculate(int a, int b) {
        return a * b;
    }

    @Override
    public String getOperator() {
        return "*";
    }
}
