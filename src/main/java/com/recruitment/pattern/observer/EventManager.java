package com.recruitment.pattern.observer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 事件管理器 - 观察者模式的主题(Subject)
 * 负责管理观察者和分发事件通知
 */
public class EventManager {
    // 事件类型 -> 观察者列表
    private Map<String, List<Observer>> listeners = new HashMap<>();
    
    // 事件类型常量
    public static final String EVENT_USER_REGISTERED = "USER_REGISTERED";
    public static final String EVENT_JOB_PUBLISHED = "JOB_PUBLISHED";
    public static final String EVENT_APPLICATION_SUBMITTED = "APPLICATION_SUBMITTED";
    public static final String EVENT_APPLICATION_STATUS_CHANGED = "APPLICATION_STATUS_CHANGED";
    public static final String EVENT_INTERVIEW_SCHEDULED = "INTERVIEW_SCHEDULED";
    public static final String EVENT_OFFER_SENT = "OFFER_SENT";

    // 单例模式
    private static EventManager instance;

    private EventManager() {
        // 初始化所有事件类型
        listeners.put(EVENT_USER_REGISTERED, new ArrayList<>());
        listeners.put(EVENT_JOB_PUBLISHED, new ArrayList<>());
        listeners.put(EVENT_APPLICATION_SUBMITTED, new ArrayList<>());
        listeners.put(EVENT_APPLICATION_STATUS_CHANGED, new ArrayList<>());
        listeners.put(EVENT_INTERVIEW_SCHEDULED, new ArrayList<>());
        listeners.put(EVENT_OFFER_SENT, new ArrayList<>());
    }

    public static synchronized EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    /**
     * 订阅事件
     */
    public void subscribe(String eventType, Observer observer) {
        List<Observer> users = listeners.get(eventType);
        if (users == null) {
            users = new ArrayList<>();
            listeners.put(eventType, users);
        }
        users.add(observer);
    }

    /**
     * 取消订阅
     */
    public void unsubscribe(String eventType, Observer observer) {
        List<Observer> users = listeners.get(eventType);
        if (users != null) {
            users.remove(observer);
        }
    }

    /**
     * 发布事件通知
     */
    public void notify(String eventType, String message, Object data) {
        List<Observer> users = listeners.get(eventType);
        if (users != null) {
            for (Observer observer : users) {
                observer.update(eventType, message, data);
            }
        }
    }

    /**
     * 获取某事件的观察者数量
     */
    public int getObserverCount(String eventType) {
        List<Observer> users = listeners.get(eventType);
        return users != null ? users.size() : 0;
    }
}
