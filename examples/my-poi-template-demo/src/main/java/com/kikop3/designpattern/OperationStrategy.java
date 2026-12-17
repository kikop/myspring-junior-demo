package com.kikop3.designpattern;

public interface OperationStrategy {
    int calculate(int a, int b);
    String getOperator();
}