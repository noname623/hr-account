package com.company.hraccount.service.notification;

import io.jmix.core.security.SystemAuthenticator;
import io.jmix.email.Emailer;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@DisallowConcurrentExecution
public class NotificationEmailJob implements Job {
    @Autowired
    private SystemAuthenticator authenticator;
    @Autowired
    private NotificationService notifications;
    @Autowired
    private Emailer emailer;
    @Value("${hr.notifications.smtp-enabled}")
    private boolean smtpEnabled;

    @Override
    public void execute(JobExecutionContext context) {
        if (smtpEnabled) {
            authenticator.runWithSystem(() -> {
                notifications.queuePendingEmails();
                emailer.processQueuedEmails();
            });
        }
    }
}
