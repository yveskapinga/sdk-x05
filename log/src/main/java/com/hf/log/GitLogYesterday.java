package com.hf.log;

import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class GitLogYesterday {
    public static void main(String[] today) {
        try {
            // 执行Git日志命令
            Process process = Runtime.getRuntime().exec("git log --since=\"yesterday 00:00:00\" --until=\"yesterday 23:59:59\"");

            // 读取命令的输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if(!line.startsWith("commit") && !line.startsWith("Author") && !line.isEmpty()) {
                    if(line.startsWith("Date")){
                        line = getProjectName()+" " + line;
                    }
                    System.out.println(line);
                }
            }

            // 等待命令执行完成
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static String getProjectName() {
        // 获取当前项目的根目录
        File rootDir = new File(System.getProperty("user.dir"));
        // 获取根目录的名称，即项目名
        String projectName = rootDir.getName();
        return projectName;
    }
}