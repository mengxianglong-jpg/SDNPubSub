package edu.bupt.wangfu.test.pyTest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
public class MyDemo {

    public static void main(String[] args) {
        try {
            System.out.println("start");
            String[] args1=new String[]{"python","C:\\Users\\maomao\\Desktop\\mr\\send.py","10.128.254.122","hello","--dst_id", "2"};
            //String[] args1=new String[]{"./send.py","10.0.2.2","hello"};//
            Process pr=Runtime.getRuntime().exec(args1);

            BufferedReader in = new BufferedReader(new InputStreamReader(
                    pr.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("line="+line);
            }
            in.close();
            pr.waitFor();
            System.out.println("end");
        } catch (Exception e) {
            e.printStackTrace();
        }}



    public void test(){
        System.out.println("我的第一个方法C");
    }

}
