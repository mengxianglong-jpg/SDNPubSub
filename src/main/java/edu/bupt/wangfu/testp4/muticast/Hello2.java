package edu.bupt.wangfu.testp4.muticast;

import java.net.*;
import java.util.Date;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;

//joingroup的时候没有指定网卡
public class Hello2 {
    public static void server() throws Exception {

        try {

//            // 获取所有可用网卡列表
//            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
//            // eth0：代表你想使用的网卡，可根据自己情况命名
//            NetworkInterface eth0 = null;
//            while( interfaces.hasMoreElements() ) {
//                eth0 = interfaces.nextElement();
//                if( eth0.getName().equals("eth0") ){
//                    System.out.println(eth0.getName());
//                    break;		// 遍历所有网卡设备，找到自己的目标后，break退出
//                }
//            }

            //InetAddress group = InetAddress.getByName("FF0E:0000:0000:0000:0001:2345:6793:ABCD");//组播地址
            //Inet6Address group = (Inet6Address) Inet6Address.getByName("FF0E:0000:0000:0000:0001:2345:6793:ABCD");

            Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");
            int port = 30003;
            MulticastSocket mss = new MulticastSocket(port);
            mss.joinGroup(group);



            System.out.println("发送数据包启动！（启动时间" + new Date() + ")");

            while (true) {
                String message = "Hello " + new Date();
                byte[] buffer = message.getBytes();
                DatagramPacket dp = new DatagramPacket(buffer, buffer.length, group, port);
                mss.send(dp);
                System.out.println("发送数据包给 " + group + ":" + port);
                TimeUnit.SECONDS.sleep(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        server();
    }
}
