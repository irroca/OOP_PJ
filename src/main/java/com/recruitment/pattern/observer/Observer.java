package com.recruitment.pattern.observer;

/**
 * 观察者接口
 * 观察者模式 - 定义观察者行为
 */
public interface Observer {
    /**
     * 接收通知
     * @param event 事件类型
     * @param message 消息内容
     * @param data 附加数据
     */
    void update(String event, String message, Object data);
}
