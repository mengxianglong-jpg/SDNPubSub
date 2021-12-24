package edu.bupt.wangfu.module.wsnMgr;

import edu.bupt.wangfu.module.wsnMgr.reactor.Selector;
import edu.bupt.wangfu.module.wsnMgr.reactor.Task;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 收到主题消息，分发给订阅该主题的用户
 * 采用线程池的方式，多线程传输减少阻塞
 */
public class OnMsgReceive implements Runnable{
    Selector selector;
    String topic;
    Object msg;

    public OnMsgReceive(Selector selector, String topic, Object msg) {
        this.selector = selector;
        this.topic = topic;
        this.msg = msg;
    }

    @Override
    public void run() {
        System.out.println("selector收到主题 " + topic + " 消息：" + msg);
        Task task = new Task();
        task.setTopic(topic);
        task.setMsg(msg);
        selector.addTask(task);
    }
}
