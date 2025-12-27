package com.recruitment.pattern.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 通知服务 - 观察者实现
 * 接收系统事件并记录/展示通知
 */
public class NotificationService implements Observer {
    private List<Notification> notifications = new ArrayList<>();
    private boolean enableConsoleOutput = true;

    // 单例模式
    private static NotificationService instance;

    private NotificationService() {}

    public static synchronized NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
            // 自动订阅所有事件
            EventManager em = EventManager.getInstance();
            em.subscribe(EventManager.EVENT_USER_REGISTERED, instance);
            em.subscribe(EventManager.EVENT_JOB_PUBLISHED, instance);
            em.subscribe(EventManager.EVENT_APPLICATION_SUBMITTED, instance);
            em.subscribe(EventManager.EVENT_APPLICATION_STATUS_CHANGED, instance);
            em.subscribe(EventManager.EVENT_INTERVIEW_SCHEDULED, instance);
            em.subscribe(EventManager.EVENT_OFFER_SENT, instance);
        }
        return instance;
    }

    @Override
    public void update(String event, String message, Object data) {
        Notification notification = new Notification(event, message, data);
        notifications.add(notification);
        
        if (enableConsoleOutput) {
            System.out.println(notification.toConsoleString());
        }
    }

    /**
     * 获取所有通知
     */
    public List<Notification> getAllNotifications() {
        return new ArrayList<>(notifications);
    }

    /**
     * 获取指定类型的通知
     */
    public List<Notification> getNotificationsByType(String eventType) {
        List<Notification> result = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getEventType().equals(eventType)) {
                result.add(n);
            }
        }
        return result;
    }

    /**
     * 清空通知
     */
    public void clearNotifications() {
        notifications.clear();
    }

    /**
     * 设置是否在控制台输出
     */
    public void setEnableConsoleOutput(boolean enable) {
        this.enableConsoleOutput = enable;
    }

    /**
     * 通知记录类
     */
    public static class Notification {
        private String eventType;
        private String message;
        private Object data;
        private LocalDateTime timestamp;

        public Notification(String eventType, String message, Object data) {
            this.eventType = eventType;
            this.message = message;
            this.data = data;
            this.timestamp = LocalDateTime.now();
        }

        public String getEventType() {
            return eventType;
        }

        public String getMessage() {
            return message;
        }

        public Object getData() {
            return data;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String toConsoleString() {
            String icon = getIcon();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            return String.format("  %s [%s] %s", icon, timestamp.format(formatter), message);
        }

        private String getIcon() {
            return switch (eventType) {
                case EventManager.EVENT_USER_REGISTERED -> "[USER]";
                case EventManager.EVENT_JOB_PUBLISHED -> "[JOB]";
                case EventManager.EVENT_APPLICATION_SUBMITTED -> "[APPLY]";
                case EventManager.EVENT_APPLICATION_STATUS_CHANGED -> "[STATUS]";
                case EventManager.EVENT_INTERVIEW_SCHEDULED -> "[INTERVIEW]";
                case EventManager.EVENT_OFFER_SENT -> "[OFFER]";
                default -> "[*]";
            };
        }

        @Override
        public String toString() {
            return String.format("Notification{type='%s', message='%s', time=%s}", 
                eventType, message, timestamp);
        }
    }
}
