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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class movieLogMap {

    public static class MyMap
            extends Mapper<LongWritable, Text, Text, NullWritable> {

        // 定义日志日期格式
        private static final SimpleDateFormat INPUT_DATE_FORMAT =
                new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss", Locale.ENGLISH);

        // 定义目标日期格式
        private static final SimpleDateFormat OUTPUT_DATE_FORMAT =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 日志解析正则表达式
        private static final Pattern LOG_PATTERN = Pattern.compile(
                "^(\\S+)\\s+\\[(\\S+\\s+\\S+)\\]\\s+\"(\\S+)\\s+(\\S+)\"\\s+(\\d+)\\s+(.*)$"
        );

        @Override
        public void map(LongWritable key, Text value, Context context)
                throws IOException, InterruptedException {

            String logLine = value.toString().trim();
            if (logLine.isEmpty()) return;

            // 使用正则表达式匹配日志行
            Matcher matcher = LOG_PATTERN.matcher(logLine);
            if (!matcher.find()) {
                context.getCounter("Log Preprocessing", "Invalid Format").increment(1);
                return;
            }

            try {
                // 1. 提取匹配的组
                String ip = matcher.group(1);                    // IP地址
                String dateStr = matcher.group(2);                // 日期时间
                String httpMethod = matcher.group(3);             // HTTP方法
                String url = matcher.group(4);                    // URL
                String statusCode = matcher.group(5);             // 状态码
                String userInfo = matcher.group(6);               // 用户信息

                // 2. 解析并格式化日期
                String formattedDate = parseAndFormatDate(dateStr);

                // 3. 清理URL（移除查询参数）
                url = cleanUrl(url);

                // 4. 提取用户ID和行为
                String userId = extractValue(userInfo, "user=");
                String action = extractValue(userInfo, "action=");

                // 5. 构建输出记录
                String outputRecord = String.join(",",
                        ip,
                        formattedDate,
                        httpMethod,
                        url,
                        statusCode,
                        (userId != null ? userId : ""),
                        (action != null ? action : "")
                );

                // 6. 写入上下文
                context.write(new Text(outputRecord), NullWritable.get());

            } catch (ParseException e) {
                context.getCounter("Log Preprocessing", "Date Parse Errors").increment(1);
            } catch (Exception e) {
                context.getCounter("Log Preprocessing", "General Errors").increment(1);
            }
        }

        // 解析并格式化日期
        private String parseAndFormatDate(String dateStr) throws ParseException {
            // 分离日期和时区 (e.g., "14/Sep/2025:03:45:33 +0800")
            String[] dateParts = dateStr.split("\\s+", 2);
            Date logDate = INPUT_DATE_FORMAT.parse(dateParts[0]);
            return OUTPUT_DATE_FORMAT.format(logDate);
        }

        // 清理URL：移除查询参数
        private String cleanUrl(String url) {
            if (url == null) return "";

            // 移除查询参数
            int queryIndex = url.indexOf('?');
            if (queryIndex > 0) {
                return url.substring(0, queryIndex);
            }
            return url;
        }

        // 从字符串中提取键值
        private String extractValue(String source, String prefix) {
            if (source == null) return null;

            int startIndex = source.indexOf(prefix);
            if (startIndex == -1) return null;

            startIndex += prefix.length();
            int endIndex = source.indexOf(" ", startIndex);
            if (endIndex == -1) endIndex = source.length();

            return source.substring(startIndex, endIndex);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: MovieLogPreprocessor <input-path> <output-path>");
            System.exit(1);
        }
        Configuration conf = new Configuration();

        // 设置CombineTextInputFormat以减少小文件问题
        conf.set("mapreduce.input.fileinputformat.split.minsize", "134217728"); // 128MB

        Job job = Job.getInstance(conf, "Movie Log Preprocessor");
        job.setJarByClass(movieLogMap.class);
        job.setInputFormatClass(CombineTextInputFormat.class);
        job.setMapperClass(movieLogMap.MyMap.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(NullWritable.class);

        // 只使用Mapper，不需要Reducer
        job.setNumReduceTasks(0);

        // 设置输入输出路径
        FileInputFormat.setInputPaths(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));

        // 提交作业
        boolean result = job.waitForCompletion(true);
        System.exit(result ? 0 : 1);
    }
}