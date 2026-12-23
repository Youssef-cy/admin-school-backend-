package com.Company.SMS.Repository;

import com.Company.SMS.Notification.DTO.NotificationRES;
import com.Company.SMS.Entities.Notification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo extends CrudRepository<Notification, Long> {
    @Query("""
            SELECT new com.Company.SMS.Notification.DTO.NotificationRES(
                n.id,
                n.title,
                n.body,
                n.priority,
                n.type,
                n.sentAt
            )
            FROM Notification n
            """)
    List<NotificationRES> getAllNotifications();
}
