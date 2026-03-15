package org.example;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class view_csv {
    public static void main(String[] args) throws IOException {
        Configuration conf = new Configuration();
        // 设置HDFS地址
        conf.set("fs.defaultFS", "hdfs://hadoop101:9820");
        // 获取文件系统
        FileSystem fs = FileSystem.get(conf);

        // CSV文件路径
        Path filePath = new Path("/user/raceData.csv");

        // 检查文件是否存在
        if (!fs.exists(filePath)) {
            System.err.println("文件不存在: " + filePath);
            System.exit(1);
        }

        // 检查是否是文件
        if (!fs.isFile(filePath)) {
            System.err.println("路径不是文件: " + filePath);
            System.exit(1);
        }

        try (FSDataInputStream inputStream = fs.open(filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            System.out.println("CSV文件内容：");
            while ((line = reader.readLine()) != null) {
                // 按行处理CSV内容
                System.out.println(line);
                // 这里可以添加CSV解析逻辑，如使用split分割列
                // String[] columns = line.split(",");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            // 关闭文件系统连接
            fs.close();
        }
    }
}