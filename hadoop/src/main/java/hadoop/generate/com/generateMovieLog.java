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

public class generateMovieLog {
    // 电影相关的URL路径
    public static String[] movie_urls = {
            "movie/123", "movie/456", "movie/789",
            "genre/action", "genre/comedy", "genre/drama",
            "showtimes", "tickets/purchase", "user/profile",
            "search?q=scifi", "search?q=horror", "trailer/play",
            "cast/actor123", "reviews", "ratings",
            "coming-soon", "now-playing", "special-offers",
            "membership/signup", "promo/summer2025"
    };

    // IP地址片段
    public static String[] ip_addr = {
            "111", "34", "24", "199", "232", "56", "98", "23", "77", "120"
    };

    // HTTP状态码
    public static String[] status_codes = {
            "200", "404", "500", "302", "403"
    };

    // 电影ID池
    public static String[] movie_ids = {
            "tt1234567", "tt2345678", "tt3456789", "tt4567890",
            "tt5678901", "tt6789012", "tt7890123", "tt8901234"
    };

    // 用户行为类型
    public static String[] user_actions = {
            "view", "click", "purchase", "search", "rate", "review"
    };

    // 生成随机IP地址
    public static String randomIP() {
        return ip_addr[new Random().nextInt(ip_addr.length)] + "." +
                ip_addr[new Random().nextInt(ip_addr.length)] + "." +
                ip_addr[new Random().nextInt(ip_addr.length)] + "." +
                ip_addr[new Random().nextInt(ip_addr.length)];
    }

    // 生成随机状态码
    public static String randomStatusCode() {
        return status_codes[new Random().nextInt(status_codes.length)];
    }

    // 生成随机电影URL
    public static String randomMovieUrl() {
        String baseUrl = movie_urls[new Random().nextInt(movie_urls.length)];

        // 如果是电影详情页，添加随机电影ID
        if (baseUrl.startsWith("movie/")) {
            return baseUrl.replace("movie/", "movie/" + movie_ids[new Random().nextInt(movie_ids.length)]);
        }

        return baseUrl;
    }

    // 生成随机日期时间 (2025年)
    public static String randomDateTime() {
        Random rand = new Random();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss", Locale.ENGLISH);

        // 生成2025年1月-12月的随机日期
        int day = rand.nextInt(28) + 1;  // 1-28日
        String month = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"}[rand.nextInt(12)];
        int hour = rand.nextInt(24);
        int minute = rand.nextInt(60);
        int second = rand.nextInt(60);

        return String.format("%02d/%s/2025:%02d:%02d:%02d", day, month, hour, minute, second);
    }

    // 生成随机用户ID
    public static String randomUserId() {
        return "user_" + (100000 + new Random().nextInt(900000));
    }

    // 生成随机电影日志
    public static String generateMovieLog() {
        try {
            String ip = randomIP();
            String status = randomStatusCode();
            String url = randomMovieUrl();
            String datetime = randomDateTime();
            String userId = randomUserId();
            String action = user_actions[new Random().nextInt(user_actions.length)];

            // 构建电影日志格式
            return String.format("%s [%s +0800] \"%s /%s\" %s user=%s action=%s",
                    ip, datetime,
                    (new Random().nextBoolean() ? "GET" : "POST"),
                    url, status, userId, action);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java MovieLogGenerator <output-file> [logs-per-second]");
            System.exit(1);
        }

        String outputPath = args[0];
        int logsPerSecond = args.length > 1 ? Integer.parseInt(args[1]) : 1;

        File outputFile = new File(outputPath);
        try (FileOutputStream fos = new FileOutputStream(outputFile, true)) {
            System.out.println("Generating movie logs to: " + outputPath);
            System.out.println("Press Ctrl+C to stop...");

            while (true) {
                for (int i = 0; i < logsPerSecond; i++) {
                    String log = generateMovieLog() + "\n";
                    fos.write(log.getBytes());
                }
                fos.flush();  // 确保数据写入磁盘
                TimeUnit.SECONDS.sleep(1);
            }
        }
    }


}
