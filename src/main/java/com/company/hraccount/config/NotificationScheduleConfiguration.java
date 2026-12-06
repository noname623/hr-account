package com.company.hraccount.config;

import com.company.hraccount.service.notification.NotificationEmailJob;
import com.company.hraccount.service.notification.VacationReminderJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;
import java.util.TimeZone;

@Configuration
class NotificationScheduleConfiguration {
    @Bean
    JobDetail vacationReminderJob() {
        return JobBuilder.newJob(VacationReminderJob.class)
                .withIdentity("vacationReminders").storeDurably().build();
    }

    @Bean
    Trigger vacationReminderTrigger(@Qualifier("vacationReminderJob") JobDetail job,
                                    @Value("${hr.notifications.cron}") String cron,
                                    @Value("${hr.notifications.zone}") String zone) {
        return TriggerBuilder.newTrigger().withIdentity("dailyVacationReminders").forJob(job)
                .withSchedule(CronScheduleBuilder.cronSchedule(cron)
                        .inTimeZone(TimeZone.getTimeZone(ZoneId.of(zone)))
                        .withMisfireHandlingInstructionFireAndProceed())
                .build();
    }

    @Bean
    JobDetail notificationEmailJob() {
        return JobBuilder.newJob(NotificationEmailJob.class)
                .withIdentity("queueNotificationEmails").storeDurably().build();
    }

    @Bean
    Trigger notificationEmailTrigger(@Qualifier("notificationEmailJob") JobDetail job,
                                     @Value("${hr.notifications.smtp-poll-seconds}") int interval) {
        return TriggerBuilder.newTrigger().withIdentity("pollNotificationEmails").forJob(job)
                .withSchedule(SimpleScheduleBuilder.simpleSchedule().withIntervalInSeconds(interval).repeatForever())
                .build();
    }
}
