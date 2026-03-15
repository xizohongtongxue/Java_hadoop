package hadoop.generate.com;

import javafx.scene.input.DataFormat;
import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.Timer;
import java.util.concurrent.TimeUnit;
import java.util.logging.SimpleFormatter;

public class generateLog {
    public static String[] url_path = {
            "article/100.html", "article/101.html",
            "article/102.html", "article/103.html",
            "article/104.html", "article/105.html",
            "article/106.html", "article/107.html",
            "article/108.html", "article/109.html",
            "article/110.html", "article/111.html",
            "video/123",
            "tag/list"
    };

    public static String[] ip_addr = {
            "111", "34", "24", "199", "232", "56", "98", "23", "77", "120"
    };
    public static String[] status_code = {
            "200", "401", "404", "502", "500"
    };

    // 随机生成 ip地址
    public static String randomIP() {
        int ipNum = 0;
        String ip = "";
        for (int i = 0; i < 4; i++) {
            ipNum = new Random().nextInt(ip_addr.length);
            ip += "." + ip_addr[ipNum];
        }
        return ip.substring(1);
    }
    // 随机生成 状态码
    public static String randomStatus_code() {
        int status_codeNum = new Random().nextInt(status_code.length);
        return status_code[status_codeNum];
    }

    // 随机生成 url
    public static String randomUrl() {
        int urlNmu = new Random().nextInt(url_path.length);
        return url_path[urlNmu];
    }
    // 随机生成时间
    public static String getDate() throws ParseException {
        Random random = new Random();
        String date = new String();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss", Locale.ENGLISH);
        String mouths = String.valueOf(random.nextInt(12));
        String days = String.valueOf(random.nextInt(30)+1);
        String hours = String.valueOf(random.nextInt(24));
        String mins = String.valueOf(random.nextInt(60));
        String second = String.valueOf(random.nextInt(60));
        date = days + "/"
                + "May" +"/"
                + "2025" +":"
                + hours +":"
                + mins +":"
                + second ;
        Date parseDate = dateFormat.parse(date);
        String formatDate = dateFormat.format(parseDate);

        return formatDate;
    }

    // 生成日志
    public static String generateLog() throws Exception{
        String ip = randomIP();
        String code = randomStatus_code();
        String url = randomUrl();
        String time = getDate();
        String log = ip + "\t"
                +"[" +time + "\t" + "0800]"
                + "\t" + "\"GET /"
                + url + " HTTP/1.1\""
                + "\t" + code;

        return log;
    }
    public static void  main(String[] args)throws Exception {
        //通过参数指定 日志输出的的目录
        String path = args[0];
        File file = new File(path);
        while(true){
            FileOutputStream fos = new FileOutputStream(file,true);
            String content = generateLog() + "\n" ;
            fos.write(content.getBytes());
            //间隔一秒
            TimeUnit.SECONDS.sleep(1);
            fos.close();
        }

    }


}



