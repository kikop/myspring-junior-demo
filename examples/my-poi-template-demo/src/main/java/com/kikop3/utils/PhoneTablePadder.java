package com.kikop3.utils;


import com.kikop3.demo.model.PhoneData;

import java.util.ArrayList;
import java.util.List;

/**
 * 自动补齐每页表格行数
 */
public final class PhoneTablePadder {

    private static final int DATA_PER_PAGE = 25;
    private static final int PAGE_ROWS = 26;

    /**
     * 规则：
     * 1) 每 25 条真实数据后插入 1 条审批行(isMerge=true)
     * 2) 末尾不足一页 → 补空白数据行到 25 条，再补审批行
     * 结果：总数必为 26 的整数倍，且每页第 26 行都是合并行
     */
    public static List<PhoneData> pad(List<PhoneData> source) {
        List<PhoneData> out = new ArrayList<>();
        if (source == null || source.isEmpty()) return out;

        int realCnt = 0;   // 已排入的真实数据计数
        for (PhoneData d : source) {
            out.add(d);
            realCnt++;
            if (realCnt % DATA_PER_PAGE == 0) {
                out.add(auditRow(pageNo(out.size())));   // 满25 → 插入审批行
                realCnt = 0;
            }
        }
        // 末尾残页：补空行到25，再补审批行
        if (realCnt != 0) {
            while (realCnt % DATA_PER_PAGE != 0) {
                out.add(new PhoneData("", "", false));
                realCnt++;
            }
            out.add(auditRow(pageNo(out.size())));
        }

        if (out.size() % PAGE_ROWS != 0) {
            throw new IllegalStateException("补齐失败: size=" + out.size() + " 非26倍数");
        }
        System.out.println("[pad] 原始" + source.size() + "条 → 补齐至" + out.size() + "行 (" + (out.size() / PAGE_ROWS) + "页)");
        return out;
    }

    private static PhoneData auditRow(int page) {
        return new PhoneData("审批意见:", "", true);   // isMerge=true → 页末合并
    }

    private static int pageNo(int size) {
        return size / PAGE_ROWS + 1;
    }
}