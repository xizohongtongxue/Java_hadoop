package org.example;

import org.apache.hadoop.conf.Configuration;
import java.io.IOException;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

public class veiw_dir {
    public static void  main(String[] arg)
            throws IOException, InterruptedException  {

        Configuration conf = new Configuration();
        conf.set("fs.defaultFS","hdfs://hadoop101:9820");
        //获取文件系统
        FileSystem fs =  FileSystem.get(conf);
        // 声明文件路径
        Path path = new Path("/user/raceData.csv");
        // 获取路径下的 文件列表 到这层

        FileStatus[] fileStatuses = fs.listStatus(path);
        // 遍历文件夹
        for (FileStatus file:fileStatuses) {
            if (file.isFile()) { // 还可以改成isFile
                System.out.println(file.getPath().toString());
            }
        }
        //关闭文件系统
        fs.close();   // 还有这个
    }
}
