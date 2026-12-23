package com.Company.SMS.Notification.Service;

import com.Company.SMS.Notification.DTO.NotificationREQ;
import com.Company.SMS.Notification.DTO.NotificationRES;
import com.Company.SMS.Repository.NotificationRepo;
import com.Company.SMS.Entities.Notification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    NotificationRepo notificationRepo;

    public NotificationRES createNotification(NotificationREQ notification) {
        Notification notificationEntity = new Notification();
        notificationEntity.setTitle(notification.getTitle());
        notificationEntity.setBody(notification.getBody());
        notificationEntity.setType(notification.getType());
        notificationEntity.setPriority(notification.getPriority());
        notificationEntity.setSentAt(notification.getSentDate());
        notificationRepo.save(notificationEntity);
        return new NotificationRES(
                notificationEntity.getId(),
                notificationEntity.getTitle(),
                notificationEntity.getBody(),
                notificationEntity.getPriority(),
                notificationEntity.getType(),
                notificationEntity.getSentAt()
        );
    }

    public List<NotificationRES> getNotifications() {

        return notificationRepo.getAllNotifications();

    }

}
