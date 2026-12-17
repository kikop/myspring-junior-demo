package com.kikop3.designpattern;

import com.deepoove.poi.policy.AbstractRenderPolicy;

public class TestStrategy {

    public static void main(String[] args) {
        Calculator calculator = new Calculator();

        System.out.println(calculator.calculate(10, 5, "+")); // 15
        System.out.println(calculator.calculate(10, 5, "-")); // 5
        System.out.println(calculator.calculate(10, 5, "*")); // 50
        System.out.println(calculator.calculate(10, 5, "/")); // 2
    }
// AbstractRenderPolicy
// public abstract class AbstractRenderPolicy<T> implements RenderPolicy {
// public class PictureRenderPolicy extends AbstractRenderPolicy<PictureRenderData> {
}
