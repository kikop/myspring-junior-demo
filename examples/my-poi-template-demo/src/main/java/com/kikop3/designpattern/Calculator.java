package com.kikop3.designpattern;

import java.util.Map;
import java.util.HashMap;

public class Calculator {
    private final Map<String, OperationStrategy> strategies = new HashMap<>();

    // 注册策略
    public Calculator() {
        strategies.put("+", new AddStrategy());
        strategies.put("-", new SubtractStrategy());
        strategies.put("*", new MultiplyStrategy());
        strategies.put("/", new DivideStrategy());
    }

    // 调用方只关心 operator，不关心具体算法
    public int calculate(int a, int b, String operator) {
        OperationStrategy strategy = strategies.get(operator);
        if (strategy == null) {
            throw new IllegalArgumentException("未知运算符: " + operator);
        }
        return strategy.calculate(a, b);
    }
}