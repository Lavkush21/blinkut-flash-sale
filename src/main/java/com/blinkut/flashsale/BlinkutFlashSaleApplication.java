
package com.blinkut.flashsale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BlinkutFlashSaleApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlinkutFlashSaleApplication.class, args);
    }

}
