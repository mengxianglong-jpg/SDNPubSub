package edu.bupt.wangfu.testp4.udp.ipv6;


import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet6Address;
import java.net.InetAddress;

public class Send {

    public static void main(String[] args) throws Exception {
        System.out.println("Ready");
        DatagramSocket socket = new DatagramSocket();
        byte[] buf = "求求你收到吧呜呜呜sos sos".getBytes();
        //将数据打包
        DatagramPacket packet = new DatagramPacket(buf, buf.length, Inet6Address.getByName("fe80::5678"), 8080);
        //DatagramPacket packet = new DatagramPacket(buf, buf.length, InetAddress.getByName("10.128.203.109"), 8080);
        for(int i=0;i<10;i++){
            socket.send(packet);
        }
        System.out.println("Send success");
        socket.close();

    }

}