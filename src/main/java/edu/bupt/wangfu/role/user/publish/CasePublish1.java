package edu.bupt.wangfu.role.user.publish;/**
 * Created by IntelliJ IDEA.
 * User: 15373
 * Date: 2020/4/1
 */

/**
 * Created by-logan on 2020/4/1
 */
import edu.bupt.wangfu.role.user.publish.Trans;
public class CasePublish1 {
    private Trans trans;
    public static String wsnAddr = "http://10.128.225.241:20500/wsn-core";//
    public static String sendAddr = "http://127.0.0.1:9067/wsn-send";//9013
    public CasePublish1(String sendAddr,String wsnAddr,String topic)
    {
        trans = new Trans(sendAddr,wsnAddr,topic);
    }
    public void register()
    {
        trans.register();
    }
    public void publishmsg(String msg)
    {
        trans.sendMethod(msg);
    }

    public static void main(String[] args) {
        CasePublish1 pub = new CasePublish1(wsnAddr,sendAddr,"control");
        pub.register();

        for(int i=0;i<100;i++){
//            try {
//                Thread.sleep(10);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
            new Thread(new Task(pub)).start();
        }
    }

//    public static void main(String[] args) {
//
//        for(int i=0;i<3;i++){
////            try {
////                Thread.sleep(10);
////            } catch (InterruptedException e) {
////                e.printStackTrace();
////            }
//            new Thread(new Task()).start();
//        }
//    }
//
}

class Task implements Runnable{
    static int port = 9067;
    static int i = 1;
    CasePublish1 pub;
    public Task(CasePublish1 pub){
        this.pub = pub;
    }

    @Override
    public void run() {
        pub.publishmsg(i++ +"hello data");
        System.out.println("Send");

    }

//    @Override
//    public void run() {
//        String wsnAddr = "http://127.0.0.1:20500/wsn-core";//
//        String sendAddr = "http://127.0.0.1:"+port++ +"/wsn-send";//9013
//        System.out.println("sendAddr : "+sendAddr );
//
//        CasePublish1 pub = new CasePublish1(wsnAddr,sendAddr,"control");
//        pub.register();
//        pub.publishmsg("hello data");
//        System.out.println("Send");
//    }

}
