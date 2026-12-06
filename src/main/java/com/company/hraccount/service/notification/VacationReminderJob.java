package com.company.hraccount.service.notification;

import io.jmix.core.security.SystemAuthenticator;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;
import java.time.ZoneId;

@DisallowConcurrentExecution
public class VacationReminderJob implements Job {
    @Autowired
    private SystemAuthenticator authenticator;
    @Autowired
    private NotificationService notifications;
    @Value("${hr.notifications.zone}")
    private String zone;

    @Override
    public void execute(JobExecutionContext context) {
        authenticator.runWithSystem(() -> notifications.remindAboutVacations(LocalDate.now(ZoneId.of(zone))));
    }
}
