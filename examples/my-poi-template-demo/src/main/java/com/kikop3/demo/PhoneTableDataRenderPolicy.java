package com.kikop3.demo;


import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;

import java.util.List;


public class PhoneTableDataRenderPolicy extends LoopRowTableRenderPolicy {

    public static final int PAGE_ROWS = 26;      // 每页总行数
    public static final int DATA_PER_PAGE = 25;  // 每页数据行

    private final int mergeFromCol;
    private final int mergeToCol;
    private final String mergeText;

    public PhoneTableDataRenderPolicy() {
        this(0, 1, null);
    }

    public PhoneTableDataRenderPolicy(int from, int to, String text) {
        super(true);   // 标签与数据同行: {{myphoneDataList}}[name] [address]
        this.mergeFromCol = from;
        this.mergeToCol = to;
        this.mergeText = text;
    }

    /**
     * 方法名严格为 afterloop(小写 l)。
     * 此时模板行已删、数据行按序插入：表格第 i 行 ↔ data 第 i 条。
     */
    @Override
    protected void afterloop(XWPFTable table, Object data) {
        int total = table.getRows().size();
        if (!(data instanceof List) || total == 0) return;

        List<?> rows = (List<?>) data;
        int n = Math.min(rows.size(), total);
        int merged = 0;

        for (int i = 0; i < n; i++) {
            if (!isMergeRow(rows.get(i))) continue;
            // 无表头：数据第 i 条即表格第 i 行
            if (i % PAGE_ROWS != DATA_PER_PAGE) {
                System.out.println("[merge] ⚠ isMerge 行不在页末: idx=" + i + "，仍按标记合并");
            }
            mergeRowHorizontal(table, i);
            merged++;
        }
        System.out.println("[merge] total=" + total + " 合并行数=" + merged);
    }

    private boolean isMergeRow(Object row) {
        if (row == null) return false;
        try {
            return Boolean.TRUE.equals(row.getClass().getMethod("getIsMerge").invoke(row));
        } catch (Exception e) {
            return false;
        }
    }

    private void mergeRowHorizontal(XWPFTable table, int rowIdx) {
        XWPFTableRow row = table.getRow(rowIdx);
        if (row == null) {
            System.out.println("[merge] 行不存在 idx=" + rowIdx);
            return;
        }
        for (int c = mergeFromCol; c <= mergeToCol; c++) {
            XWPFTableCell cell = row.getCell(c);
            if (cell == null) continue;
            CTTcPr pr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
            CTHMerge h = pr.isSetHMerge() ? pr.getHMerge() : pr.addNewHMerge();
            h.setVal(c == mergeFromCol ? STMerge.RESTART : STMerge.CONTINUE);
            if (c != mergeFromCol) cell.setText("");
        }
        if (mergeText != null) {
            XWPFTableCell first = row.getCell(mergeFromCol);
            if (first != null) {
                first.removeParagraph(0);
                first.setText(mergeText);
            }
        }
    }
}