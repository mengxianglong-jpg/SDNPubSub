package edu.bupt.wangfu.testp4.muticastByInterface.v6;




import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import java.net.*;
import java.util.Date;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;
//对应p4虚拟机中的muti-iface-4
public class Send {
    public static void server() throws Exception {

        try {

            // 获取所有可用网卡列表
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

            // IP：组播地址 String格式
            // Port：组播端口 int格式
            //InetAddress group=InetAddress.getByName("224.0.3.1");
            Inet6Address group = (Inet6Address) Inet6Address.getByName("FF0E:0190:0000:0000:0000:0000:0000:0000");
            int port = 30003;
            MulticastSocket mss=new MulticastSocket(port);
            System.out.println("iface = "+NetworkInterface.getByName("224.0.3.1"));
            mss.joinGroup(new InetSocketAddress(group,30003),NetworkInterface.getByName("224.0.3.1"));

//            Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");
//            mss.joinGroup( new InetSocketAddress(group, port), eth0 ); // 加入组播
            //mss.joinGroup(group);


            System.out.println("发送数据包启动！（启动时间" + new Date() + ")");
            while (true) {
                String message = "Hello " + new Date();
                byte[] buffer = message.getBytes();
                DatagramPacket dp = new DatagramPacket(buffer, buffer.length, group, 30003);
                mss.send(dp);
                System.out.println("发送数据包给 " + group + ":" + 30003);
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
