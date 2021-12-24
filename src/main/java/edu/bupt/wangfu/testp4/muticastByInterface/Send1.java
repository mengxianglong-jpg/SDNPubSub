package edu.bupt.wangfu.testp4.muticastByInterface;

import java.util.*;
import java.io.*;
import java.net.*;

public class Send1 {
    public static void main(String[] args) throws Exception{
        InetAddress group=InetAddress.getByName("224.2.2.2");
        MulticastSocket ms=new MulticastSocket(8989);
        ms.joinGroup(new InetSocketAddress(group,1000),NetworkInterface.getByName("10.128.248.70"));

        byte[] buffer=new byte[8192];
        DatagramPacket dp=new DatagramPacket(buffer,buffer.length);

        while(true){
            ms.receive(dp);
            byte[] data=dp.getData();
            String line=new String(data,dp.getOffset(),dp.getLength());
            System.out.println(line);
            dp.setLength(buffer.length);
        }
    }
}