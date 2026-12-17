package com.kikop3.demo;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.data.*;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.kikop3.demo.model.MyUserInfo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * feature:图片
 */
public class MyDataIntegrationDemo {


    /**
     * 构建测试数据
     *
     * @return
     * @throws IOException
     */
    private static List<MyUserInfo> buildPhoneList() throws IOException {

        // 设置图片标签:
        // 右击已有图片:设计图片->文字->标题,输入标题 picture,可能是个内置bug,但不影响使用
        List<MyUserInfo> sections = new ArrayList<>();
        // 25行
        for (int i = 0; i < 25; i++) {
            MyUserInfo item1 = new MyUserInfo(String.format("张三%d", i + 1), "13800138000", "北京市朝阳区");
            sections.add(item1);
        }
        // 26行
        MyUserInfo item1 = new MyUserInfo("审批人", "13800138000", "张大雷");
        sections.add(item1);
        return sections;
    }

    /**
     * 构建测试数据
     *
     * @return
     * @throws IOException
     */
    private static List<MyUserInfo> buildPictureList() throws IOException {

        // 设置图片标签:
        // 右击已有图片:设计图片->文字->标题,输入标题 picture,可能是个内置bug,但不影响使用
        List<MyUserInfo> sections = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            MyUserInfo item1 = new MyUserInfo(String.format("王五%d", i + 1), "13800138000", "mytemplate/mylogo.png");
            sections.add(item1);
        }


        return sections;
    }

    /**
     * 测试
     *
     * @throws IOException
     */
    public static void testRender() throws IOException {

        // 1.输出定义
        //  默认当前工作目录相对路径
        //  或者绝对路径 D:/xxx/template/myquickdemo.docx
        String src_template_same = "mytemplate/mydata_integration.docx";
        String src_guide_same = "mytemplate/mydata_guide.docx";
        //  默认当前工作目录相对路径
        String destPath = "myresult/dest_mydata_integration.docx";

        File file = new File(src_template_same);
        if (!file.exists()) {
            // 模板文件不存在: E:\workdirectory\Dev\remotestudy2\myspring-junior-demo\template\myquickdemo1.docx
            throw new RuntimeException("模板文件不存在1: " + file.getAbsolutePath());
        }
        File src_guide_same_file = new File(src_guide_same);
        if (!src_guide_same_file.exists()) {
            // 模板文件不存在: E:\workdirectory\Dev\remotestudy2\myspring-junior-demo\template\myquickdemo1.docx
            throw new RuntimeException("模板文件不存在2: " + src_guide_same_file.getAbsolutePath());
        }

        List<MyUserInfo> itemsList = buildPhoneList();
        List<MyUserInfo> pictureList = buildPictureList();
        Map<String, Object> data = new HashMap<String, Object>() {{
            // 顶部
            put("datalevel", "长期");
            put("examcode", "沪剧12345678");
            // 首页
            put("applyname", "张三");
            // 表单
            put("objname", "张三123");
            put("objaddress", "张三徐汇区");

            // 网络图片(注意网络耗时对系统可能的性能影响)
            put("scancode", Pictures.ofUrl("http://deepoove.com/images/icecream.png").size(50, 50).create());
            // 列表即可
            //put("myUserInfoList", itemsList); // key:和模板标签名一致,一定不要搞错
            // 区块对
            //put("mysection", pictureList);
            // 嵌入
            put("myoperationguide", Includes.ofLocal("mytemplate/mydata_guide.docx").create());
        }};

        LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        Configure config = Configure.builder().bind("myUserInfoList", hackLoopSameLineTableRenderPolicy).build();

        // compile 编译模板、render 渲染数据、write 输出到流
        XWPFTemplate template = XWPFTemplate.compile(src_template_same, config).render(data);

        template.writeAndClose(new FileOutputStream(destPath));
    }

}
