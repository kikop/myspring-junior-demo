package com.kikop3.demo;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.data.Includes;
import com.deepoove.poi.data.Pictures;
import com.deepoove.poi.data.TextRenderData;
import com.deepoove.poi.data.style.Style;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.kikop3.demo.model.PhoneData;
import com.kikop3.demo.model.PictureData;
import com.kikop3.utils.TableMergeUtil;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * feature:整体功能测试
 */
public class MyDataIntegrationDemo {

    /**
     * 构建号码列表
     *
     * @return
     * @throws IOException
     */
    private static List<PhoneData> buildPhoneList() throws IOException {

        // 设置图片标签:
        // 右击已有图片:设计图片->文字->标题,输入标题 picture,可能是个内置bug,但不影响使用
        List<PhoneData> myphoneDataList = new ArrayList<>();
        // 25行
        for (int i = 0; i < 25; i++) {
            PhoneData currentPhoneData = new PhoneData(String.format("张三%d", i + 1), "北京市朝阳区",false);
            myphoneDataList.add(currentPhoneData);
        }
        // 26行
        PhoneData currentAudit = new PhoneData("审批人", "",true);
        myphoneDataList.add(currentAudit);
        return myphoneDataList;
    }

    /**
     * 构建图像列表
     *
     * @return
     * @throws IOException
     */
    private static List<PictureData> buildPictureList() throws IOException {

        // 设置图片标签:
        // 右击已有图片:设计图片->文字->标题,输入标题 picture,可能是个内置bug,但不影响使用
        List<PictureData> mypictureDataList = new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            PictureData currentPicture = new PictureData(String.format("王五%d", i + 1), "mytemplate/mylogo.png");
            mypictureDataList.add(currentPicture);
        }

        return mypictureDataList;
    }


    /**
     * ★ 渲染前：用独立 XWPFDocument 扫模板表格，找含循环标签的电话表索引。
     * 渲染后 [name] 会被数据替换，所以必须在渲染“前”按占位符识别。
     *
     * @return 电话表在 doc.getTables() 中的索引；找不到返回 -1
     */
    private static int locatePhoneTableIndex(File templateFile) {
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(templateFile);
            XWPFDocument tplDoc = new XWPFDocument(fis);
            List<XWPFTable> tables = tplDoc.getTables();
            for (int i = 0; i < tables.size(); i++) {
                // {{myphoneDataList}}[name]	[address]
                String allText = tables.get(i).getText(); // 整表纯文本
                // 渲染前模板里还保留着 {{myphoneDataList}} / [name] / [address]
                if (allText.contains("myphoneDataList") || allText.contains("[name]") || allText.contains("myphoneDataList") && allText.contains("address")) {
                    return i;
                }
            }
        } catch (Exception e) {
            // 定位失败不阻断主流程，返回 -1 让渲染后跳过合并
            System.err.println("定位电话表索引失败: " + e.getMessage());
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException ignored) {
                }
            }
        }
        return -1;
    }


    /**
     * 实心黑方块
     * TextRenderData带Style更保险,不受模版字体干扰
     *
     * @param checked
     * @return
     */
    private static TextRenderData buildSoldBox(boolean checked) {
        return checked ? new TextRenderData("\u25A0", new Style("宋体", 12)) : new TextRenderData("\u25A1", new Style("宋体", 12));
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
        //  默认当前子项目工作目录相对路径
        String destPath = "myresult/dest_mydata_integration.docx";

        File file = new File(src_template_same);
        if (!file.exists()) {
            // 模板文件不存在: E:\workdirectory\Dev\remotestudy2\myspring-junior-demo\template\myquickdemo1.docx
            throw new RuntimeException("主模板文件不存在1: " + file.getAbsolutePath());
        }
        File src_guide_same_file = new File(src_guide_same);
        if (!src_guide_same_file.exists()) {
            // 模板文件不存在: E:\workdirectory\Dev\remotestudy2\myspring-junior-demo\template\myquickdemo1.docx
            throw new RuntimeException("说明模板文件不存在2: " + src_guide_same_file.getAbsolutePath());
        }


        List<PhoneData> myphoneDataList = buildPhoneList();
        boolean isShowPhone = myphoneDataList != null && !myphoneDataList.isEmpty();


        List<PictureData> mypictureDataList = buildPictureList();
        boolean isShowPicture = mypictureDataList != null && !mypictureDataList.isEmpty();

        Map<String, Object> data = new HashMap<String, Object>() {{
            // 1.顶部表格
            put("mydatalevel", "长期");
            put("myexamcode", "沪剧12345678");
            // 2.首页信息
            put("myapplyname", "张三");
            put("myapplytime", "2026-12-20");
            // 3.正页表单
            put("myobjname", "张三123");
            put("myobjaddress", "张三徐汇区");

            // 3.1.类别(实心黑方块 ■ □) Wingdings2没有纯实心方块，用Unicode实心方块
            String typeCommon = "typecommon";
            put("typecommon", buildSoldBox("typecommon".equals(typeCommon)));
            //put("typecore", buildSoldBox("typecore".equals(typeCommon)));
            put("typecore", "■");   // 选中(黑框)
            //put.put("typecore",  "□");   // 未选(白框)
            put("typeother", buildSoldBox("typeother".equals("typeother")));
            // 3.2.右下角网络图片(注意网络耗时对系统可能的性能影响)
            put("myscancode", Pictures.ofUrl("http://deepoove.com/images/icecream.png").size(50, 50).create());

            // 4.号码附页
            // 电话页：有数据才显示，分页符在判断块内 → 空数据时整页消失
            put("isShowPhone", isShowPhone);
            put("isShowPicture", isShowPicture);
            if (isShowPhone) { // 显示号码附页
                // 列表(设置号码列表的key)
                put("myphoneDataList", myphoneDataList);
            } else {
                put("myphoneDataList", new ArrayList<>());
            }
            // 5.图片附页
            if (isShowPicture) { // 显示图片附页
                // 区块对(图片没有的话，就不会显示)
                put("mypictureDataList", mypictureDataList);
            } else {
                put("mypictureDataList", new ArrayList<>());
            }
            // 6.填写说明(嵌入功能)
            put("myapplyGuide", Includes.ofLocal("mytemplate/mydata_guide.docx").create());
        }};

        // ============ ★ 方案2核心：渲染前先定位电话表索引 ============
        int phoneTableIdx = locatePhoneTableIndex(new File(src_template_same));
        // ==========================================================


        // 标签与数据在同一行(如果没有怎么办???)
        LoopRowTableRenderPolicy hackLoopSameLineTableRenderPolicy = new LoopRowTableRenderPolicy(true);
        // 设置号码列表标签名,一定要设置一致
        Configure config = Configure.builder().bind("myphoneDataList", hackLoopSameLineTableRenderPolicy).useSpringEL() // Mismatched start/end tags: No start mark found for end mark {{/}}
                .build();
        // compile 编译模板、render 渲染数据、write 输出到流
        XWPFTemplate template = XWPFTemplate.compile(src_template_same, config).render(data);


        // ★ 渲染后：按索引直接取电话表，每26行倍数行合并
        XWPFDocument doc = template.getXWPFDocument();
        if (phoneTableIdx >= 0) {
            List<XWPFTable> tables = doc.getTables();
            if (phoneTableIdx < tables.size()) {
                XWPFTable phoneTable = tables.get(phoneTableIdx);
                // 无表头! 合并末行(审批人行), 前2列合并, 保留"审批人"文字
                //TableMergeUtil.mergeLastRow(phoneTable, 0, 1, null);
                // 多页时用:
                TableMergeUtil.mergeEveryPageAuditRow(phoneTable, 0, 1, null);
            }
        }

        template.writeAndClose(new FileOutputStream(destPath));
    }
}
