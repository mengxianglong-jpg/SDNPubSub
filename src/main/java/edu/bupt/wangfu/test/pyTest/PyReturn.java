package edu.bupt.wangfu.test.pyTest;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;

public class PyReturn {

    public static void main(String[] args){
        String a = PyReturn.test();
        System.out.println("a="+a);
    }

    public static String test(){
        String result = "";

        try {
            Process process = Runtime.getRuntime().exec("python C:\\Users\\maomao\\Desktop\\mr\\receive.py " );

            process.waitFor();
            InputStreamReader ir = new InputStreamReader(process.getInputStream());
            LineNumberReader input = new LineNumberReader(ir);
            result = input.readLine();
            input.close();
            ir.close();
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            System.out.println("调用python脚本并读取结果时出错");
        }
        return result;

    }
}
