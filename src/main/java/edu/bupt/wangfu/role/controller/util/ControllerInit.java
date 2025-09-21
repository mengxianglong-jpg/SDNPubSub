package edu.bupt.wangfu.role.controller.util;

import edu.bupt.wangfu.info.device.Controller;
import edu.bupt.wangfu.info.device.Flow;
import edu.bupt.wangfu.info.device.Switch;
import edu.bupt.wangfu.module.routeMgr.util.AllFlows;
import edu.bupt.wangfu.module.switchMgr.odl.OvsProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import edu.bupt.wangfu.module.util.*;

import java.util.*;

import static edu.bupt.wangfu.module.util.Constant.PRIORITY;
import static edu.bupt.wangfu.module.util.Constant.SWITCH_ADDRESS;

/**
 * 控制器初始化
 * 负责流表预下发
 */
@Component
public class ControllerInit {
    @Autowired
    OvsProcess ovsProcess;

    @Autowired
    Controller controller;

    @Autowired
    AllFlows allFlows;

    /**
     * 流表预下发（所有对外端口进 -> 控制器所在交换机端口）
     */
    public void init() {
        //将交换机列表加入到controller的switchMap（交换机信息）
        List<String> records = ReadCsv.readFile("F:\\实验室\\SDNPubSub_lgFinal-merge\\Switch.csv");
        Map<String, Switch> switchMap = new HashMap<>();
        for (String r:records.subList(1, records.size())) {
            String[] strs = r.split(","); //分割字符串，得到两个“数”

            Switch sw = new Switch();
            sw.setId(strs[0]);
            sw.setDevice_id(Integer.parseInt(strs[1]));
            sw.setAddress(strs[2]);
            Set<String> ports = new HashSet<>();
            for(int i =0; i<Integer.parseInt(strs[3]);i++)
                ports.add(""+(i+1));
            sw.setPorts(ports);
            System.out.println(sw.getAddress() + " " + sw.getId() + " " + sw.getDevice_id() + " " + sw.getPorts());
            switchMap.put(sw.getId(), sw);
        }
        controller.setSwitches(switchMap);

        //将wsn列表加入到controller的wsn2switch\wsn2port（wsn信息——各个wsn在哪个交换机的哪个端口，用于确认各发布订阅用户所处节点及位置）
        List<String> records_users = ReadCsv.readFile("F:\\实验室\\SDNPubSub_lgFinal-merge\\wsn.csv");
        Map<String, String> wsn2switch = new HashMap<>();
        Map<String, Integer> wsn2port = new HashMap<>();
        for (String r:records_users.subList(1, records_users.size())) {
            String[] strs = r.split(","); //分割字符串，得到两个“数”
            wsn2switch.put(strs[0], strs[1]);
            wsn2port.put(strs[0], Integer.parseInt(strs[2]));
        }
        controller.setWsn2switch(wsn2switch);
        controller.setWsn2port(wsn2port);
        /*//测试使用，添加虚拟交换机
        Switch sw = new Switch();
        sw.setId("S1");
        sw.setAddress(SWITCH_ADDRESS);
        sw.setUserName("admin");
        sw.setPassword("pica8");
        Set<String> ports = new HashSet<>();
        ports.add("1");
        ports.add("2");
        ports.add("3");
        ports.add("4");
//        ports.add("2");
        sw.setPorts(ports);

        Map<String, String> outPorts = new HashMap<>();
        outPorts.put("2","2");
        outPorts.put("3","3");
        //outPorts.put("4","4");
        sw.setOutPorts(outPorts);

        Map<String, Switch> switchMap = new HashMap<>();
        switchMap.put(sw.getId(), sw);
        controller.setSwitches(switchMap);

        Map<String, Switch> outSwitchMap = new HashMap<>();
        outSwitchMap.put(sw.getId(), sw);
        controller.setOutSwitches(outSwitchMap);

        controller.setLocalSwtId(sw.getId());*/

//        //添加另一台交换机
//        sw = new Switch();
//        sw.setId("S4");
//        sw.setAddress("192.168.100.104");
//        sw.setUserName("admin");
//        sw.setPassword("pica8");
//        ports = new HashSet<>();
//        ports.add("1");
//        ports.add("2");
//        ports.add("4");
//        sw.setPorts(ports);
//        outPorts = new HashMap<>();
//        outPorts.put("2", "2");
//        outPorts.put("4", "4");
//        sw.setOutPorts(outPorts);
//        switchMap.put(sw.getId(), sw);

        //ovsProcess.init();
        System.out.println("流表预下发：");
//        int swtPort = controller.getSwitchPort();
//        for (Switch swt : controller.getOutSwitches().values()) {
//            for (String port : swt.getOutPorts().values()) {
//                Flow flow = new Flow(PRIORITY, port, String.valueOf(swtPort), controller.getSysV6Addr());
//                ovsProcess.addFlow(flow);
//                flow = new Flow(PRIORITY, port, String.valueOf(swtPort), controller.getAdminV6Addr());
//                ovsProcess.addFlow(flow);
//            }
//        }
    }
}
