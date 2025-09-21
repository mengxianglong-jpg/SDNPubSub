package edu.bupt.wangfu.module.routeMgr.algorithm;

import edu.bupt.wangfu.config.ControllerConfig;
import edu.bupt.wangfu.info.device.Flow;
import edu.bupt.wangfu.info.device.Table;
import edu.bupt.wangfu.module.routeMgr.util.*;
import edu.bupt.wangfu.module.topicTreeMgr.TopicTreeMgr;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.EncodeTopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;
import edu.bupt.wangfu.role.controller.ControllerStart;
import edu.bupt.wangfu.role.manager.ManagerStart;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Data
public class aTest {
    @Autowired
    private TopicTree topicTree;
    @Autowired
    private Graph graph;
    @Autowired
    private TopicTreeMgr topicTreeMgr;
    @Autowired
    private EncodeTopicTree encodeTopicTree;
    @Autowired
    private MultiLevelFlowMgr multiLevelFlowMgr;
    @Autowired
    private Route route;
    @Autowired
    @Lazy
    ControllerStart controllerStart;

    public static void main(String[] args){
        ApplicationContext context = new AnnotationConfigApplicationContext(ControllerConfig.class);
        aTest test = (aTest) context.getBean("aTest");
        test.start();
    }

    public  void start(){
        Route r = route;
        Boolean flag = true;


        //随机初始化主题树和拓扑
        int nodeNum=25;
        int maxBandwidth = 30;
        int width=2;
        int deep=5;
        int pubsubTopicNum = 5;
        int pubNodeNum = 3;
        int subNodeNum = 2;
        //topicTreeMgr.buildTopicTree();//读取XML文件读取主题树，并生成编码树
        this.randomG(graph, nodeNum, maxBandwidth);
        this.randomTopicTree(topicTree, deep, width, nodeNum, r.graph, pubsubTopicNum, pubNodeNum, subNodeNum);

        //自定义初始条件
        /*int nodeNum=10;
        int width=2;
        int deep=3;
        int[][] C ={{0,0,0,4,0,0,0,0,0,8},
                {0,0,0,0,0,0,12,0,0,0},
                {0,6,0,0,0,0,0,0,0,0},
                {0,0,0,0,8,0,0,0,0,0},
                {0,0,0,0,0,7,0,0,0,0},
                {0,0,8,0,0,0,7,5,0,0},
                {3,0,10,5,11,0,0,0,0,0},
                {0,0,7,0,0,0,0,0,0,0},
                {4,0,0,7,0,0,0,0,0,0},
                {0,3,0,0,0,0,3,0,0,0}};
        int[][] W ={{0,0,0,3,0,0,0,0,0,1},
                {0,0,0,0,0,0,1,0,0,0},
                {0,1,0,0,0,0,0,0,0,0},
                {0,0,0,0,3,0,0,0,0,0},
                {0,0,0,0,0,1,0,0,0,0},
                {0,0,2,0,0,0,2,1,0,0},
                {3,0,1,2,1,0,0,0,0,0},
                {0,0,1,0,0,0,0,0,0,0},
                {2,0,0,1,0,0,0,0,0,0},
                {0,1,0,0,0,0,3,0,0,0}};
        this.randomG(r.graph, C,nodeNum,W);

        Set<Integer> set;
        Map<String, Set<Integer>> pub=new HashMap<>();
        Map<String, Set<Integer>> sub=new HashMap<>();
        set = new HashSet<>(); set.add(1); pub.put("0",set);
        set = new HashSet<>(); set.add(0); pub.put("1",set);
        set = new HashSet<>(); set.add(8); set.add(3); pub.put("5",set);
        set = new HashSet<>(); set.add(3); pub.put("6",set);
        set = new HashSet<>(); set.add(1); pub.put("8",set);


        set = new HashSet<>(); set.add(6);sub.put("0",set);
        set = new HashSet<>(); set.add(4); set.add(2);sub.put("1",set);
        //set = new HashSet<>(); set.add(6);sub.put("5",set);
        set = new HashSet<>(); set.add(2);sub.put("6",set);
        set = new HashSet<>(); set.add(5);sub.put("8",set);
        List<Integer> bandwidth = new ArrayList<>();
        bandwidth.add(4);bandwidth.add(3);bandwidth.add(3);bandwidth.add(2);bandwidth.add(2);bandwidth.add(2);bandwidth.add(2);
        this.randomTopicTree(r.topicTree, deep, width, pub, sub, r.graph, bandwidth);*/



        //后序遍历主题树 依次计算路径
        long startTime = System.currentTimeMillis();



        Queue<String> Q = new ArrayDeque<>();
        r.topicTree.getOrderedQueue(Q, r.topicTree.getRoot());
        for(String s:Q){
            if(!r.getRoute(s)){
                flag = false;
                break;
            }
        }

        long endTime = System.currentTimeMillis();



        //打印初始条件
        /*
        int[][] re = r.graph.getCaMatrix();
        System.out.println("\nG——bandwidth:");
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(re[i][j] + " ");
            }
            System.out.println();
        }
        re = r.graph.getWeightCaMatrix();
        System.out.println("\nG——weight:");
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(re[i][j]==Integer.MAX_VALUE?"0 ":re[i][j] + " ");
            }
            System.out.println();
        }*/
        for(TopicTreeEntry topic:r.topicTree.nodes)
            if(topic.hasSubBode&&topic.hasPubBode)System.out.println(topic);

        if(flag){
            //打印结果
            System.out.println("\n\nThe results: -------------------------------------------------------");
            System.out.println("具体路径: ");

            RoutingTree rt = new RoutingTree();

            for(TopicTreeEntry topicTreeEntry:r.topicTree.nodes){
                if(topicTreeEntry.tree!=null){
                    topicTreeEntry.tree.edgesInG.clear();
                    topicTreeEntry.tree.edges.clear();
                    topicTreeEntry.tree.renewEdges(r.graph);

                    rt.edges.addAll(topicTreeEntry.tree.edges);
                    rt.edgesInG.addAll(topicTreeEntry.tree.edgesInG);

                    System.out.println(topicTreeEntry);
                    System.out.println("是否为聚合树: " + topicTreeEntry.isAggregated);
                    if(topicTreeEntry.isAggregated) System.out.println("聚合带宽: " + topicTreeEntry.tree.bandWidth_forAggregated);
                    System.out.println("The paths: ");
                    for(Path p : topicTreeEntry.tree.allPaths)
                        System.out.println(p);
                    /*System.out.println("The edgesInG: ");
                    for(Edge e : topicTreeEntry.tree.edgesInG)
                        System.out.println(e);*/
                    System.out.println("-----------------------------------------------------------------");
                }
                else if(topicTreeEntry.hasPubBode||topicTreeEntry.hasSubBode){
                    System.out.println(topicTreeEntry);
                    System.out.println("无......");
                    System.out.println("-----------------------------------------------------------------");
                }
            }


            System.out.println("===========================================================================");
            long usedTime = (endTime-startTime);
            System.out.println("总边数: " + r.graph.allEdges.size());
            System.out.println("耗时: " + usedTime + " ms");
            System.out.println("总回溯次数: " + r.backNum);
            //System.out.println("最大回溯深度: " + r.maxDeep);
            //System.out.println("所有主题发布路径总长: " + r.topicTree.allEdges.size());
            System.out.println("所有主题发布路径数量: " + r.topicTree.allPaths.size());
            //System.out.println("占用拓扑边数量: " + rt.edgesInG.size());
            int cost=rt.getCost(r.graph);
            System.out.println("所有路径总代价: " + cost);
            System.out.println("关键语句（函数）执行次数: " + r.runtimes);
            System.out.println("选择路径上的最小冗余带宽为: " + rt.getMinReBandwidth(r.graph));
        }
        else{
            System.out.println("==================================================================");
            long usedTime = (endTime-startTime);
            System.out.println("\n总边数: " + r.graph.allEdges.size());
            System.out.println("耗时: " + usedTime + " ms");
            System.out.println("总回溯次数: " + r.backNum);
            System.out.println("最大回溯深度: " + r.maxDeep);
            System.out.println("关键语句（函数）执行次数: " + r.runtimes);
            System.out.println("当前算法无解......");
        }

        /*MinCost bestSol = new MinCost(r.topicTree, r.graph);
        int bestCost = bestSol.findMinCostSol();
        if(bestCost<Integer.MAX_VALUE) System.out.println("代价最优解: " + bestCost);
        else System.out.println("无任何解......");

        MinBandwidth minBandwidth = new MinBandwidth(r.topicTree, r.graph);
        int bestBandwidth = minBandwidth.findMaxReBandwidthSol();
        if(bestBandwidth>-1) System.out.println("冗余带宽最优解: " + bestBandwidth);
        else System.out.println("无任何解......");*/

        /* 流表生成 */
        //graph.loadGraph(); //暂时注释掉
        Map<String, Integer> s2sPort = new HashMap<>();
        Map<String, Integer> p2s = new HashMap<>();//节点+出端口，目的节点
        Map<String, Integer> inPortAtDes = new HashMap<>();//节点1+节点2，节点2的入端口
        /*节点间端口连接情况*/
        //随机生成连接情况
        for (int i = 0; i < nodeNum; i++) {
            int cheng = nodeNum-1;
            for(int j=0; j<nodeNum; j++){
                int out_port = i*cheng+j, in_port = i*cheng*2+cheng+j;
                s2sPort.put(i+" "+j, out_port);
                p2s.put(i+" "+out_port, j);
                inPortAtDes.put(i+" "+j, in_port);
            }
        }
        //for(int i=2; i<=4; i++) s2sPort.put("1 "+i, i);
        multiLevelFlowMgr.setS2sPort(s2sPort);
        multiLevelFlowMgr.setP2s(p2s);
        multiLevelFlowMgr.setInPortAtDes(inPortAtDes);
        //multiLevelFlowMgr.setS2sPort(graph.s2sPort); //暂时注释掉

        System.out.println("\n/* * 流表生成 * */");
        //topicTreeMgr.buildTopicTree();//读取XML文件读取主题树，并生成编码树
        /*各主题路由树状况*/
        /*TopicTreeEntry topic = new TopicTreeEntry();
        topic.setTopic("0");
        topic.isAggregated = true;
        topic.aggregatedTopic = topic;
        topicTree.nodes.add(topic);
        topicTree.setRoot(topic);
        for (int i = 1; i <= 6 ; i++) {
            TopicTreeEntry topicNode = new TopicTreeEntry();
            topicNode.setTopic(""+i);
            topicTree.nodes.add(topicNode);
        }
        for (int j = 1; j <= 2; j++) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.setParent(topic);
            topic.childList.add(child);
            child.isAggregated = true;
            child.aggregatedTopic = topic;
        }
        TopicTreeEntry parent = topicTree.getTopicByName("2");
        for (int j = 3; j <= 4; j++) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.setParent(parent);
            parent.childList.add(child);
        }
        parent = topicTree.getTopicByName("3");
        for (int j = 5; j <= 6; j++) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.setParent(parent);
            parent.childList.add(child);
        }
        topicTree.getTopicByName("3").isAggregated=true;
        topicTree.getTopicByName("5").isAggregated=true;*/
        /*for (int j = 0; j <= 3; j++) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.isAggregated=true;
            child.aggregatedTopic = topicTree.getTopicByName("0");
        }
        for (int j = 5; j <= 8; j++) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.isAggregated=true;
            child.aggregatedTopic = topicTree.getTopicByName("0");
        }*/
        /*List<Integer> all = Arrays.asList(1,2,5,8,9,10);//List<Integer> all = Arrays.asList(1,3,4,7,8,9,10,11,12,13);
        for (Integer j : all) {//确定父子关系
            TopicTreeEntry child = topicTree.getTopicByName(""+j);
            child.isAggregated=true;
            child.aggregatedTopic = topicTree.getTopicByName("1");
        }*/
        //=========================================
        RoutingTree routingTree = new RoutingTree();
        Path path = new Path();
        path.topic = "8";
        path.path = new ArrayList<>(Arrays.asList(1, 2));
        routingTree.allPaths.add(path);
        path = new Path();
        path.topic = "9";
        path.path = new ArrayList<>(Arrays.asList(1, 3));
        routingTree.allPaths.add(path);
        path = new Path();
        path.topic = "10";
        path.path = new ArrayList<>(Arrays.asList(1, 4));
        routingTree.allPaths.add(path);
        path = new Path();
        path.topic = "1";
        path.path = new ArrayList<>(Arrays.asList(1, 2));
        routingTree.allPaths.add(path);
        path = new Path();
        path.topic = "2";
        path.path = new ArrayList<>(Arrays.asList(1, 2));
        routingTree.allPaths.add(path);
        path = new Path();
        path.topic = "5";
        path.path = new ArrayList<>(Arrays.asList(1, 2));
        routingTree.allPaths.add(path);
        //=========================================

        //暂时注释掉
        //topicTree.getTopicByName("1").tree = routingTree;
        Map<Integer, Set<Flow>> allFilterEntries = new HashMap<>();//所有过滤表项
        for(int node_id=0; node_id<nodeNum; node_id++){
        //for(int node_id=1; node_id<2; node_id++){
            //Set<Flow> flows = multiLevelFlowMgr.getAllOtherFlows(0);
            Map<String, Table> re = multiLevelFlowMgr.getMultiLevelFlow(node_id);
            Map<Integer, Set<Flow>> partFilterEntries = multiLevelFlowMgr.getAllFilterEntries(node_id, re);
            for(Map.Entry<Integer, Set<Flow>> entry : partFilterEntries.entrySet()){
                allFilterEntries.computeIfAbsent(entry.getKey(), k->new HashSet<>()).addAll(entry.getValue());
            }
        }


        //Set<Flow> flows = multiLevelFlowMgr.getAllOtherFlows(node_id);
        //System.out.println("/* * 节点 " + node_id + " 生成的普通流表项如下 * */");
        /*System.out.println("第 1 级流表:");
        for(Flow flow : flows){
            System.out.println("  " + flow);
        }*/
    }

    public void randomG(Graph G, int[][] C, int nodeNum, int W[][]){
        for (int i = 0; i <nodeNum ; i++) {
            Node n = new Node(i);
            G.allNodes.add(n);
        }
        for (int i = 0; i <nodeNum ; i++){
            for (int j = 0; j < nodeNum; j++) {
                if(C[i][j]>0){
                    Edge e = new Edge(G.getNodeById(i), G.getNodeById(j), C[i][j], W[i][j]);
                    G.allEdges.add(e);
                }
            }
        }

        int[][] re = G.getCaMatrix();
        System.out.println("G:");
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(re[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("W:");
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(W[i][j] + " ");
            }
            System.out.println();
        }

        System.out.println("All Nodes:");
        for(Node node : G.allNodes){
            System.out.print(node.id + " ");
        }
        System.out.println();
    }
    public void randomTopicTree(TopicTree T, int deep, int width, Map<String, Set<Integer>> pub, Map<String, Set<Integer>> sub,Graph G, List<Integer> bandwidth){
        TopicTreeEntry root = new TopicTreeEntry();
        root.setTopic("0");
        root.bandwidth = bandwidth.get(0);
        T.setRoot(root);
        T.nodes.add(root);
        for (int i = 1; i < ((int) Math.pow(width, deep)-1); i++) {
            //for(TopicTreeEntry t : T.nodes) System.out.println(t.getTopic());
            TopicTreeEntry topicNode = new TopicTreeEntry();
            topicNode.setTopic(""+i);
            topicNode.bandwidth = bandwidth.get(i);
            T.nodes.add(topicNode);
        }
        for (int i = 0; i < ((int) Math.pow(width, deep-1)-1); i++) {
            TopicTreeEntry parent = T.getTopicByName(""+i);
            for (int j = width*i+1; j <= width*i+width; j++) {//确定父子关系
                TopicTreeEntry child = T.getTopicByName(""+j);
                child.setParent(parent);
                parent.childList.add(child);
            }
        }

        //右侧多加两个子主题
        TopicTreeEntry topicNode = new TopicTreeEntry();
        topicNode.setTopic("7");
        topicNode.bandwidth = 1;
        T.nodes.add(topicNode);
        topicNode = new TopicTreeEntry();
        topicNode.setTopic("8");
        topicNode.bandwidth = 1;
        T.nodes.add(topicNode);
        TopicTreeEntry parent = T.getTopicByName("6");
        TopicTreeEntry child = T.getTopicByName("7");
        child.setParent(parent);
        parent.childList.add(child);
        child = T.getTopicByName("8");
        child.setParent(parent);
        parent.childList.add(child);

        for (String s: pub.keySet()) {
            TopicTreeEntry topic = T.getTopicByName(s);
            for (Integer pubNode:pub.get(s)) {//确定发布节点
                Node n = G.getNodeById(pubNode);
                topic.pubNodes.add(n);
                n.hasPub = true;
                n.getAllPubTopics().add(s);
            }
            topic.hasPubBode = true;
        }
        for (String s: sub.keySet()) {
            TopicTreeEntry topic = T.getTopicByName(s);
            for(Integer subNode:sub.get(s)) {//确定订阅节点
                Node n = G.getNodeById(subNode);
                topic.subNodes.add(n);
                n.hasSub = true;
                n.getAllSubTopics().add(s);
            }
            topic.hasSubBode = true;
        }
        for (int i = 0; i < ((int) Math.pow(width, deep)-1); i++){
            TopicTreeEntry topic = T.getTopicByName(""+i);
            if(topic.hasPubBode){
                System.out.println(topic);
            }
        }
        TopicTreeEntry topic = T.getTopicByName("8");
        if(topic.hasPubBode){
            System.out.println(topic);
        }
    }

    public void randomG(Graph G, int nodeNum, int maxBandwidth){
        int temp,bandWidth;
        for (int i = 0; i <nodeNum ; i++) {
            Node n = new Node(i);
            G.allNodes.add(n);
        }
        for (int i = 0; i <nodeNum ; i++){
            for (int j = 0; j < nodeNum; j++) {
                if(i==j)    continue;
                Random random = new Random();
                temp = random.nextInt(maxBandwidth+1);
                if(random.nextInt(maxBandwidth)>maxBandwidth*2/3){
                    bandWidth = temp;
                }
                else continue;
                if(bandWidth>0){
                    Edge e = new Edge(G.getNodeById(i), G.getNodeById(j), bandWidth, random.nextInt(maxBandwidth)+1);
                    G.allEdges.add(e);
                }
            }
        }

        //打印结果
        /*int[][] re = G.getCaMatrix();
        System.out.println("G——bandwidth:");
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(re[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("G——weight:");
        int weight[][] = G.getWeightCaMatrix();
        for (int i = 0; i < nodeNum; i++) {
            for (int j = 0; j < nodeNum; j++) {
                System.out.print(weight[i][j]==Integer.MAX_VALUE?"0 ":weight[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("All Nodes:");
        for(Node node : G.allNodes){
            System.out.print(node.id + " ");
        }
        System.out.println();*/
    }
    public void randomTopicTree(TopicTree T, int deep, int width, int nodeNum, Graph G
            , int pubsubTopicNum, int pubNodeNum, int subNodeNum){
        int allTopicNodeNum = (int)(Math.pow(width, deep)-1)/(width-1);
        TopicTreeEntry root = new TopicTreeEntry();
        root.setTopic("0");
        root.bandwidth = deep;
        T.setRoot(root);
        T.nodes.add(root);
        //生成所有节点
        for (int i = 1; i < allTopicNodeNum; i++) {
            //for(TopicTreeEntry t : T.nodes) System.out.println(t.getTopic());
            TopicTreeEntry topicNode = new TopicTreeEntry();
            topicNode.setTopic(""+i);
            topicNode.bandwidth = 1;
            for(int g=i+1;g!=0;g=g/width) topicNode.bandwidth++;
            topicNode.bandwidth = deep + 2 - topicNode.bandwidth;
            T.nodes.add(topicNode);
        }
        //确定父子关系
        for (int i = 0; i < ((Math.pow(width, deep-1)-1)/(width-1)); i++) {
            TopicTreeEntry parent = T.getTopicByName(""+i);
            for (int j = width*i+1; j <= width*i+width; j++) {
                TopicTreeEntry child = T.getTopicByName(""+j);
                child.setParent(parent);
                parent.childList.add(child);
            }
        }

        int[][] Bandwidth = G.getCaMatrix();

        //生成发布、订阅关系
        Set<Integer> allPubsubTopics = new HashSet<>();
        for (int j = 0; j < pubsubTopicNum; ) {
            Random random = new Random();
            int temp = random.nextInt(allTopicNodeNum);
            System.out.println("topic: " +temp);
            if(allPubsubTopics.contains(temp)) continue;

            j++;
            TopicTreeEntry topic = T.getTopicByName(""+temp);
            allPubsubTopics.add(temp);

            //确定发布节点
            Set<Integer> allPubNodes = new HashSet<>();
            for (int m = 0; m < pubNodeNum; ) {
                int pubNode = random.nextInt(nodeNum);
                System.out.println("pubNode: " +pubNode);

                Boolean f = true;
                for(int k=0;k<nodeNum;k++){
                    if(Bandwidth[pubNode][k]>=topic.bandwidth){
                        f = false;
                        break;
                    }
                }
                if(f) continue;

                m++;
                allPubNodes.add(pubNode);

                Node n = G.getNodeById(pubNode);
                if(!topic.pubNodes.contains(n)){
                    topic.pubNodes.add(n);
                    n.hasPub = true;
                    n.getAllPubTopics().add(""+temp);
                }
            }

            //确定订阅节点
            Set<Integer> allSubNodes = new HashSet<>();
            for (int m = 0; m < subNodeNum; ) {
                int subNode = random.nextInt(nodeNum);
                System.out.println("subNode: " +subNode);
                if(allSubNodes.contains(subNode)||allPubNodes.contains(subNode)) continue;

                Boolean f = true;
                for(int k=0;k<nodeNum;k++){
                    if(Bandwidth[k][subNode]>=topic.bandwidth){
                        f = false;
                        break;
                    }
                }
                if(f) continue;

                m++;
                allSubNodes.add(subNode);
                Node n = G.getNodeById(subNode);
                if(!topic.subNodes.contains(n)){
                    topic.subNodes.add(n);
                    n.hasSub = true;
                    n.getAllSubTopics().add(""+temp);

                    //为了生成流表，生成的随机wsn订阅信息
                    int index = n.getAllSubTopics().size();
                    graph.wsnInfo.computeIfAbsent(subNode, k->new HashMap<>()).put(index, "wsn"+index);
                    Map<String, Set<String>> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub();//wsn-订阅主题集合
                    Queue<String> children = new ArrayDeque<>();
                    topicTree.getOrderedQueue(children, topic);
                    wsn2Sub.computeIfAbsent("wsn"+index,k->new HashSet<>()).addAll(children);//订阅当前主题所有子主题
                }
            }
            if(topic.pubNodes.size()>0) topic.hasPubBode = true;
            if(topic.subNodes.size()>0) topic.hasSubBode = true;
            System.out.println(topic);
        }
    }
}
