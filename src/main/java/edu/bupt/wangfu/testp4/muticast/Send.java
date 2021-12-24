package edu.bupt.wangfu.testp4.muticast;

import edu.bupt.wangfu.role.user.publish.CasePublish1;

import java.net.*;
import java.util.Date;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;

//joingroup的时候没有指定网卡
public class Send {
    public static void server() throws Exception {

        try {

            Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");
            int port = 30003;
            MulticastSocket mss = new MulticastSocket(port);
            mss.joinGroup(group);


            System.out.println("发送数据包启动！（启动时间" + new Date() + ")");

//            while (true) {
                String message = "Hello " + new Date();
                byte[] buffer = message.getBytes();
                DatagramPacket dp = new DatagramPacket(buffer, buffer.length, group, port);
                mss.send(dp);
                System.out.println("发送数据包给 " + group + ":" + port);
                TimeUnit.SECONDS.sleep(1);
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
//        server();
        for(int i=0;i<5;i++){
            new Thread(new Task()).start();
        }
    }
}


class Task implements Runnable{

    @Override
    public void run() {

        Send s = new Send();
        try {
            s.server();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
