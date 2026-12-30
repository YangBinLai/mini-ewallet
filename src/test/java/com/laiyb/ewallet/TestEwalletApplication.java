package com.laiyb.ewallet;

import org.springframework.boot.SpringApplication;

public class TestEwalletApplication {

	public static void main(String[] args) {
		SpringApplication.from(EwalletApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
