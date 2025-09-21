package edu.bupt.wangfu.role.controller.listener;

import edu.bupt.wangfu.info.device.Controller;
import edu.bupt.wangfu.info.device.Flow;
import edu.bupt.wangfu.info.device.Table;
import edu.bupt.wangfu.info.device.User;
import edu.bupt.wangfu.info.message.admin.GroupRequestMsg;
import edu.bupt.wangfu.info.message.wsn.UserRequestMsg;
import edu.bupt.wangfu.info.message.system.HelloMsg;
import edu.bupt.wangfu.info.message.wsn.SubPubMsg;
import edu.bupt.wangfu.info.message.wsn.WsnMessage;
import edu.bupt.wangfu.module.routeMgr.RouteMgr;
import edu.bupt.wangfu.module.routeMgr.algorithm.MultiLevelFlowMgr;
import edu.bupt.wangfu.module.routeMgr.algorithm.Route;
import edu.bupt.wangfu.module.routeMgr.util.BuildTopology;
import edu.bupt.wangfu.module.routeMgr.util.Graph;
import edu.bupt.wangfu.module.routeMgr.util.Node;
import edu.bupt.wangfu.module.routeMgr.util.RouteUtil;
import edu.bupt.wangfu.module.switchMgr.odl.OvsProcess;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;
import edu.bupt.wangfu.module.topologyMgr.ospf.State;
import edu.bupt.wangfu.module.topologyMgr.util.Lsa;
import edu.bupt.wangfu.module.topologyMgr.util.Lsdb;
import edu.bupt.wangfu.module.util.MultiHandler;
import edu.bupt.wangfu.module.wsnMgr.util.WsnReceive;
import edu.bupt.wangfu.role.controller.ControllerStart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;

import static edu.bupt.wangfu.module.util.Constant.*;

/**
 * 控制器的wsn监听，负责接收本集群的发布订阅消息，以及用户请求
 *
 * @see WsnReceive
 */
@Component
public class WsnListener implements Runnable{
    @Autowired
    Controller controller;

    @Autowired
    @Lazy
    ControllerStart controllerStart;

    @Autowired
    Lsdb lsdb;

    @Autowired
    Lsa localLsa;

    @Autowired
    RouteMgr routeMgr;

    @Autowired
    OvsProcess ovsProcess;

    @Autowired
    TopicTree topicTree;
    @Autowired
    public Graph graph;
    @Autowired
    Route route;
    @Autowired
    MultiLevelFlowMgr multiLevelFlowMgr;

    @Override
    public void run() {
        System.out.println("wsnListener start~~ 监听发布订阅情况……");
        int wsnPort = controller.getWsnPort();
        String address = controller.getLocalAddr();
        MultiHandler handler = new MultiHandler(wsnPort, address);
        while (true) {
            Object msg = handler.v6Receive();
            onMsgReceive(msg);
        }
    }

    /**
     *
     * @param msg
     */
    public void onMsgReceive(Object msg) {
        if (msg instanceof WsnMessage) {
            if (msg instanceof SubPubMsg) {
                //用户发布订阅注册情况，更新本地用户信息表
                SubPubMsg subPubMsg = (SubPubMsg) msg;
                /*if (subPubMsg.getGroup().equals(controller.getLocalGroupName())) {
                    updateSubPubMap(subPubMsg);
                }*/
                updateSubPubMap(subPubMsg);//改了！！！
            }else if (msg instanceof UserRequestMsg) {
                //用户时延带宽请求，通过管理路径向管理员上报
                UserRequestMsg userRequestMsg = (UserRequestMsg) msg;
                System.out.println("*******************************收到本集群发来的用户请求：" + userRequestMsg);
                send2manager(userRequestMsg);
            }
        }
    }

    /**
     * 更新本地发布订阅表信息、LSDB
     * 向邻居集群发送 LSDB 消息
     * @param msg
     */
    public void
    updateSubPubMap(SubPubMsg msg) {
        String type = msg.getType();
        String topic = msg.getTopic();
        User user = msg.getUser();
        String encodeAddress = msg.getEncodeAddress();
        //String groupName = controller.getLocalGroupName();
        String groupName = msg.getGroup();//改了！！！
        int node_id = msg.getNode_id();
        String wsnAddr = msg.getWsnAddr();
        List<String> topicList;
        Node node;
        Set<Node> set = new HashSet<>();
        Map<User, List<String>> localSubMap = controllerStart.getLocalSubPub().getLocalSubMap();
        Map<User, List<String>> localPubMap = controllerStart.getLocalSubPub().getLocalPubMap();
        List<String> subList = controllerStart.getGlobalSubPub().getGlobalSubMap().get(groupName);
        List<String> pubList = controllerStart.getGlobalSubPub().getGlobalPubMap().get(groupName);
        switch (type) {
            case PUBLISH:
                controller.getHostList().add(user);
                topicList = localPubMap.getOrDefault(user, new LinkedList<>());
                if (topicList.contains(topic)) {
                    System.out.println("集群 " + groupName + " 内 " + topic + " 主题已注册");
                }else {
                    topicList.add(topic);
                    localPubMap.put(user, topicList);
                    System.out.println("集群 " + groupName + " 新增发布注册：user -- " + user.getAddress() +  "\ttopic: " + topic);
                    //更新本地lsa并广播
                    List<String> pubTopics = localLsa.getPubTopics();
                    pubTopics.add(topic);
                    sendLsa(topic, encodeAddress);

                    //添加至本地的发布节点（发布信息）
                    /*Set<Node> pubNodes = routeMgr.getAllPubNodes().get(topic);
                    if (pubNodes == null) {
                        pubNodes = new HashSet<>();
                    }
                    node = BuildTopology.find(groupName, routeMgr.getAllNodes());//本地集群对应节点
                    pubNodes.add(node);
                    routeMgr.getAllPubNodes().put(topic, pubNodes);*/

                    /*if (routeMgr.getAllSubNodes().get(topic) != null) {
                        set.addAll(routeMgr.getAllSubNodes().get(topic));
                    }
                    if (routeMgr.getAllPubNodes().get(topic) != null) {
                        set.addAll(routeMgr.getAllPubNodes().get(topic));
                    }
                    RouteUtil.downTopicRtFlows(routeMgr.getAllNodes(), set,
                            controller, encodeAddress, ovsProcess);*/
                }
                Set<String> wsn2Pub = controllerStart.getLocalSubPub().getLocalWsn2Pub().computeIfAbsent(wsnAddr, k->new HashSet<>());
                if(!wsn2Pub.contains(topic)){
                    System.out.println("集群" + groupName+"内，节点 "+node_id + " 新增发布：user -- " + user.getAddress() + "\ttopic: " + topic);
                    wsn2Pub.add(topic);
                    //更新主题发布订阅信息
                    node = graph.getNodeById(node_id);
                    TopicTreeEntry topicTreeEntry = topicTree.getTopicByName(topic);
                    topicTreeEntry.hasPubBode = true;
                    topicTreeEntry.pubNodes.add(node);

                    //下发主题路径
                    route.clearAllPaths();
                    route.computeAllPaths(); //计算路由
                    multiLevelFlowMgr.setS2sPort(graph.getS2sPort());//端口连接情况
                    multiLevelFlowMgr.setP2s(graph.getP2s());
                    multiLevelFlowMgr.setInPortAtDes(graph.getInPortAtDes());
                    Map<Integer, Set<Flow>> allFilterEntries = new HashMap<>();//所有过滤表项
                    for(Node n : graph.allNodes){
                        Map<String, Table> multi_flows = multiLevelFlowMgr.getMultiLevelFlow(n.id);//层级，流表集
                        Map<Integer, Set<Flow>> partFilterEntries = multiLevelFlowMgr.getAllFilterEntries(n.id, multi_flows);
                        for(Map.Entry<Integer, Set<Flow>> entry : partFilterEntries.entrySet()){
                            allFilterEntries.computeIfAbsent(entry.getKey(), k->new HashSet<>()).addAll(entry.getValue());
                        }
                        Set<Flow> normalFlows = multiLevelFlowMgr.getAllOtherFlows(n.id);
                        /*按底层交换机类型下发流表*/
                    }
                }

                break;
            case SUBSCRIBE:
                controller.getHostList().add(user);
                topicList = localSubMap.getOrDefault(user, new LinkedList<>());
                if (topicList.contains(topic)) {//user已经订阅这个主题
                    System.out.println("集群 " + groupName + " 内 " + topic + " 主题已订阅");
                }else {
                    System.out.println("集群 " + groupName + " 新增订阅：user -- " + user.getAddress() + "\ttopic: " + topic);
                    topicList.add(topic);
                    localSubMap.put(user, topicList);
                    //更新本地lsa并广播
                    List<String> subTopics = localLsa.getSubTopics();
                    subTopics.add(topic);
                    sendLsa(topic, encodeAddress);

                    /*//添加当前节点为订阅该主题的节点
                    Set<Node> subNodes = routeMgr.getAllSubNodes().get(topic);
                    if (subNodes == null) {
                        subNodes = new HashSet<>();
                    }
                    node = BuildTopology.find(controller.getLocalGroupName(), routeMgr.getAllNodes());
                    subNodes.add(node);
                    routeMgr.getAllSubNodes().put(topic, subNodes);*/

                    /*
                    if (routeMgr.getAllSubNodes().get(topic) != null) {
                        set.addAll(routeMgr.getAllSubNodes().get(topic));
                    }
                    if (routeMgr.getAllPubNodes().get(topic) != null) {
                        set.addAll(routeMgr.getAllPubNodes().get(topic));
                    }
                    RouteUtil.downTopicRtFlows(routeMgr.getAllNodes(), set,
                            controller, encodeAddress, ovsProcess);*/
                }
                Set<String> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub().computeIfAbsent(wsnAddr, k->new HashSet<>());
                if(!wsn2Sub.contains(topic)){
                    System.out.println("集群" + groupName+"内，节点 "+node_id + " 新增订阅：user -- " + user.getAddress() + "\ttopic: " + topic);
                    Queue<String> children = new ArrayDeque<>();//主题树根节点的后序遍历序列
                    this.topicTree.getOrderedQueue(children, this.topicTree.root);
                    wsn2Sub.addAll(children);
                    //更新主题发布订阅信息
                    node = graph.getNodeById(node_id);
                    TopicTreeEntry topicTreeEntry = topicTree.getTopicByName(topic);
                    topicTreeEntry.hasSubBode = true;
                    topicTreeEntry.subNodes.add(node);

                    //下发主题路径
                    //graph.loadGraph();
                    route.clearAllPaths();
                    route.computeAllPaths();
                    multiLevelFlowMgr.setS2sPort(graph.getS2sPort());
                    multiLevelFlowMgr.setP2s(graph.getP2s());
                    multiLevelFlowMgr.setInPortAtDes(graph.getInPortAtDes());
                    Map<Integer, Set<Flow>> allFilterEntries = new HashMap<>();//所有过滤表项
                    for(Node n : graph.allNodes){
                        Map<String, Table> multi_flows = multiLevelFlowMgr.getMultiLevelFlow(n.id);//流表名，流表
                        Map<Integer, Set<Flow>> partFilterEntries = multiLevelFlowMgr.getAllFilterEntries(n.id, multi_flows);
                        for(Map.Entry<Integer, Set<Flow>> entry : partFilterEntries.entrySet()){
                            allFilterEntries.computeIfAbsent(entry.getKey(), k->new HashSet<>()).addAll(entry.getValue());
                        }
                        Set<Flow> normalFlows = multiLevelFlowMgr.getAllOtherFlows(n.id);
                        /*按底层交换机类型下发流表*/
                    }
                }
                break;
            case CAL_PUBLISH:
                //取消发布，需要重新计算主题路径
                if (isAlone(topic, localPubMap)) {
                    pubList.remove(topic);
                }
                topicList = localPubMap.get(user);
                if (topicList.size() != 0) {
                    topicList.remove(topic);
                }
                break;
            case CAL_SUBSCRIBE:
                if (isAlone(topic, localSubMap)) {
                    subList.remove(topic);
                }
                topicList = localSubMap.get(user);
                if (topicList.size() != 0) {
                    topicList.remove(topic);
                }
                break;
            default:
                break;
        }
    }

    //主动向邻居集群发送更新的本地LSA
    public void sendLsa(String topic, String encodeAddress) {
        String groupName = controller.getLocalGroupName();
        HelloMsg hello = new HelloMsg();
        hello.setLocalGroupName(groupName);
        hello.setStartGroup(groupName);
        hello.setLsa(localLsa);
        hello.getLsa().setTopic(topic);
        hello.getLsa().setEncodeAddress(encodeAddress);
        hello.setState(State.two_way);
        hello.setType(SUB_PUB_NOTIFY);
        for (Lsa lsa : lsdb.getLSDB().values()) {
            String endGroup = lsa.getGroupName();
            if (!endGroup.equals(groupName)) {
                hello.setEndGroup(endGroup);
                String address = controller.getSysV6Addr();
                int port = controller.getSysPort();
                MultiHandler handler = new MultiHandler(port, address);
                Long time = System.currentTimeMillis();
                hello.setSendTime(time);
                hello.getLsa().setSendTime(time);
                handler.v6Send(hello);
            }
        }
    }

    /**
     * 将wsn得到的用户配置请求上报给管理员
     * @param msg
     */
    public void send2manager(UserRequestMsg msg) {
        GroupRequestMsg groupRequestMsg = new GroupRequestMsg();
        groupRequestMsg.setGroup(controller.getLocalGroupName());
        groupRequestMsg.setDelay(msg.getDelay());
        groupRequestMsg.setLostRate(msg.getLostRate());
        groupRequestMsg.setTopic(msg.getTopic());
        int port = controller.getAdminPort();
        String address = controller.getAdminV6Addr();
        MultiHandler handler = new MultiHandler(port, address);
        handler.v6Send(groupRequestMsg);
    }

    /**
     * 判断主题是否只出现一次
     * @param topic
     * @param notifyMap
     * @return
     */
    public boolean isAlone(String topic, Map<User, List<String>> notifyMap) {
        int count = 0;
        for (List<String> list : notifyMap.values()) {
            if (list.contains(topic)) {
                count++;
            }
        }
        return count == 1;
    }
}
