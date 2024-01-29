package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebAutoConfiguration;

/**
 * 启动程序
 *
 * @author ruoyi
 */
@SpringBootApplication(exclude = SpringDataWebAutoConfiguration.class)
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  RuoYi-Flex-Boot启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " ███████                    ██    ██ ██       ████████  ██                \n" +
                "░██░░░░██                  ░░██  ██ ░░       ░██░░░░░  ░██                \n" +
                "░██   ░██  ██   ██  ██████  ░░████   ██      ░██       ░██  █████  ██   ██\n" +
                "░███████  ░██  ░██ ██░░░░██  ░░██   ░██ █████░███████  ░██ ██░░░██░░██ ██ \n" +
                "░██░░░██  ░██  ░██░██   ░██   ░██   ░██░░░░░ ░██░░░░   ░██░███████ ░░███  \n" +
                "░██  ░░██ ░██  ░██░██   ░██   ░██   ░██      ░██       ░██░██░░░░   ██░██ \n" +
                "░██   ░░██░░██████░░██████    ░██   ░██      ░██       ███░░██████ ██ ░░██\n" +
                "░░     ░░  ░░░░░░  ░░░░░░     ░░    ░░       ░░       ░░░  ░░░░░░ ░░   ░░ \n" +
                "\n");
    }
}
