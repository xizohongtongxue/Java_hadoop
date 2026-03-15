package hadoop.generate.com;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.mapreduce.lib.input.CombineTextInputFormat;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import java.io.IOException;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


/**
 * packageName hadoop.generate.com
 *
 * @author felix
 * @className WebLogMap (此处以class为例)
 * @date 2025/5/14
 * @description TODO
 */
public class webLogMap {
    public static class MyMap
            extends Mapper<LongWritable, Text, Text, NullWritable> {
        public void map(LongWritable key, Text value, Context context
        ) throws IOException, InterruptedException {
            // 数据格式
            DateFormat dateFormatLog = new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss", Locale.ENGLISH);
            // 定义新的格式(规整化)
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
            // 提取数据（重新拆分）
            String logDate = value.toString();
            String[] splitLogData =  logDate.split("\t");
            // 逐个进行保存
            String ip = splitLogData[0];
            String date = " ";
            String request = splitLogData[3].substring(1,splitLogData[3].indexOf(" "));
            String url = splitLogData[4].substring(
                    splitLogData[3].indexOf(" "),
                    splitLogData[3].lastIndexOf(" ")).trim();
            String code = splitLogData[4];
            try {
                date = dateFormatLog.format(
                        dateFormatLog.parse(splitLogData[1].substring(1)));
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
            // 重新定义一个格式
            request = ip + "," + date + "," + request + "," + url + code;
            context.write(new Text(request), NullWritable.get());

        }
    }

    public static void main(String[] args) throws Exception {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss");
        String date = dateFormat.format(new Date());
        Configuration conf = new Configuration();

        Job job = Job.getInstance(conf);
        job.setInputFormatClass(CombineTextInputFormat.class);
        job.setJarByClass(webLogMap.class);
        job.setMapperClass(webLogMap.MyMap.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(NullWritable.class);

        FileInputFormat.setInputPaths(job, new Path("/weblog"));
        FileOutputFormat.setOutputPath(job, new Path("/weblog/output/" + date));

        boolean result = job.waitForCompletion(true);

        System.exit(result ? 0 : 1);

    }
}