package edu.bupt.wangfu.module.wsnMgr.util;

import edu.bupt.wangfu.info.device.User;
import edu.bupt.wangfu.module.util.store.LocalSubPub;

import java.io.*;
import java.util.Set;

import static edu.bupt.wangfu.module.util.Constant.publishAddr;
import static edu.bupt.wangfu.module.util.Constant.publishPort;

/**
 * 生成发布消息地址
 */
public class GenPubAddress {

    public static String getPubAddress(Set<User> allConsumers, User user) {

        //从配置文件中读取
        //File fin = new File("wsnAddr.txt");
        File fin = new File("out/artifacts/wsn/wsnAddr.txt");
        FileInputStream fis = null;
        {
            try {
                fis = new FileInputStream(fin);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
        BufferedReader br = new BufferedReader(new InputStreamReader(fis));
        String ip = null;
        try {
            ip = br.readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("****ip****:"+ip);
        try {
            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        //开启发布订阅注册服务
        String publishAddr = "http://" + ip +":%d/wsn-publish";


        String address = "";
        if (isNew(allConsumers, user)) {
            address = String.format(publishAddr, publishPort++);
        }
        return address;
    }

    public static boolean isNew(Set<User> allConsumers, User user) {
        //加个锁试试
        synchronized (LocalSubPub.class) {
            for (User ur : allConsumers) {
                System.out.println("ur.getId():" + ur.getId() + " user.getId()" + user.getId());
                if (ur.getId().equals(user.getId())) {
                    return false;
                }
            }
        }
        return true;
    }

}
