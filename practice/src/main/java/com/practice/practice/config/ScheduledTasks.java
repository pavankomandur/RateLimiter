package com.practice.practice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class ScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);

    @Scheduled(fixedRate = 5000, scheduler = "taskScheduler1")
    public void task1() throws InterruptedException {
       // log.info("Task 1 is running");
        log.info("Task 1 is Started at {} with Thread Name - {}", getTime(), Thread.currentThread().getName());
        Thread.sleep(15000);
        log.info("Task 1 is Completed at {} with Thread Name - {}", getTime(), Thread.currentThread().getName());

    }

    @Scheduled(fixedDelay = 5000 , scheduler = "taskScheduler2")
    public void task2() throws InterruptedException {
        log.info("Task 2 is Started at {} with Thread Name - {}", getTime(), Thread.currentThread().getName());
        Thread.sleep(10000);
       // System.out.println("Task Two - " + Thread.currentThread().getName() + "  Time - " + getTime());
        log.info("Task 2 is Completed at {} with Thread Name - {}", getTime(), Thread.currentThread().getName());
    }


    public String getTime() {
        LocalTime currentTime = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return currentTime.format(formatter);
    }
}
