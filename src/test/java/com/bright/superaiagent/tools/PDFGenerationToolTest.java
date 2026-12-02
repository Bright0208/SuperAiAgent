package com.bright.superaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "恋爱大师.pdf";
        String content = "郭明亮 https://www.guomingliang.online";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}