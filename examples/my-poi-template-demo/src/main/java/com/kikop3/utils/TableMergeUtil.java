package com.kikop3.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTVMerge;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STMerge;

import java.util.List;

/**
 * 当前实际结构（无表头、26行=25数据+1审批行）写好，一页/多页都覆盖。
 */
@Slf4j
public class TableMergeUtil {

    /**
     * 每页数据行数(不含审批行)
     */
    public static final int DATA_PER_PAGE = 25;

    /**
     * 每页总行数(25数据 + 1审批行)
     */
    public static final int PAGE_ROWS = 26;

    /**
     * ★ 一页场景(你当前): 合并表格最后一行(审批意见行)
     * 你的表: 行0~24=张三1..25, 行25=审批人 → last=25 正好命中
     *
     * @param table        电话表
     * @param mergeFromCol 合并起始列(0起)
     * @param mergeToCol   合并结束列
     * @param mergeText    合并后文字; 传 null 则保留原文字(如"审批人")
     */
    public static void mergeLastRow(XWPFTable table, int mergeFromCol, int mergeToCol, String mergeText) {
        if (table == null) return;
        int last = table.getRows().size() - 1;
        System.out.println("[merge] 合并末行 physRow=" + last + " (总" + table.getRows().size() + "行)");
        mergeRowHorizontal(table, last, mergeFromCol, mergeToCol, mergeText);
    }

    /**
     * ★ 多页场景: 每页 25数据+1审批行, 审批行在页末
     * 无表头: 行0~24数据, 行25审批 | 行26~50数据, 行51审批 ...
     * 审批行物理索引 = 25 + pageIndex*26
     */
    public static void mergeEveryPageAuditRow(XWPFTable table, int mergeFromCol, int mergeToCol, String mergeText) {
        if (table == null) return;
        int total = table.getRows().size();
        log.info("[TableMergeUtil] merge total=" + total);
        for (int physRow = DATA_PER_PAGE; physRow < total; physRow += PAGE_ROWS) {
            System.out.println("[TableMergeUtil] merger 命中审批行 physRow=" + physRow);
            mergeRowHorizontal(table, physRow, mergeFromCol, mergeToCol, mergeText);
        }
    }

    /**
     * 横向合并一行的 fromCol~toCol
     * 起始格 RESTART + 文本; 后续格 CONTINUE + 清空
     */
    public static void mergeRowHorizontal(XWPFTable table, int rowIdx, int fromCol, int toCol, String text) {
        XWPFTableRow row = table.getRow(rowIdx);
        if (row == null) {
            System.out.println("[merge] 行不存在 rowIdx=" + rowIdx);
            return;
        }
        for (int c = fromCol; c <= toCol; c++) {
            XWPFTableCell cell = row.getCell(c);
            if (cell == null) continue;
            CTTcPr pr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
            CTHMerge h = pr.isSetHMerge() ? pr.getHMerge() : pr.addNewHMerge();
            h.setVal(c == fromCol ? STMerge.RESTART : STMerge.CONTINUE);
            if (c != fromCol) cell.setText("");
        }
        if (text != null && fromCol <= toCol) {
            XWPFTableCell first = row.getCell(fromCol);
            if (first != null) {
                first.removeParagraph(0);
                first.setText(text);
            }
        }
    }

    /**
     * 纵向合并: col列, fromRow~toRow
     */
    public static void mergeColumnVertical(XWPFTable table, int col, int fromRow, int toRow, String text) {
        for (int r = fromRow; r <= toRow; r++) {
            XWPFTableRow row = table.getRow(r);
            if (row == null) continue;
            XWPFTableCell cell = row.getCell(col);
            if (cell == null) continue;
            CTTcPr pr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
            CTVMerge v = pr.isSetVMerge() ? pr.getVMerge() : pr.addNewVMerge();
            v.setVal(r == fromRow ? STMerge.RESTART : STMerge.CONTINUE);
            if (r != fromRow) cell.setText("");
        }
        if (text != null) {
            XWPFTableCell first = table.getRow(fromRow).getCell(col);
            if (first != null) {
                first.removeParagraph(0);
                first.setText(text);
            }
        }
    }

    /**
     * @deprecated 旧版按"26条数据、第26条合并"计算, 与"25数据+1审批"结构差1行, 已弃用
     */
    public static void mergeEveryPageLastRow(XWPFTable table, int headerRows, int mergeFromCol, int mergeToCol, String mergeText) {
        System.out.println("[merge] 已弃用, 请改用 mergeLastRow / mergeEveryPageAuditRow");
        mergeLastRow(table, mergeFromCol, mergeToCol, mergeText);
    }
}