package edu.bupt.wangfu.testp4.muticastByInterface.p4v6;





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



            // IP：组播地址 String格式
            // Port：组播端口 int格式
            //InetAddress group=InetAddress.getByName("224.1.1.1");
            Inet6Address group = (Inet6Address) Inet6Address.getByName("FF0E:0190:0000:0000:0000:0000:0000:0000");
            int port = 30003;
            MulticastSocket mss=new MulticastSocket(port);
            System.out.println("iface = "+NetworkInterface.getByInetAddress(InetAddress.getByName("169.254.1.9")));//169.254.105.161
            //mss.joinGroup(new InetSocketAddress(group,30003),NetworkInterface.getByName("224.0.3.1"));

//            Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");//Realtek USB FE Family Controller
            mss.joinGroup( new InetSocketAddress(group, port), NetworkInterface.getByInetAddress(InetAddress.getByName("169.254.1.9")) ); // 加入组播 Intel(R) Wi-Fi 6 AX201 160MHz
            //mss.joinGroup(group);

//            Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");//Realtek USB FE Family Controller
            //mss.joinGroup( new InetSocketAddress(group, port), NetworkInterface.getByInetAddress(InetAddress.getByName("169.254.213.240")) ); // 加入组播 Intel(R) Wi-Fi 6 AX201 160MHz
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
