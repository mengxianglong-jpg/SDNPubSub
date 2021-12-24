package edu.bupt.wangfu.test.pyTest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ExecutePy
{
    public static void main(String[] args) {
        try {
            String exe = "python";
//            String command = "C:\\Users\\maomao\\Desktop\\mr\\receive.py";
//            String[] cmdArr = new String[] { exe, command };
            String command = "C:\\Users\\maomao\\Desktop\\mr\\test\\py.py";
            String[] cmdArr = new String[] { exe, command};
            Process process = Runtime.getRuntime().exec(cmdArr);
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while( ( line = in.readLine() ) != null ) {
                System.out.println("line"+line);
            }
            in.close();
            int result = process.waitFor();
            System.out.println("执行结果:" + result);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
