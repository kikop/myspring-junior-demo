package com.kikop3.demo;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.kikop3.demo.model.MyUserInfo;
import com.kikop3.demo.model.MyUserInfoWrap;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * feature:循环复制渲染表格的某一行
 */
public class MyLoopRowTableDefaultRenderPolicyDemo {

    /**
     * 构建测试数据
     *
     * @return
     * @throws IOException
     */
    private static List<MyUserInfo> buildSectionBlock() throws IOException {

        // 设置图片标签:
        // 右击已有图片:设计图片->文字->标题,输入标题 picture,可能是个内置bug,但不影响使用
        List<MyUserInfo> sections = new ArrayList<>();
        // 25行
        for (int i = 0; i < 45; i++) {
            MyUserInfo item1 = new MyUserInfo(String.format("张三%d", i + 1), "13800138000", "北京市朝阳区");
            sections.add(item1);
        }
        // 26行
        MyUserInfo item1 = new MyUserInfo("审批人", "13800138000", "张大雷");
        sections.add(item1);
        return sections;
    }

    /**
     *  测试同一行
     *
     * @throws IOException
     */
    public static void testRender1() throws IOException {

        // 1.输出定义
        String srcClassPath_same = "template/mypoitl13_looprowtable_same.docx";
        String destPath_same = "./myresult/dest_mypoitl13_looprowtable_same.docx";


        // 2. 组装模板数据（key 对应模板中的 [[myUserInfoList.xxx]]）
        List<MyUserInfo> itemsList = buildSectionBlock();
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("myUserInfo", itemsList); // key:和模板标签名一致,一定不要搞错

        // 3. 渲染模板（模板路径自己修改）
        ClassPathResource tpl = new ClassPathResource(srcClassPath_same);

        // 默认前缀:[,后缀:]
        // onSameLine,true:使用当前行的占位符.默认:false
        // LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        Configure config = Configure.builder()
                // 实体类要有字段,itemWrap.items // 和模板标签名一致
                .bind("myUserInfo", hackLoopSameLineTableRenderPolicy).build();

        XWPFTemplate template = XWPFTemplate.compile(tpl.getInputStream(), config).render(data);

        // 4.关闭流(本质调用:writeAndClose)
        template.writeToFile(destPath_same);
    }

    /**
     *  测试同一行
     *
     * @throws IOException
     */
    public static void testRender2() throws IOException {

        // 1.输出定义
        String srcClassPath_same = "template/mypoitl13_looprowtable_same2.docx";
        String destPath_same = "./myresult/dest_mypoitl13_looprowtable_same2.docx";


        // 2. 组装模板数据（key 对应模板中的 [[myUserInfoList.xxx]]）
        List<MyUserInfo> itemsList = buildSectionBlock();
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("myUserInfo", itemsList); // key:和模板标签名一致

        // 3. 渲染模板（模板路径自己修改）
        ClassPathResource tpl = new ClassPathResource(srcClassPath_same);

        // 默认前缀:[,后缀:]
        // onSameLine,true:使用当前行的占位符.默认:false
        // LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        Configure config = Configure.builder()
                // 实体类要有字段,itemWrap.items // 和模板标签名一致
                .bind("myUserInfo", hackLoopSameLineTableRenderPolicy).build();

        XWPFTemplate template = XWPFTemplate.compile(tpl.getInputStream(), config).render(data);

        // 4.关闭流(本质调用:writeAndClose)
        template.writeToFile(destPath_same);
    }




}
