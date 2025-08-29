package net.benyghil.smartcaidatbackend.wire.scheduling.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/*يقوم بتفعيل الجدولة (scheduler) فـ Spring Boot.*/
//Tasks with timing

/*Ex:
     // كل 10 ثواني
    @Scheduled(fixedRate = 10000)
    public void runTask() {
        System.out.println("Running scheduled task at: " + System.currentTimeMillis());
    }
* */
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
}
