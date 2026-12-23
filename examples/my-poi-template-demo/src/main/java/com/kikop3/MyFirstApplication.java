package com.kikop3;


import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.kikop3.demo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MyFirstApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(MyFirstApplication.class, args);
    }


    @Override
    public void run(String... args) throws Exception {

        // MyQuickDemo.testRender();
        // MyQuickDataModelDemo.testRender();
        // MyTextRenderDataDemo.testRender();
        // MyPictureRenderDataDemo.testRender();
        // MyTableRenderDataDemo.testRender();
        // MySpringExpLangDemo.testRender();
        // MyDocxAttachDemo.testRender();
        // MyMarkdownForDocxDemo.testRender();
        // MyNoTemplateRenderDataDemo.testRender();
        // MyMergeDocxDemo.testRender();
        // docx模板（官方默认:不同行）
        //MyLoopRowTableRenderPolicyDemo.testRender();

        // docx模板（同一行）
        //MyLoopRowTableDefaultRenderPolicyDemo.testRender1();
        //MySimplleLoopRowTableRenderPolicyDemo.testRender();
        MyCustomDataIntegrationDemo.testRender();


    }
}
