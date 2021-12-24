package edu.bupt.wangfu.test.pyTest.pyreturn;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;

public class Send {

    public static void main(String[] args){
        String message = Send.test();
        //System.out.println("message = "+message);
    }

    public static String test(){
        String message = "";

        try {
            String command = "/home/myp4/P4/tutorials/exercises//basic_tunnel/send.py";
            //String command = "C:\\Users\\maomao\\Desktop\\mr\\send.py";
            String dst_ip = "10.128.254.122";
            String msg = "hello!";
            String tunnel_id = "2";
            String[] cmdArr = new String[] { "python", command,dst_ip,msg,"--dst_id", tunnel_id};
            Process process = Runtime.getRuntime().exec(cmdArr);

            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while( ( line = in.readLine() ) != null ) {
                System.out.println(line);
            }
            in.close();
            int result = process.waitFor();
        } catch (IOException | InterruptedException e) {
            System.out.println("调用python脚本并读取结果时出错");
        }
        return message;

    }
}
