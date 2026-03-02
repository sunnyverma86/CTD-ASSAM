package com.deloitte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class AsmEwayBillApplication {

	public static void main(String[] args) {
		SpringApplication.run(AsmEwayBillApplication.class, args);
	}

}
