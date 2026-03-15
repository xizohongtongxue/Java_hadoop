package org.example;

import org.apache.hadoop.conf.Configuration;
import java.io.IOException;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

public class view_dir {
    public static void  main(String[] arg)
            throws IOException {

        Configuration conf = new Configuration();
        conf.set("fs.defaultFS","hdfs://hadoop101:9820");
        //获取文件系统
        FileSystem fs =  FileSystem.get(conf);
        // 声明文件路径
        Path path = new Path("/user");
        // 获取路径下的 文件列表
        FileStatus[] fileStatuses = fs.listStatus(path);
        // 遍历文件夹
        for (FileStatus file:fileStatuses) {
            if (file.isDirectory()) {
//                System.out.println(file.getPath().toString());
                System.out.println(file.getPath().toString());

            }
        }
        //关闭文件系统
        fs.close();
    }


}
