package com.company;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {
    public static void main(String[] args) throws Exception {
        // При старте загружаем начальную схему из файла
        Executor.getInstance().reload("rules.txt");
        SpringApplication.run(App.class, args);
    }
}
