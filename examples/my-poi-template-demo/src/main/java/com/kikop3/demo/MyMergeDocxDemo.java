package com.kikop3.demo;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.data.*;
import com.deepoove.poi.data.style.BorderStyle;
import com.deepoove.poi.data.style.RowStyle;
import com.kikop3.demo.model.Author;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * feature:文本
 */
public class MyMergeDocxDemo {


    /**
     * 测试
     *
     * @throws IOException
     */
    public static void testRender() throws IOException {

        // 1.输出定义
        //  默认当前工作目录相对路径
        //  或者绝对路径 D:/xxx/template/myquickdemo.docx
        String srcClassPath_same = "mytemplate/mymergedocxdemo.docx";
        //  默认当前工作目录相对路径
        String destPath = "myresult/dest_mymergedocxdemo.docx";

        File file = new File(srcClassPath_same);
        if (!file.exists()) {
            // 模板文件不存在: E:\workdirectory\Dev\remotestudy2\myspring-junior-demo\template\myquickdemo1.docx
            throw new RuntimeException("模板文件不存在: " + file.getAbsolutePath());
        }

        RowRenderData head = Rows.of("姓名", "科目", "分数").center().bgColor("4472C4").create();
        RowRenderData r1 = Rows.of("张三", "语文", "90").center().create(); //Rows.create("张三", "语文", "90");
        RowRenderData r2 = Rows.create(null, "数学", "85"); // 被纵向合并掉的格给 null
        RowRenderData r3 = Rows.create(null, "英语", "88");

        MergeCellRule rule = MergeCellRule.builder()
                .map(MergeCellRule.Grid.of(1, 0), MergeCellRule.Grid.of(3, 0))   // 第0列：1~3行纵向合并
                .map(MergeCellRule.Grid.of(0, 1), MergeCellRule.Grid.of(0, 2))   // 第0行：1~2列横向合并（表头）
                .build();

        TableRenderData table = Tables.of(head, r1, r2, r3).mergeRule(rule).center().create();
        Map<String, Object> data = new HashMap<String, Object>() {{
            put("scoreTable", table);
        }};


        // compile 编译模板
        // render 渲染数据
        // write 输出到流
        XWPFTemplate template = XWPFTemplate.compile(srcClassPath_same).render(data);

        template.writeAndClose(new FileOutputStream(destPath));
    }

}
