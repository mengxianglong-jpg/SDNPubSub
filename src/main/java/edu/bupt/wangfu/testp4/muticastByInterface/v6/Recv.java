package edu.bupt.wangfu.testp4.muticastByInterface.v6;





import java.net.*;
import java.util.Date;
import java.util.Enumeration;
//对应p4虚拟机中的muti-iface-6
public class Recv {
    public static void main(String[] args) throws Exception {
        listener();
    }

    public static void listener() throws Exception{
        //组播地址
        //InetAddress group = InetAddress.getByName("FF0E:0000:0000:0000:0001:2345:6793:ABCD");


        // 获取所有可用网卡列表
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        // eth0：代表你想使用的网卡，可根据自己情况命名
        NetworkInterface eth0 = null;
        while( interfaces.hasMoreElements() ) {
            eth0 = interfaces.nextElement();
            if( eth0.getName().equals("eth0") ){
                System.out.println(eth0.getName());
                break;		// 遍历所有网卡设备，找到自己的目标后，break退出
            }
        }

        //创建组播套接字

        try {
            int port = 30003;
            Inet6Address group = (Inet6Address) Inet6Address.getByName("FF0E:0190:0000:0000:0000:0000:0000:0000");
            //@Value("${localAddr:224.0.3.1}")
            //Inet4Address group = (Inet4Address) Inet4Address.getByName("224.0.3.1");
            MulticastSocket msr  = new MulticastSocket(port);
            //加入连接
            msr.joinGroup(group);
            //msr.joinGroup( new InetSocketAddress(group, port), eth0 );
            System.out.println("join group");

            byte[] buffer = new byte[8192];
            System.out.println("接收数据包启动！(启动时间: "+new Date()+")");
            while(true){
                //建立一个指定缓冲区大小的数据包
                DatagramPacket dp = new DatagramPacket(buffer, buffer.length);
                msr.receive(dp);
                String s = new String(dp.getData(),0,dp.getLength());
                //解码组播数据包
                System.out.println(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}


