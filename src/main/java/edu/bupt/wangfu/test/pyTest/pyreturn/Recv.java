package edu.bupt.wangfu.test.pyTest.pyreturn;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;

public class Recv {

    public static void main(String[] args){
        String message = Recv.test();
        System.out.println("message = "+message);
    }

    /**
     * 在idea中运行和在linux中运行，java文件只需要更改路径即可
     * p4代码需要更改print的格式，以及网卡那部分
     * @return
     */
    public static String test(){
        String message = "";

        try {
            String command = "/home/myp4/P4/tutorials/exercises//basic_tunnel/receive.py";
            //String command = "C:\\Users\\maomao\\Desktop\\mr\\receive.py";
            String[] cmdArr = new String[] { "python", command};
            Process process = Runtime.getRuntime().exec(cmdArr);

            process.waitFor();
            InputStreamReader ir = new InputStreamReader(process.getInputStream());
            LineNumberReader input = new LineNumberReader(ir);
            message = input.readLine();
            input.close();
            ir.close();
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            System.out.println("调用python脚本并读取结果时出错");
        }
        return message;

    }
}
