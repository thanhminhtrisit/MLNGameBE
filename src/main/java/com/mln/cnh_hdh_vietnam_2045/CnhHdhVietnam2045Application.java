package com.mln.cnh_hdh_vietnam_2045;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class CnhHdhVietnam2045Application {

	public static void main(String[] args) {
		// Fix: Windows JVM dùng "Asia/Saigon", PostgreSQL chỉ nhận "Asia/Ho_Chi_Minh"
		// Phải set TRƯỚC khi Spring/Hibernate khởi động kết nối JDBC
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
		SpringApplication.run(CnhHdhVietnam2045Application.class, args);
	}

}
