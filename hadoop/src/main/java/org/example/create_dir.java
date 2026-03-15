package org.example;
import org.apache.hadoop.conf.Configuration;
import java.io.IOException;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;


public class create_dir {

    public static void main(String[] args) throws Exception{
        Configuration conf=new Configuration();
        conf.set("fs.defaultFS","hdfs://hadoop101:9820");//
        //获取文件系统
        FileSystem fs=FileSystem.get(conf);
        //声明文件路径
        Path path=new Path("/user/hadoop/test");//
        fs.mkdirs(path); // 创建文件
//        fs.delete(path,true);  // 删除文件


        //关闭文件系统
        fs.close();
    }
}
