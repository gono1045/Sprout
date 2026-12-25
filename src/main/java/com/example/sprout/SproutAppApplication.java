package com.example.sprout;

import java.util.TimeZone;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.sprout.dao")
public class SproutAppApplication {

  public static void main(String[] args) {
    // 実行環境（本番は UTC）に関係なく、日付と時刻は日本時間で扱う
    TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
    SpringApplication.run(SproutAppApplication.class, args);
  }

}
