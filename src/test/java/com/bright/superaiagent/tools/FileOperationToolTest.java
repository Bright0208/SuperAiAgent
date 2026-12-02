package com.bright.superaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.Assert;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "郭明亮.txt";
        String fileContent = fileOperationTool.readFile(fileName);
        System.out.println(fileContent);
        Assertions.assertNotNull(fileContent);
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "郭明亮.txt";
        String fileContent = "我是郭明亮，你好啊，你叫什么名字 ";
        String s = fileOperationTool.writeFile(fileName, fileContent);
        System.out.println(s);
        Assertions.assertNotNull(s);
    }
}