package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class MainApplication {
    public static void main(String[] args) {
        long maxHeap = Runtime.getRuntime().maxMemory();
        System.out.println("Max Heap: " + maxHeap / (1024 * 1024) + " MB");
        SpringApplication.run(MainApplication.class, args);
    }

}
