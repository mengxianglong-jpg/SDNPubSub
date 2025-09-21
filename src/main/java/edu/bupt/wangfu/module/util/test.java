package edu.bupt.wangfu.module.util;

import edu.bupt.wangfu.info.device.User;
import edu.bupt.wangfu.info.message.wsn.SubPubMsg;
import edu.bupt.wangfu.role.user.publish.P;
import jnr.ffi.annotations.In;

import java.util.*;

import static edu.bupt.wangfu.module.util.Constant.PUBLISH;
import static edu.bupt.wangfu.module.util.Constant.SUBSCRIBE;

public class test {

    public static void main(String[] args){
        SubPubMsg subPubMsg = new SubPubMsg();
        subPubMsg.setGroup("G1");
        subPubMsg.setNode_id(5);
        subPubMsg.setWsnAddr("wsn5");
        subPubMsg.setTopic("5");
        subPubMsg.setType(PUBLISH);
        User user = new User();user.setAddress("http://127.0.0.1:9075/wsn-send");
        subPubMsg.setUser(user);
        subPubMsg.setEncodeAddress("FF0E:0100:0000:0000:0000:0000:0000:0000");
        subPubMsg.setSendTime(System.currentTimeMillis());
        int wsnPort = 30003;
        String address = "FF0E:0000:0000:0000:0001:2345:6792:ABCD";
        MultiHandler handler = new MultiHandler(wsnPort, address);
        handler.v6Send(subPubMsg);
    }
}
