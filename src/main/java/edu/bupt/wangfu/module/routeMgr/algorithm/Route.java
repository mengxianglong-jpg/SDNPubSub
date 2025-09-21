package edu.bupt.wangfu.module.routeMgr.algorithm;

import edu.bupt.wangfu.module.routeMgr.util.*;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Data
@Component
public class Route {
    public String WHITE = "\33[0m";
    public String RED = "\33[1m\33[31m";
    public String YELLOW = "\33[1m\33[33m";
    /*public TopicTree topicTree = new TopicTree(); //主题树
    public Graph graph = new Graph(); //拓扑*/
    @Autowired
    public Graph graph;
    @Autowired
    public TopicTree topicTree;

    public int deep =0; //当前回溯深度
    public int maxDeep =0; //最大回溯深度
    public int runtimes =0; //关键语句（函数）执行次数
    public int backNum = 0; //回溯次数
    public int maxBackPathsNum =0; //求解聚合树时可占用的非聚合树反向路径的最大数目
    private Set<String> Global_A = new HashSet<>(); //被聚合的主题
    private Map<String, String> Map_A = new HashMap<>(); //被聚合主题-聚合的目标主题


    public void computeAllPaths(){
        Queue<String> Q = new ArrayDeque<>();
        topicTree.getOrderedQueue(Q, topicTree.getRoot());
        for(String s:Q){
            if(!getRoute(s)) break;
        }
    }

    public void clearAllPaths(){
        this.Global_A.clear();
        this.Map_A.clear();
        Queue<String> Q = new ArrayDeque<>();
        topicTree.getOrderedQueue(Q, topicTree.getRoot());
        for(String s:Q){
            TopicTreeEntry topicTreeEntry = topicTree.getTopicByName(s);
            topicTreeEntry.isAggregated = false;
            topicTreeEntry.tree = null;
        }
    }

    //求解topic_name主题下的发布订阅路径
    Boolean getRoute(String topic_name){//网络的路由计算
        TopicTreeEntry root = topicTree.getTopicByName(topic_name);
        System.out.println("\n当前主题: " + root);
        RoutingTree T1 = null, T2 = null;
        Boolean T1_flag = false, T2_flag = false;
        Set<Path> allP1 = new HashSet<>();
        Set<Path> allP2 = new HashSet<>();

        Queue<String> Q = new ArrayDeque<>();//root节点的后序遍历序列
        Queue<String> QQ = new ArrayDeque<>();//主题树根节点的后序遍历序列
        this.topicTree.getOrderedQueue(Q, root);
        this.topicTree.getOrderedQueue(QQ, this.topicTree.getRoot());

        //统计root主题的源S-目的D，判断是否需要计算T1
        Set<Node> D = new HashSet<>();
        for(TopicTreeEntry temp = root; temp!=null; temp = temp.getParent())D.addAll(temp.subNodes);
        Map<String, String> Map_to1 = new HashMap<>(this.Map_A);
        if(root.hasPubBode && D.size()>0 ){//计算本主题的路径
            T1_flag = true;
            //allP1.addAll(this.topicTree.allPaths);
            for(String s:QQ){
                TopicTreeEntry topicTreeEntry=this.topicTree.getTopicByName(s);
                if(topicTreeEntry.tree!=null){
                    for(Path path:topicTreeEntry.tree.allPaths){
                        Path temp = new Path(path.s,path.d,path.C,path.topic);
                        temp.path.addAll(path.path);
                        allP1.add(temp);
                    }
                }
            }


            T1 = computeTreeOf(root,this.graph, allP1, Map_to1);


        }

        //统计发布了主题root和它子孙主题的节点——targetTopics
        Set<String> targetTopics = new HashSet<>();//发布了主题root和它子孙主题的节点
        // System.out.print("子孙主题: ");
        for(String s:Q){
            // System.out.print(s+" ");
            if(s.equals(topic_name)) break;
            TopicTreeEntry temp = this.topicTree.getTopicByName(s);
            Set<Node> des = new HashSet<>();
            for(TopicTreeEntry tt = temp; tt!=null; tt = tt.getParent())des.addAll(tt.subNodes);
            if(temp.hasPubBode && !des.isEmpty() ){//有源和目的集合，但不同
                targetTopics.add(temp.getTopic());
            }
        }
        if(root.hasPubBode && D.size()>0) targetTopics.add(topic_name);


        //将所有路径中的子孙主题对应的树除去，作为已有路径集，用于求解聚合树
        for(String s:QQ){
            if(Q.contains(s))   break;
            TopicTreeEntry topicTreeEntry=this.topicTree.getTopicByName(s);
            if(topicTreeEntry.tree!=null){
                for(Path path:topicTreeEntry.tree.allPaths){
                    Path temp = new Path(path.s,path.d,path.C,path.topic);
                    temp.path.addAll(path.path);
                    allP2.add(temp);
                }
            }
        }

        //计算聚合后的路径
        Map<String, String> Map_to2 = new HashMap<>(this.Map_A);
        System.out.println("targetTopics.size():"+targetTopics.size());
        if(targetTopics.size()>1&&(T1!=null || !T1_flag)){//T1无解，T2肯定无解？
            T2_flag = true;
            T2 = computeAggregatedTreeOf(root, this.graph, allP2,Map_to2);

            //打印结果
            if(T2!=null){
                System.out.println(this.RED+"求得的聚合树路径:");
                for(Path p: T2.allPaths){
                    System.out.println("  " + p);
                }
                System.out.println("受聚合影响后的其他主题路径需变更如下: ");
                for(Path p: allP2){
                    //if(T2.allPaths.contains(p)) continue;
                    System.out.println("  " + p);
                }
                System.out.print(this.WHITE);
            }
            System.out.println("聚合前的相关主题路径如下: ");
            for(Path p: T1!=null?allP1:this.topicTree.allPaths){
                if(!targetTopics.contains(p.topic) && !p.topic.equals(topic_name)) continue;
                System.out.println("  " + p);
            }
        }

        //更新主题信息(RoutingTree)
        if(T1!=null && T2!=null){
            RoutingTree routingTree = new RoutingTree();
            for(Path path:allP1){
                if(Q.contains(path.topic)){
                    routingTree.addPath(path,this.graph);
                }
            }
            int cost=0;//聚合前代价
            for(Edge edge:routingTree.edgesInG) cost+=edge.weight;
            System.out.println("T1的边数："+T1.edgesInG.size()+", T2的边数："+T2.edgesInG.size());
            /*System.out.println("聚合前所有边:"+routingTree.edgesInG.size());
            for(Edge edge:routingTree.edgesInG) System.out.println(edge);
            System.out.println("聚合后所有边:"+T2.edgesInG.size());
            for(Edge edge:T2.edgesInG) System.out.println(edge);
            Boolean flag;
            for(Edge edge1: routingTree.edgesInG){
                flag = false;
                for(Edge edge2: T2.edgesInG){
                    if(edge1.startNode.id==edge2.startNode.id&&edge1.endNode.id==edge2.endNode.id){
                        flag = true;
                        break;
                    }
                }
                if(!flag){
                    System.out.println("不同边:"+edge1);
                }
            }*/

            System.out.println("T1代价: " + T1.cost +", 关联主题聚合前代价: " + cost + ", 聚合后代价: " + T2.getCost(this.graph));
            if(cost>T2.cost){
                root.tree = T2;
                root.isAggregated = true;
                System.out.println("case:1.1——T1、T2都有解，选择代价更小的聚合树。");
            }
            else{
                root.tree = T1;
                root.isAggregated = false;
                System.out.println("case:1.2——T1、T2都有解，但聚合后代价没有更小。");
            }
        }
        else if(T1!=null){
            root.tree = T1;
            root.isAggregated = false;
            System.out.println("case:2——T1有解，但聚合后的T2无解（或无需聚合），选T1。");
        }
        else if(T2!=null){
            System.out.println("计算聚合前所有边的代价......");
            int cost=0;
            for(Edge edge:this.topicTree.getAllCostUnder(root)) cost+=edge.weight;
            System.out.println("关联主题聚合前代价: " + cost + ", 聚合后代价: " + T2.getCost(this.graph));
            System.out.println("T2的边数："+T2.edgesInG.size());

            if(cost>T2.cost){
                root.tree = T2;
                root.isAggregated = true;
                root.setAggregatedTopic(root);
                System.out.println("case:3.1——T1无解（或本节点无订阅），但聚合后的T2有解且代价更小，选T2。");
            }
            else{
                root.tree = null;
                root.isAggregated = false;
                System.out.println("case:3.2——T1无解（或本节点无订阅），聚合后的T2有解但代价没减小，选T2。");
                return true;
            }
        }
        else if(T1_flag){//本该至少拿出一种树
            System.out.println("case:4——本该至少求出T1，但无解，求解失败。");
            return false;
        }
        else{//哪种树都不需要or聚合树无解
            root.tree = null;
            System.out.println("case:5——当前节点和子孙节点都无需路由或求不出聚合树，所以无需求解");
            return true;
        }

        //判断已经计算的聚合树是否被更改，聚合是否解除，以便于将规划后结果添加到指定主题
        /*for(String s:QQ){
            if((root.isAggregated&&Q.contains(s))||(topic_name.equals(s)&&!root.isAggregated)) break;//属于当前主题的被聚合主题
            TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
            Boolean flag;
            if(!topicTreeEntry.isAggregated) continue;//属于聚合主题
            for(Path path:topicTreeEntry.tree.allPaths){
                flag = false;
                for(Path path1:root.isAggregated?allP2:allP1){
                    List<Integer> P = path.path;
                    List<Integer> P1 = path1.path;
                    if(path.s!=path1.s || !path.topic.equals(path1.topic) || P.get(P.size()-1)!=P1.get(P1.size()-1)) continue;
                    System.out.println(this.RED+"已有的聚合树路径: " + path+" 与被回溯后的该路径 " + path1+this.WHITE);
                    if(P.size()!=P1.size()){
                        flag=true;
                        System.out.println(this.RED+"路径被更改......" +this.WHITE);
                        break;
                    }
                    for(int i=0;i<path.path.size();i++){
                        if(P.get(i)!=P1.get(i)){
                            flag=true;
                            System.out.println(this.RED+"路径被更改......" +this.WHITE);
                            break;
                        }
                    }
                    if(flag) break;
                }
                if(flag){ // 主题树下的路径已经被改变
                    topicTreeEntry.isAggregated = false;
                    Queue<String> childs = new ArrayDeque<>();//topicTreeEntry节点的后序遍历序列
                    this.topicTree.getOrderedQueue(childs, topicTreeEntry);
                    for(String ss:childs){
                        if(this.Global_A.contains(ss)){
                            this.Global_A.remove(ss);
                            this.Map_A.remove(ss, topicTreeEntry.getTopic());
                            System.out.println(this.RED+"由于路径回溯和重新规划，主题 "+topicTreeEntry.getTopic()+" 下的聚合路径被修改，取消聚合......"+this.WHITE);
                        }
                    }
                    break;
                }
            }
        }*/
        Map<String, String> new_Map = root.isAggregated?Map_to2:Map_to1;
        Set<String> old = new HashSet<>();
        Set<String> now = new HashSet<>();
        old.addAll(this.Map_A.values());
        now.addAll(new_Map.values());
        for(String s:old){
            if(now.contains(s)) continue;
            System.out.println("回溯后，取消聚合主题 "+s+"......");
            this.topicTree.getTopicByName(s).isAggregated = false;
            this.topicTree.getTopicByName(s).tree.isAggregated = false;
            for(Map.Entry<String, String> entry : this.Map_A.entrySet()){
                if(entry.getValue().equals(s)){
                    this.topicTree.getTopicByName(entry.getKey()).isAggregated = false;
                }
            }
        }
        this.Map_A.clear();
        this.Map_A.putAll(new_Map);
        this.Global_A.clear();
        this.Global_A.addAll(this.Map_A.keySet());


        if(root.isAggregated){
            renewForAggregatedTree(root);//被聚合的子主题路由树置空
            for(String s:Q){//更新聚合主题变量
                if(root.tree.topics.contains(s)){
                    TopicTreeEntry topic = this.topicTree.getTopicByName(s);
                    topic.isAggregated = true;
                    topic.aggregatedTopic = root;
                }

                //if(s.equals(topic_name)) continue;
                if(this.Global_A.contains(s)){
                    // System.out.println("主题 " + s + "被重新聚合到主题 " + topic_name + ", 原主题为 " + this.Map_A.get(s) );
                    this.Map_A.replace(s,topic_name);
                }
                else{
                    this.Global_A.add(s);
                    // System.out.println("主题 " + s + "被聚合到主题 " + topic_name);
                    this.Map_A.put(s,topic_name);
                }
            }
        }

        //更新其他受影响主题信息(RoutingTree的edges)———全部清除
        /*if(root.isAggregated){
            for(String s:QQ){
                if(Q.contains(s)) break;
                if(this.Global_A.contains(s)) continue;
                TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
                if(topicTreeEntry.tree!=null){
                    topicTreeEntry.tree.edges.clear();
                    topicTreeEntry.tree.edgesInG.clear();
                    topicTreeEntry.tree.allPaths.clear();
                }
            }
        }
        else{
            for(String s:QQ){
                if(s.equals(topic_name)) break;
                if(this.Global_A.contains(s)) continue;
                TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
                //清除旧的路径
                if(topicTreeEntry.tree!=null){
                    topicTreeEntry.tree.edges.clear();
                    topicTreeEntry.tree.edgesInG.clear();
                    topicTreeEntry.tree.allPaths.clear();
                }
            }
        }*/
        for(String s:QQ){
            if(s.equals(topic_name)) break;
            if(this.Global_A.contains(s)) continue;
            TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
            if(topicTreeEntry.tree!=null){
                topicTreeEntry.tree.edges.clear();
                topicTreeEntry.tree.edgesInG.clear();
                topicTreeEntry.tree.allPaths.clear();
            }
        }

        //更新其他受影响主题信息(RoutingTree的edges)———重新添加
        if(root.isAggregated){
            for(Path path:allP2){//按新路径重新添加路径
                String name = path.topic;
                if(Q.contains(name)) continue;//属于被聚合到root主题的子主题
                TopicTreeEntry topicTreeEntry;
                if(this.Global_A.contains(name)) {
                    continue;
                }
                else{
                    topicTreeEntry = this.topicTree.getTopicByName(name);
                }
                if(topicTreeEntry.tree==null) topicTreeEntry.tree = new RoutingTree();
                topicTreeEntry.tree.addPath(path,this.graph);
            }
        }
        else{
            for(Path path:allP1){//按新路径重新添加路径
                String name = path.topic;
                if(name.equals(topic_name)) continue;
                TopicTreeEntry topicTreeEntry;
                if(this.Global_A.contains(name)) {
                    continue;
                }
                else{
                    topicTreeEntry = this.topicTree.getTopicByName(name);
                }
                if(topicTreeEntry.tree==null) topicTreeEntry.tree = new RoutingTree();
                topicTreeEntry.tree.addPath(path,this.graph);
            }
        }

        //更新整个主题树的信息(allEdges + allPaths)
        this.topicTree.allPaths.clear();
        if(root.isAggregated){
            //更新topicTree中已有路径allPaths
            this.topicTree.allPaths.addAll(allP2);
            this.topicTree.allPaths.addAll(root.tree.allPaths);
        }
        else{
            //更新topicTree中已有路径allPaths
            this.topicTree.allPaths.addAll(allP1);
        }
        //更新topicTree中已有路径allEdges
        this.topicTree.allEdges.clear();
        for(String s:QQ){
            TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
            if(topicTreeEntry.tree!=null)
                this.topicTree.allEdges.addAll(topicTreeEntry.tree.edges);
        }

        /*System.out.println("是否聚合: " + root.isAggregated);
        if(root.isAggregated){
            System.out.println("The paths: ");
            for(Path p : root.tree.allPaths)
                System.out.println(p);
            System.out.println("The edgesInG: ");
            for(Edge p : root.tree.edgesInG)
                System.out.println(p);
        }*/

        /*for(String s:QQ){//修改由于规划被分解的聚合树的isAggregated标志
            TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(s);
            if(!topicTreeEntry.isAggregated) continue;
            Queue<String> tt = new ArrayDeque<>();//主题树s节点的后序遍历序列
            this.topicTree.getOrderedQueue(tt, topicTreeEntry);
            tt.remove(s);
            for(String t:tt){
                TopicTreeEntry topic = this.topicTree.getTopicByName(t);
                if(topic.tree!=null){
                    System.out.println("由于主题 " + t + " 的路径树非空, 主题 "+s+" 的聚合树被分解......");
                    topicTreeEntry.isAggregated = false;
                    break;
                }
            }
        }*/
        System.out.println("============================================================\n");

        return true;
    }

    //暂时没用
    void getAllPathsForAggregatedTree(TopicTreeEntry topic, Set<Path> remove){
        for(TopicTreeEntry t : topic.childList){
            if(t.isAggregated){
                remove.addAll(t.tree.allPaths);
            }
            else if(t.tree!=null){
                remove.addAll(t.tree.allPaths);
                getAllPathsForAggregatedTree(t, remove);
            }
            else{
                getAllPathsForAggregatedTree(t, remove);
            }
        }
    }

    //用于将聚合主题下子孙主题的树置空
    void renewForAggregatedTree(TopicTreeEntry topic){
        for(TopicTreeEntry t : topic.childList){
            // System.out.println("子主题 "+t.getTopic() + " 路径树置空......");
            if(t.isAggregated){
                t.isAggregated = false;
                t.tree = null;
            }
            else{
                t.tree = null;
                renewForAggregatedTree(t);
            }
        }
    }

    //暂时没用
    void getTargetTopics(TopicTreeEntry root, Set<TopicTreeEntry> targetTopics){//计算root的子孙主题中有发布订阅的主题
        for(TopicTreeEntry child_topic : root.childList){
            if(child_topic.hasPubBode && child_topic.hasSubBode){
                targetTopics.add(child_topic);
            }
            if(child_topic.childList.size()>0){
                getTargetTopics(child_topic, targetTopics);
            }
        }
    }

    //计算结束后,T1为可能重新规划后的全部路径
    RoutingTree computeTreeOf(TopicTreeEntry topic, Graph G, Set<Path> T1, Map<String, String> Map_to){//计算topic主题下的路由树，T1为已计算路径集
        String topic_name = topic.getTopic();
        int bandwidth =topic.bandwidth;
        Set<Node> S = new HashSet<>();
        Set<Node> D = new HashSet<>();

        //统计源S-目的D
        S.addAll(topic.pubNodes);
        TopicTreeEntry temp;
        for(temp = topic; temp!=null; temp = temp.getParent()){
            D.addAll(temp.subNodes);
        }
        if(D.size()==0) return null; //没有目的节点
        System.out.println("Compute the tree for "+topic_name);
        System.out.println("所有源节点: ");
        for(Node s:S) System.out.print(s.id + " ");
        System.out.println("\n所有目的节点: ");
        for(Node d:D) System.out.print(d.id + " ");
        System.out.println();

        RoutingTree re = new RoutingTree();
        re.topics.add(topic_name);//聚合后的主题名



        int len = this.graph.allNodes.size();

        //依次计算路径
        Set<Path> T2 = new HashSet<>();//待求路径集
        Set<Path> T3 = new HashSet<>();//不可更改路径集
        for(Node s : S){
            for(Node d : D){
                //if(s.id==d.id)  continue;
                Path p = new Path(s.id,d.id,bandwidth,topic_name);
                System.out.println(this.YELLOW+"Find the widest path for " + s.id + "-" + d.id+this.WHITE);

                //初始化C
                Map<String,RoutingTree> A_Trees = new HashMap<>();
                for(String A_topic:Map_to.values()){
                    A_Trees.put(A_topic, this.topicTree.getTopicByName(A_topic).tree);
                }
                int C[][] = this.getReMatrix(T1, Map_to,A_Trees,p);

                if(!findWidestPath(C, len, p)){
                    T2.clear();
                    T3.clear();
                    T2.add(p);
                    if(!rePlan(T1,T2,T3,p.topic, Map_to,A_Trees)) return null;

                    //更新当前主题树已有路径
                    re.allPaths.clear();
                    System.out.println(this.RED + "重新规划后所有路径: ");
                    for(Path path:T1){
                        System.out.println(path);

                        //只返回当前主题路径//更新当前主题树已有路径
                        if(S.contains(G.getNodeById(path.s))&&D.contains(G.getNodeById(path.d))&&path.topic.equals(topic.getTopic())){
                            re.allPaths.add(path);
                        }
                    }
                    System.out.print(this.WHITE);
                    re.renewEdges(G);
                }
                else{
                    T1.add(p);
                    re.addPath(p,G);
                }

                System.out.println(this.YELLOW+"Compute a path: " + p+this.WHITE);
                System.out.println("=======================================================");
                //for(Integer i : p.path) System.out.print(i+" ");System.out.println();
                //System.out.println();

                //更新拓扑中容量
                //C = this.getReMatrix(T1, Map_to);
            }
        }
        return re;
    }
    Boolean pathChanged(Path path,String topic){
        TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(topic);
        for(Path path1:topicTreeEntry.tree.allPaths){
            if(path1.topic.equals(path.topic)&&path1.s==path.s&&path1.d==path.d){
                if(path1.path.size()==path.path.size()){
                    for(int i=0;i<path.path.size();i++){
                        if (path.path.get(i)!=path1.path.get(i)) return false;
                    }
                    return true;
                }
                return false;
            }
        }
        System.out.println("Error");
        return false;
    }
    int[][] getReMatrix(Set<Path> T1, Map<String, String> Map_to, Map<String, RoutingTree> A_Trees, Path aPath){
        RoutingTree tree = new RoutingTree();
        Set<String> allATopics = new HashSet<>();
        /*System.out.println("-----------------------------------------");
        System.out.println("求解冗余矩阵......");
        System.out.println("已有聚合主题: "+Map_to.keySet()+", 分别被聚合为: "+Map_to.values());*/
        for(Path path:T1){
            //System.out.println(path);
            if(Map_to.keySet().contains(path.topic)){
                //System.out.println("Belong to aggregated topic.....");
                allATopics.add(Map_to.get(path.topic));
                continue;
            }
            if(aPath!=null&&path.topic.equals(aPath.topic)&&path.s==aPath.s){
                //System.out.println("Same source and topic.....");
                continue;
            }
            tree.allPaths.add(path);
        }
        tree.renewEdges(this.graph);
        //allATopics.addAll(Map_to.values());
        for(String string:allATopics){
            RoutingTree routingTree = A_Trees!=null?A_Trees.get(string):this.topicTree.getTopicByName(string).tree;
            //System.out.println("聚合主题:"+string+"，聚合带宽:"+routingTree.bandWidth_forAggregated);
            //System.out.println("\t被聚合主题:"+routingTree.topics);
            for(Edge edge:routingTree.edgesInG){
                Edge e = new Edge();
                e.startNode = edge.startNode;
                e.endNode = edge.endNode;
                e.flow = routingTree.bandWidth_forAggregated;
                tree.edges.add(e);
            }
        }
        /*System.out.println("Result:");
        int C[][] = this.graph.getReMatrix(tree.edges);
        for(int m=0;m<C.length;m++){
            for(int n=0;n<C.length;n++) System.out.print(C[m][n]+" ");
            System.out.println();
        }
        System.out.println("-----------------------------------------");*/
        return this.graph.getReMatrix(tree.edges);
    }

    //求解聚合树——计算结束后,T1为可能重新规划后的全部路径（含聚合主题的路径）
    RoutingTree computeAggregatedTreeOf(TopicTreeEntry topic,  Graph G, Set<Path> T1, Map<String, String> Map_to){//计算经过聚合后topic主题下的路由树，T1为已计算路径集
        System.out.println("Compute the aggregated tree for "+topic.getTopic());
        if(!Map_to.isEmpty())System.out.println("With "+Map_to.keySet()+" aggregate to "+Map_to.values());
        Map<String, Set<Node>> pub=new HashMap<>();//主题——发布节点(topic-S)
        Map<String, Set<Node>> sub=new HashMap<>();//主题——目的地(topic-D)
        Map<String ,Integer> allTopics = new HashMap<>();//主题-带宽(topic-C)
        RoutingTree re = new RoutingTree();
        re.isAggregated = true;

        //统计所有发布主题以及他们的源S和目的D
        Queue<String> Q = new ArrayDeque<>();
        this.topicTree.getOrderedQueue(Q, topic);//当前主题为根的后序遍历序列
        for(String s:Q){
            TopicTreeEntry temp = this.topicTree.getTopicByName(s);
            if(temp.hasPubBode){
                TopicTreeEntry t;
                Set<Node> S = new HashSet<>();
                Set<Node> D = new HashSet<>();
                S.addAll(temp.pubNodes);//该主题的所有发布节点
                for(t = temp; t!=null; t = t.getParent()){//订阅该主题或祖先主题的订阅节点
                    D.addAll(t.subNodes);
                }
                if(D.size()>0) { //有节点订阅temp主题或它的父主题
                    //if(S.equals(D)) continue; //改了！！！
                    //for(Node node: S) if(D.contains(node)) D.remove(node);
                    allTopics.put(s,temp.bandwidth);
                    re.topics.add(temp.getTopic());
                    pub.put(s, S);
                    sub.put(s, D);
                }
            }
        }

        //if(pub.isEmpty()) return null;

        //打印S-D
        System.out.println("所有源节点及目标节点序列: ");
        for(String t:pub.keySet()){
            System.out.println("topic = " + t);
            System.out.println(" 所有源: ");
            for(Node s:pub.get(t)) System.out.print(" " + s.id);
            System.out.println();
            System.out.println(" 所有目的: ");
            for(Node d:sub.get(t)) System.out.print(" " + d.id);
            System.out.println();
        }

        Queue<String> orderedTopics = new PriorityQueue();
        PriorityQueue<Map.Entry<String, Integer>> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        priorityQueue.addAll(allTopics.entrySet());
        while (!priorityQueue.isEmpty()) {
            orderedTopics.add(priorityQueue.poll().getKey());
        }

        //统计聚合树上某条边的占用带宽
        int totalBand = 0;
        ArrayList<Path> allPaths = new ArrayList<>();
        //统计需要计算的路径
        for(String t : orderedTopics){
            for(Node s : pub.get(t)){
                //统计带宽
                TopicTreeEntry tt = this.topicTree.getTopicByName(t);
                int bandWidth=tt.getBandwidth();
                totalBand += bandWidth;
                for(Node d : sub.get(t)){
                    //if(s.id==d.id)  continue;
                    //计算路径
                    Path p = new Path(s.id,d.id,bandWidth,t);
                    allPaths.add(p);
                }
            }
        }
        re.bandWidth_forAggregated = totalBand;
        System.out.println("总带宽: "+totalBand);


        //初始化C——利用T1中的路径得到相应的edges，再求解剩余带宽矩阵
        Map<String,RoutingTree> A_Trees = new HashMap<>();
        for(String A_topic:Map_to.values()){
            A_Trees.put(A_topic, this.topicTree.getTopicByName(A_topic).tree);
        }
        int C[][] = this.getReMatrix(T1, Map_to,A_Trees,null);


        //依次计算路径

        //if(T1.size()<allPaths.size()&&traverse(G.getCaMatrix(),allPaths,0, this.graph.allNodes.size(), T1, totalBand)){
        if(traverse(G.getCaMatrix(),allPaths,0, T1, totalBand, Map_to, A_Trees)){//可以通过回溯聚合主题外的其他主题
            re.allPaths.addAll(allPaths);
            re.renewEdges(this.graph);

            return re;
        }
        //if(T1.size()<allPaths.size()) return null;//没算出来

        if(traverse(C,allPaths,0, totalBand)) {
            re.allPaths.addAll(allPaths);
            re.renewEdges(this.graph);

            return re;
        }

        return null;
    }
    public Boolean traverse(int C1[][], ArrayList<Path> allPaths, int deep, int totalBandWidth){
        if(allPaths.size()==deep){
            System.out.println("找到一个解......");
            for(Path path:allPaths) System.out.println("  "+path);
            return true;
        }

        Path path = allPaths.get(deep);
        System.out.println("==========================================================");
        System.out.println("In traverse（without replan)——当前待求路径: " + path.s + "-" + path.d + ", on topic " + path.topic);

        //带宽矩阵——减去前面路径必须占用的带宽
        int[][] W = this.getWeightMatrix_forA(C1,allPaths,deep,totalBandWidth);


        List<Edge> allEdges = new ArrayList<>();
        List<Edge> discount = new ArrayList<>();
        Path p;
        Set<Path> All = new HashSet<>();
        while((p = getAMinCostPath(W, allEdges, All, discount, path))!=null){
            All.add(p);
            System.out.println("选择路径:\n  " + p);

            path.path.clear();;
            path.path.addAll(p.path);
            if(traverse(C1, allPaths,deep+1, totalBandWidth)){
                return true;
            }
        }

        System.out.println("没有可遍历路径......");

        //this.backNum ++;
        return false;
    }
    Path getAMinCostPath(int[][] W, List<Edge> allEdges, Set<Path> All, List<Edge> discount, Path path){
        if(allEdges.size()!=0&&allEdges.size()== discount.size()) return null;

        Path p = new Path(path.s, path.d, path.C, path.topic);
        int max_discount = discount.size()+2 < allEdges.size() ? discount.size()+2 : allEdges.size();

        if(allEdges.size()!=0) jumpToNext(allEdges, All, discount, max_discount); //注意！！！

        int len = W.length;
        int[][] W1 = new int[len][len];
        for(int i=0;i<len;i++)
            for(int j=0;j<len;j++){
                W1[i][j]=W[i][j];
            }
        for(Edge edge:discount){
            W1[edge.startNode.id][edge.endNode.id] = Integer.MAX_VALUE;
        }

        while (!findShortestPath(W1,len, p)){
            System.out.println("Try one time ......");
            if(!jumpToNext(allEdges, All, discount, max_discount)) return null;

            for(int i=0;i<len;i++)
                for(int j=0;j<len;j++) W1[i][j]=W[i][j];
            for(Edge edge:discount) W1[edge.startNode.id][edge.endNode.id]=Integer.MAX_VALUE;
        }

        All.add(p);
        RoutingTree tree = new RoutingTree();
        for(Path path1:All) tree.addPath(path1, this.graph);
        for(Edge edge:tree.edgesInG) {
            if(!allEdges.contains(edge))
                allEdges.add(edge);
        }
        return p;
    }
    Boolean jumpToNext(List<Edge> allEdges, Set<Path> All, List<Edge> discount, int max_discount){
        //System.out.println("Jump to next situation......");
        //System.out.println("discount.size() = " + discount.size() + ", max_discount = " + max_discount);

        if(allEdges.size()==0) return false;
        if(discount.size()==0&&allEdges.size()>0){ //初始化
            discount.add(allEdges.get(0));
            Boolean f = true;
            for(Path path:All){
                List<Integer> p = path.path;
                int s= allEdges.get(0).startNode.id, d=allEdges.get(0).endNode.id;
                if(!p.contains(s) || p.indexOf(s) == p.size()-1 || p.get(p.indexOf(s)+1) != d){
                    f = false;
                    break;
                }
            }
            if(f) return true;
        }
        while(discount.size()<max_discount){
            Boolean f = false;
            if(allEdges.indexOf(discount.get(0))+discount.size() == allEdges.size()){//当前个数遍历结束
                int l = discount.size()+1;
                discount.clear();
                for(int i=0;i<l;i++) discount.add(allEdges.get(i));
            }
            else{
                int l = discount.size();
                int adjust = -1;
                for(int j=l-1;j>=0;j--){
                    if(allEdges.indexOf(discount.get(j))+l-j < allEdges.size()){
                        adjust = j;
                        break;
                    }
                }
                int s = allEdges.indexOf(discount.get(adjust)) + 1;
                for(int i = adjust;i<discount.size();i++,s++){
                    discount.set(i, allEdges.get(s));
                }
            }
            for(Path path:All){  //已有路径中的每条路径都包含discount中至少一条边
                f = false;
                for(Edge edge:discount){
                    List<Integer> p = path.path;
                    int s= edge.startNode.id, d=edge.endNode.id;
                    if(p.contains(s)&&p.indexOf(s)<p.size()-1&&p.get(p.indexOf(s)+1)==d){
                        f = true;
                        break;
                    }
                }
                if(!f) break;
            }
            if(!f) continue;
            else {
                /*System.out.println("All:" );
                for(Path path:All) System.out.println(path);
                System.out.println("allEdges:" );
                for(Edge edge:allEdges)System.out.print(edge.startNode.id + "--" +edge.endNode.id + ", ");
                System.out.println();
                System.out.println("discount: ");
                for(Edge edge:discount)System.out.print(edge.startNode.id + "--" +edge.endNode.id + ", ");
                System.out.println();*/
                return true;
            }
        }
        return false;
    }
    int[][] getWeightMatrix(int C1[][], int num, ArrayList<Path> allPaths, int deep, Path path){
        //带宽矩阵——减去前面路径必须占用的带宽
        RoutingTree tree = new RoutingTree();
        for(int i=0;i<deep;i++){
            Path path1 = allPaths.get(i);
            if(path1.topic.equals(path.topic)&&path1.s==path.s) continue;//同源同主题可以不减
            //System.out.println("减去路径: " + path1);
            tree.allPaths.add(path1);
        }
        tree.renewEdges(this.graph);
        int C[][] = this.graph.getReMatrix(C1, tree.edges, num);

        //权重矩阵——已占用边的权重置为 0，带宽不足的边权重置为 MAX_VALUE
        RoutingTree tree2 = new RoutingTree();
        for(int i=0;i<deep;i++) tree2.addPath(allPaths.get(i), this.graph);
        int W[][] = this.graph.getWeightCaMatrix();
        for(int i=0;i<this.graph.allNodes.size();i++)
            for(int j=0;j<this.graph.allNodes.size();j++) W[i][j] = C[i][j]>=path.C?W[i][j]:Integer.MAX_VALUE;
        for(Edge edge: tree2.edgesInG) {
            if(C[edge.startNode.id][edge.endNode.id]>=path.C)
                W[edge.startNode.id][edge.endNode.id] =0;
        }
        return W;
    }
    int[][] getWeightMatrix_forA(int C1[][], ArrayList<Path> allPaths, int deep, int C){
        //权重矩阵——已占用边的权重置为 0，带宽不足的边权重置为 MAX_VALUE
        RoutingTree tree2 = new RoutingTree();
        for(int i=0;i<deep;i++) tree2.addPath(allPaths.get(i), this.graph);
        int W[][] = this.graph.getWeightCaMatrix();
        for(int i=0;i<this.graph.allNodes.size();i++)
            for(int j=0;j<this.graph.allNodes.size();j++) W[i][j] = C1[i][j]>=C?W[i][j]:Integer.MAX_VALUE;
        for(Edge edge: tree2.edgesInG) {
            if(C1[edge.startNode.id][edge.endNode.id]>=C)
                W[edge.startNode.id][edge.endNode.id] =0;
        }
        return W;
    }
    public Boolean traverse(int C1[][], ArrayList<Path> allPaths, int deep, Set<Path> T, int totalBandWidth,
                            Map<String,String> Map_to,Map<String,RoutingTree> A_Trees){
        System.out.println("Traverse with replan......");
        /*for(int i=0;i< C1.length;i++){
            for(int j=0;j< C1.length;j++)
                System.out.print(C1[i][j]+" ");
            System.out.println();
        }*/
        if(allPaths.size()==deep){
            //对应聚合树
            String topic = allPaths.get(0).topic;
            RoutingTree routingTree = new RoutingTree();
            routingTree.isAggregated = true;
            routingTree.allPaths.addAll(allPaths);
            routingTree.bandWidth_forAggregated = totalBandWidth;
            routingTree.renewEdges(this.graph);
            //routingTree.topics.addAll();
            A_Trees.put(topic,routingTree);
            for(Path p:allPaths){
                //System.out.println(p);
                if(!Map_to.containsKey(p.topic))
                    Map_to.put(p.topic, topic);
            }

            Set<Path> T1 = new HashSet<>(T);
            Set<Path> T2 = new HashSet<>();
            Set<Path> T3 = new HashSet<>();

            Set<Path> Temp = new HashSet<>();
            Temp.addAll(T1);
            Temp.addAll(allPaths);
            int cc[][] = this.getReMatrix(Temp, Map_to,A_Trees,null);
            Temp.clear();
            for(Path path:T1){
                for (int i = 0; i < path.path.size()-1; i++){
                    int start=path.path.get(i);
                    int end=path.path.get(i+1);
                    if(cc[start][end]<0){
                        Temp.add(path);
                        break;
                    }
                }
            }
            T1.removeAll(Temp);
            T2.addAll(Temp);
            System.out.println("当前需回溯路径数量: "+Temp.size());

            T3.addAll(allPaths);
            if(rePlan(T1, T2, T3, null,Map_to,A_Trees)){//假设可以为没有聚合的主题安排替代路径
                //T.clear();
                //T.addAll(T1);
                T1.removeAll(allPaths);
                System.out.println("找到一个解......");
                for(Path path:T1) System.out.println("  "+path);

                return true;
            }
            else{
                //this.backNum ++;
                return false;
            }
        }

        Path path = allPaths.get(deep);
        System.out.println("==========================================================");
        System.out.println("In traverse——当前待求路径: " + path.s + "-" + path.d + ", on topic " + path.topic);

        //带宽矩阵——减去前面路径必须占用的带宽
        int[][] W=this.getWeightMatrix_forA(C1,allPaths,deep,totalBandWidth);


        List<Edge> allEdges = new ArrayList<>();
        List<Edge> discount = new ArrayList<>();
        Path p;
        Set<Path> All = new HashSet<>();
        while((p = getAMinCostPath(W, allEdges, All, discount, path))!=null){
            All.add(p);
            System.out.println("选择路径:\n  " + p);

            path.path.clear();;
            path.path.addAll(p.path);
            if(traverse(C1, allPaths,deep+1, T, totalBandWidth, Map_to, A_Trees)){
                return true;
            }
        }

        System.out.println("没有可遍历路径......");

        //this.backNum ++;
        return false;
    }

    //按（新增代价，路径长度）升序返回所有路径——用于求聚合树时
    ArrayList<Path> findAllPaths(int[][] C, Path path, Set<Edge> edges, int num, Set<Path> T3){//edges为已有路径占用的所有边,path为待求路径
        this.runtimes ++;

        System.out.println("求解所有路径: " + path);
        ArrayList<Path> re = new ArrayList<>();
        Map<Path, Integer> Q1 = new HashMap<>();
        Map<Path, Integer> Q2 = new HashMap<>();
        Boolean[] accessed = new Boolean[num];
        List<Integer> along = new LinkedList<>();
        int s= path.s, d= path.d;

        for (int i = 0; i < num; i++) {//初始化，并去掉不满足带宽的路径
            accessed[i] = false;
            for(int j=0;j<num;j++){
                if(C[i][j]< path.C) C[i][j] = 0;
            }
        }

        along.add(s);
        accessed[s] = true;
        getAPath(C,Q1,accessed,along, num, path, edges, T3); //Q1中为基于矩阵C求得的所有路径
        if(Q1.isEmpty()) return re;

        //按新增代价排序
        PriorityQueue<Map.Entry<Path, Integer>> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        priorityQueue.addAll(Q1.entrySet());

        int min_cost = priorityQueue.peek().getValue();
        while (!priorityQueue.isEmpty()) {
            //System.out.println("min_cost: " + min_cost);
            Path p = priorityQueue.poll().getKey();
            Q2.put(p, p.path.size());

            if(priorityQueue.isEmpty() || priorityQueue.peek().getValue()>min_cost){
                //按路径长度排序
                PriorityQueue<Map.Entry<Path, Integer>> priorityQueue2 = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
                priorityQueue2.addAll(Q2.entrySet());
                while (!priorityQueue2.isEmpty()) {
                    //System.out.println("算出一条路径: " + priorityQueue2.peek().getKey()+", cost = "+min_cost);
                    re.add(priorityQueue2.poll().getKey());

                }

                Q2.clear();
                if(!priorityQueue.isEmpty()) min_cost = priorityQueue.peek().getValue();
            }
        }

        return re;
    }
    void getAPath(int[][] C, Map<Path, Integer> Q, Boolean[] accessed, List<Integer> along, int num, Path path,Set<Edge> edges
            , Set<Path> T3){
        int temp = along.get(along.size()-1);
        for(int i=0;i<num;i++){
            if(C[temp][i]>0 && !accessed[i]){
                accessed[i]=true;
                along.add(i);

                System.out.println("当前路径: "+along);
                Path pp = new Path(along.get(0),along.get(along.size()-1),path.C, path.topic);
                pp.path.addAll(along);
                if (!bound(this.graph, pp, T3)) {//剪枝
                    System.out.println("已有路径: ");
                    for(Path path1:T3) System.out.println("  "+path1);
                    System.out.println("已有的部分节点路径满足剪枝条件，放弃该选项......" + pp);
                    accessed[i]=false;
                    along.remove(along.indexOf(i));
                    continue;
                }

                if(i==path.d) {
                    //System.out.println("求出一条路径: ");
                    //for(Integer p: along) System.out.print("  " + p);System.out.println();
                    Path p = new Path(along.get(0),path.d,path.C, path.topic);
                    p.path.clear();
                    p.path.addAll(along);
                    int cost = 0; Boolean flag;
                    for(int j=0;j<p.path.size()-1;j++){
                        flag=true;
                        int start = p.path.get(j);
                        int end = p.path.get(j+1);
                        for(Edge e : edges){
                            if(e.startNode.id==start && e.endNode.id==end){
                                flag = false;
                            }
                        }
                        if(flag) cost+=this.graph.getEdgeByNode(start,end).weight;
                    }
                    Q.put(p, cost); //cost为相对于edges新增的代价
                }
                else
                    getAPath(C,Q,accessed,along, num, path, edges, T3);

                accessed[i]=false;
                along.remove(along.indexOf(i));
            }
        }
    }

    Set<RoutingTree> merge(){//若干路由树的合并（破圈法）
        return null;
    }

    //在可回溯集合T1中的路径的基础上，为T2中的流寻找满足带宽的路径
    Boolean rePlan(Set<Path> T1, Set<Path> T2, Set<Path> T3, String topic, Map<String,String> Map_to,Map<String,RoutingTree> A_Trees){
        this.deep++; //回溯深度+1

        if(T2.size()==0){
            T1.addAll(T3);
            this.deep--;
            return true;
        }
        System.out.println("Need to rePlan......");

        if(this.deep>this.maxDeep) this.maxDeep = this.deep;
        System.out.println("当前回溯深度: " + this.deep);

        this.backNum++; //回溯次数+1

        //从T2中选择一条路径作为当前待求解的路径——优先选择和上一条路径一样主题的？
        Path maxP = null;
        int num = this.graph.allNodes.size();
        if(topic!=null)
            for(Path path : T2){
                if(topic.equals(path.topic)){
                    maxP = path;
                    break;
                }
            }
        if(maxP==null){//随便取一个
            maxP = T2.iterator().next();
            topic=maxP.topic;

        }
        System.out.println(this.RED+"当前规划路径: 主题 " + maxP.topic + ", " + maxP.s + " —— " + maxP.d + ", "+maxP+this.WHITE);

        //聚合主题被更改
        if(Map_to.keySet().contains(maxP.topic)){
            String t = Map_to.get(maxP.topic);
            System.out.println("回溯过程中，取消聚合主题 "+t+"......");
            Iterator<Map.Entry<String,String>> iterator=Map_to.entrySet().iterator();
            while(iterator.hasNext()){
                if(iterator.next().getValue().equals(t)) iterator.remove();
            }
        }


        Set<Path> temp_T1 = new HashSet<>();
        Set<Path> temp_T2 = new HashSet<>();
        Set<Path> temp_T3 = new HashSet<>();
        List<Integer> old_path = new ArrayList<>();//存储原路径，便于恢复
        old_path.addAll(maxP.path);

        //获取冗余带宽矩阵
        int C[][] =this.getReMatrix(T3, Map_to,A_Trees,maxP);


        for (int i = 0; i < num; i++) {//初始化，并去掉不满足带宽的路径
            for(int j=0;j<num;j++){
                if(C[i][j]< maxP.C) C[i][j] = 0;
            }
        }

        //直接遍历可选路径or按某个限制条件遍历？——all中的路径按（不占用反向路径，瓶颈带宽降序）排序
        List<Edge> allEdges = new ArrayList<>();
        List<Edge> discount = new ArrayList<>();
        Set<Path> All = new HashSet<>(); //所有已遍历路径
        Path path;
        while ((path = getAWidestPath(C, allEdges, All, discount, maxP))!=null){//遍历所有可选路径？？

            /*if(!noCircle(path, T3)){
                System.out.println("求得的路径与已有路径中同主题路径间有环，放弃......");
                continue; //有环
            }*/

            temp_T1.clear();temp_T1.addAll(T1);
            temp_T2.clear();temp_T2.addAll(T2);
            temp_T3.clear();temp_T3.addAll(T3);
            //注意！！！！
            temp_T2.remove(maxP);
            temp_T3.add(maxP);

            //System.out.println("为待规划路径选择的结果: "+ path);

            /*if (!bound(this.graph, path, T3)) {//剪枝
                System.out.println("选择的解——" + path +", 满足剪枝条件，放弃该选项......");
                continue;
            }*/

            System.out.println(this.RED + "为当前路径选择的新路径为: " + path + this.WHITE);
            //注意！！！！
            maxP.path.clear();
            maxP.path.addAll(path.path);


            //根据选择的结果，找到反向链路被占用的其他路径放入T2，进行后续回溯
            Set<Path> all = new HashSet<>(temp_T1);
            all.addAll(temp_T3);
            int[][] temp_C=this.getReMatrix(all, Map_to,A_Trees,null);
            reNew(temp_T1, temp_T2, maxP, temp_C);
            //reNew(temp_T1, temp_T2, maxP);
            System.out.println(this.deep+ "按新路径renew以后，所有需要规划的路径(T2)数量: "+temp_T2.size());
            //for(Path p: temp_T2) System.out.println("  " + p);

            //选择当前路径后，回溯成功
            if(rePlan(temp_T1, temp_T2, temp_T3,topic,Map_to,A_Trees)){
                this.deep--;

                T1.clear();
                T1.addAll(temp_T1); //更新暂时无需规划的路径为已有所有路径，并返回
                return true;
            }
        }

        //还原选择规划的路径
        maxP.path.clear();
        maxP.path.addAll(old_path);

        System.out.println("RePlan fail");

        this.deep--;

        return false;
    }
    Path getAWidestPath(int[][] C,  List<Edge> allEdges, Set<Path> All, List<Edge> discount, Path path){
        System.out.println("Get a Widest Path......");
        int len = C.length;
        if(allEdges.size()!=0&&allEdges.size()== discount.size()) return null;

        Path p = new Path(path.s, path.d, path.C, path.topic);
        int max_discount = discount.size()+2 < allEdges.size() ? discount.size()+2 : allEdges.size();

        if(allEdges.size()!=0)
            jumpToNext(allEdges, All, discount, max_discount);
        int[][] C1 = new int[len][len];
        for(int i=0;i<len;i++)
            for(int j=0;j<len;j++){
                C1[i][j]=C[i][j];
            }
        for(Edge edge:discount){
            C1[edge.startNode.id][edge.endNode.id] = 0;
        }

        while (!findWidestPath(C1,len, p)){
            if(!jumpToNext(allEdges, All, discount, max_discount)) return null;

            for(int i=0;i<len;i++)
                for(int j=0;j<len;j++) C1[i][j]=C[i][j];
            for(Edge edge:discount) C1[edge.startNode.id][edge.endNode.id]=0;
        }

        All.add(p);
        RoutingTree tree = new RoutingTree();
        for(Path path1:All) tree.addPath(path1, this.graph);
        for(Edge edge:tree.edgesInG) {
            if(!allEdges.contains(edge))
                allEdges.add(edge);
        }
        return p;
    }

    //判断path是否与T3中的已有路径构成环
    private boolean noCircle(Path path, Set<Path> T3) {//判断与T3中同主题路径间是否有环
        List<Integer> p1 = path.path;
        for(Path path2:T3){
            if(!path2.topic.equals(path.topic) || path2.s!=path.s) continue;

            List<Integer> p2 = path2.path;
            for(int i=0;i<this.graph.allNodes.size();i++){
                for(int j=0;j<this.graph.allNodes.size();j++){
                    if(i==j) continue;
                    if(p1.contains(i)&&p1.contains(j)&&p2.contains(i)&&p2.contains(j)){
                        if(p1.indexOf(i)==p2.indexOf(i)&&p1.indexOf(j)==p2.indexOf(j)){
                            for(int m=p1.indexOf(i)+1;m<p1.indexOf(j);m++){
                                if(p1.get(m)!=p2.get(m)) return false;
                            }
                        }
                        else return false;
                    }
                }
            }
        }
        return true;
    }

    //在带宽矩阵C的基础上为待求路径path寻找最宽路径
    Boolean findWidestPath(int[][] C,int len, Path path){ //在不占用T3中反向路径的基础上求最宽路径

        /*System.out.println("Find widest path .......");
        for(int m=0;m<C.length;m++){
            for(int n=0;n<C.length;n++)
            System.out.print(C[m][n] + " ");
            System.out.println();
        }*/
        if(path.s==path.d){
            path.path.add(path.s);
            return true;
        }

        this.runtimes ++;

        int s= path.s, d= path.d;
        Boolean[] sure = new Boolean[len];
        int[] width = new int[len];
        int[] pre = new int[len];

        for (int i = 0; i < len; i++){//去掉不符合带宽的链路
            for(int j=0; j<len;j++){
                if(C[i][j]<path.C) C[i][j] = 0;
            }
        }
        for (int i = 0; i < len; i++) {
            width[i] = C[s][i];
            if(width[i]>0)  pre[i] = s;
            sure[i] = false;
        }

        //计算s到其他所有节点路径
        for(int num=0;num<len;num++){
            int max_i = findMax(width,len,sure,true);
            if(max_i >= 0)
                sure[max_i] = true;
            else break;
            if(max_i==path.d)
                break;
            renewWidth(C,len,max_i,width,pre,true);
            //System.out.println("max_i=" + max_i);
            //for(int m=0;m<len;m++)System.out.print(width[m] + " ");
            //System.out.println();
            //for(int m=0;m<len;m++)System.out.print(sure[m] + " ");
            //System.out.println();
        }

        //记录s到d的路径
        if(!sure[d]){
            //System.out.println("Can't find any path......");
            return false;
        }
        List<Integer> t = new ArrayList<>();
        for(int j=d;j!=s;j=pre[j]){
            t.add(j);
        }
        path.path.clear();
        path.path.add(s);
        for (int i = t.size()-1; i >= 0; i--) {
            path.path.add(t.get(i));
        }
        //System.out.println("Find a path: "+path);
        return true;
    }
    int findMax(int[] s, int len, Boolean sure[], Boolean flag){//flag用于找最大值还是最小值
        int max=-1,temp;
        if(flag) {//选大的
            temp = 0;
            for (int i = 0; i < len; i++) {
                if (s[i] > temp && !sure[i]) {
                    temp = s[i];
                    max = i;
                }
            }
        }
        else{
            temp=Integer.MAX_VALUE;
            for (int i = 0; i < len; i++) {
                if (s[i] < temp && !sure[i]) {
                    temp = s[i];
                    max = i;
                }
            }
        }
        return max;
    }
    void renewWidth(int[][] C, int len, int max_i, int[] width, int[] pre, Boolean flag){
        if(flag)
            for(int i=0;i<len;i++){
                int by = C[max_i][i]>width[max_i]?width[max_i]:C[max_i][i];
                if(by>width[i]){
                    pre[i] = max_i;
                    width[i] = by;
                }
            }
        else
            for(int i=0;i<len;i++){
                if(C[max_i][i]==Integer.MAX_VALUE) continue;
                if((C[max_i][i]+width[max_i]) < width[i]){
                    pre[i] = max_i;
                    width[i] = C[max_i][i]+width[max_i];
                }
            }
    }

    //在带宽矩阵C的基础上为待求路径path寻找跳数最少的路径
    Boolean findShortestPath(int[][] W,int len, Path path){ //在不占用T3中反向路径的基础上求最短路径
        System.out.println("Find shortest path .......");

        if(path.s==path.d){
            path.path.add(path.s);
            return true;
        }

        this.runtimes ++;

        int s= path.s;
        Boolean[] sure = new Boolean[len];
        int[] length = new int[len];
        int[] pre = new int[len];

        for (int i = 0; i < len; i++) {
            length[i] = W[s][i];
            if(length[i]<Integer.MAX_VALUE)  pre[i] = s;
            sure[i] = false;
        }

        //计算s到其他所有节点路径
        for(int num=0;num<len;num++){
            /*System.out.print("sure = ");
            for(int i=0;i<len;i++)System.out.print(sure[i]+" ");System.out.println();
            System.out.println("pre = ");
            for(int i=0;i<len;i++)System.out.print(pre[i]+" ");System.out.println();*/
            int max_i = findMax(length,len,sure,false);
            if(max_i >= 0)
                sure[max_i] = true;
            else break;
            if(max_i==path.d)
                break;
            renewWidth(W,len,max_i,length,pre,false);
        }

        //记录s到d的路径
        if(!sure[path.d]){
            System.out.println("Can't find any path......");
            return false;
        }
        List<Integer> t = new ArrayList<>();
        for(int j=path.d;j!=s;j=pre[j]){
            t.add(j);
        }
        path.path.clear();
        path.path.add(s);
        for (int i = t.size()-1; i >= 0; i--) {
            path.path.add(t.get(i));
        }
        System.out.println("Find a path: "+path);
        return true;
    }

    //按路径(瓶颈带宽降序, 路径长度升序）返回所有路径(在不占用T3中反向路径的基础上求满足带宽需求的所有路径)
    Queue<Path> findAllPaths(Graph G, Path path, Set<Path> T3){
        this.runtimes ++;

        //System.out.println("为路径: " + path.s +"--"+ path.d + " ,on topic " + path.topic+", 求得所有路径......");

        Queue<Path> re = new LinkedList<>();
        Map<Path, Integer> Q1 = new HashMap<>();
        Map<Path, Integer> Q2 = new HashMap<>();
        int s= path.s;
        int num = G.allNodes.size();
        Boolean[] accessed = new Boolean[num];
        List<Integer> along = new LinkedList<>();

        //初始化
        RoutingTree tree = new RoutingTree();
        for(Path p:T3){
            if(p.topic.equals(path.topic)&&p.s== path.s) continue;
            tree.addPath(p,this.graph);
        }
        tree.renewEdges(this.graph);
        int C[][] =this.graph.getReMatrix(tree.edges);
        for (int i = 0; i < num; i++) {//初始化，并去掉不满足带宽的路径
            accessed[i] = false;
            for(int j=0;j<num;j++){
                if(C[i][j]< path.C) C[i][j] = 0;
            }
        }

        //求解基于矩阵C的path的所有可选路径（along为经过的节点数组，num为拓扑中节点数）
        along.add(s);
        accessed[s] = true;
        getAPath(C, Q1, accessed, along, num, path, Integer.MAX_VALUE);

        PriorityQueue<Map.Entry<Path, Integer>> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        priorityQueue.addAll(Q1.entrySet());
        ArrayList<Path> temp = new ArrayList<>();
        ArrayList<Path> temp1 = new ArrayList<>();

        if(priorityQueue.isEmpty()) return re;
        int min_BottleNeck = priorityQueue.peek().getValue();
        while (!priorityQueue.isEmpty()) {
            //System.out.println("min_cost: " + min_BottleNeck);
            Path p = priorityQueue.poll().getKey();
            Q2.put(p, p.path.size());

            if(priorityQueue.isEmpty() || priorityQueue.peek().getValue()>min_BottleNeck){
                //按路径长度排序
                PriorityQueue<Map.Entry<Path, Integer>> priorityQueue2 = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
                priorityQueue2.addAll(Q2.entrySet());
                while (!priorityQueue2.isEmpty()) {
                    //System.out.println("瓶颈带宽: " + min_BottleNeck + ", 长度: " + priorityQueue2.peek().getValue() + ", " + priorityQueue2.peek().getKey());
                    temp1.add(priorityQueue2.poll().getKey());
                }
                for(int i=temp1.size()-1;i>=0;i--) temp.add(temp1.get(i));
                temp1.clear();

                Q2.clear();
                if(!priorityQueue.isEmpty()) min_BottleNeck = priorityQueue.peek().getValue();
            }
        }
        for(int i=temp.size()-1;i>=0;i--) re.add(temp.get(i));//返回最小冗余带宽降序排序的结果

        return re;
    }
    void getAPath(int[][] C, Map<Path, Integer> Q, Boolean[] accessed, List<Integer> along, int num, Path path, int min){
        //along为访问路径，num为节点数，temp为当前访问节点，dst为待求路径终点，min为源s到temp路径中的瓶颈带宽
        int temp = along.get(along.size()-1);
        int src = path.s, dst=path.d, bandwidth=path.C;
        for(int i=0;i<num;i++){
            if(C[temp][i]>0 && !accessed[i]){
                accessed[i]=true;
                along.add(i);

                if(i==dst) {
                    //System.out.println("求出一条路径: ");
                    //for(Integer p: along) System.out.print("  " + p);System.out.println();
                    Path p = new Path(src,dst,bandwidth, path.topic);
                    p.path.clear();
                    p.path.addAll(along);
                    Q.put(p, C[temp][i] < min?C[temp][i] : min); //min为瓶颈带宽
                }
                else
                    getAPath(C,Q,accessed,along, num, path, C[temp][i] < min?C[temp][i] : min);

                accessed[i]=false;
                along.remove(along.indexOf(i));
            }
        }
    }

    //根据选择的路径Path，找到T1中反向路径被占用的其他路径放入T2，进行后续回溯(如果选择的路径是空闲路径，则不会引入新的被规划流路径)
    void reNew(Set<Path> T1, Set<Path> T2, Path path){ //根据T1中路径不与T3冲突，T2中路径与T3冲突的原则更新T1和T2
        System.out.println("遍历T1中与选择路径冲突的路径......");
        Integer start,end;
        List temp_path;
        Boolean flag;
        Set<Path> Temp = new HashSet<>();
        for(Path p : T1){
            if(p.s== path.s && p.topic.equals(path.topic))    continue;
            flag = false;
            for (int i = 0; i < p.path.size()-1; i++){
                start=p.path.get(i);
                end=p.path.get(i+1);
                temp_path = path.path;
                if(temp_path.contains(start) && temp_path.indexOf(start)+1<temp_path.size() && temp_path.get(temp_path.indexOf(start)+1)==end){
                    System.out.println( "  " + p + ", 与待选路径冲突，需要加入T2，重新规划......");

                    flag = true;
                    break;
                }
            }
            if(flag){
                Temp.add(p);
            }
        }
        T1.removeAll(Temp);
        T2.addAll(Temp);
    }
    void reNew(Set<Path> T1, Set<Path> T2, Path path, int C[][]){ //根据T1中路径不与T3冲突，T2中路径与T3冲突的原则更新T1和T2
        System.out.println("遍历T1中与选择路径冲突的路径......");
        Integer start,end;
        Boolean flag;
        Set<Path> Temp = new HashSet<>();
        //int C[][] = this.graph.getReMatrix(edges);
        /*for(int i=0;i<C.length;i++){
            for(int j=0;j<C.length;j++)
                System.out.print(C[i][j]+" ");
            System.out.println();
        }*/
        for(Path p : T1){
            if(p.s== path.s && p.topic.equals(path.topic))    continue;
            flag = false;
            for (int i = 0; i < p.path.size()-1; i++){
                start=p.path.get(i);
                end=p.path.get(i+1);
                if(C[start][end]<0){
                    System.out.println( "  " + p + ", 与待选路径冲突，需要加入T2，重新规划......");
                    flag = true;
                    break;
                }
            }
            if(flag){
                Temp.add(p);
            }
        }
        T1.removeAll(Temp);
        T2.addAll(Temp);
    }

    //剪枝——在已确定路径集合T3的基础上新增aPath路径是否破坏节点的最低订阅发布需求
    Boolean bound(Graph G, Path aPath, Set<Path> T3){//在已确定路径集合T3的基础上新增aPath路径是否破坏节点的最低订阅发布需求
        int[][] C = G.getCaMatrix();  //带宽容量矩阵

        //减去转发带宽
        RoutingTree rt = new RoutingTree();
        rt.allPaths.addAll(T3);
        rt.renewEdges(this.graph);
        rt.addPath(aPath,this.graph);
        for(Edge edge:rt.edges){//把当前路径也算进去
            if(edge.s!=edge.startNode.id){//不是发布节点出发的流占用的带宽就是转发占用的带宽
                C[edge.startNode.id][edge.endNode.id]-=edge.flow;
            }
        }
        //判断是否满足发布带宽
        List<Integer> ca = new ArrayList<>();
        List<Integer> bandwidth = new ArrayList<>();
        for(Node node : G.allNodes) {
            if (node.hasPub) {//节点有发布主题
                //统计所有需要发出的主题
                for (String name : node.getAllPubTopics()) {//对有接收节点的发布主题统计发布带宽需求
                    Boolean flag = false;
                    TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(name);
                    for(TopicTreeEntry temp=topicTreeEntry;temp!=null;temp = temp.getParent()){
                        if(temp.hasSubBode){
                            flag = true;
                            break;
                        }
                    }
                    if (flag){
                        bandwidth.add(topicTreeEntry.getBandwidth());
                    }
                }
                //统计节点所有的出边带宽
                for (int i = node.getId(), j = 0; j < G.allNodes.size(); j++) {
                    if (C[i][j] > 0) ca.add(C[i][j]);
                }

                int allD=0,allC=0;
                for(Integer d : bandwidth)  allD+=d;
                for(Integer c : ca)  allC+=c;
                if(allC<allD){
                    System.out.println("节点 " + node.id + "，出边总容量: " + allC + ", 发布总需求: " + allD);
                    return false;//总容量C小于总需求D
                }

                if (!contained(ca, bandwidth, 0)) {
                    System.out.println("节点 " + node.id + " 的发布需求: " + bandwidth + ", 无法被已有带宽"+ca+"满足...... ");
                    return false;
                }
                ca.clear();
                bandwidth.clear();
            }
        }


        //减去为了转发而接收流占用的带宽
        C = G.getCaMatrix();
        for(Edge edge:rt.edges){
            TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(edge.topic);

            Set<Node> allDst = new HashSet<>();
            for(TopicTreeEntry temp=topicTreeEntry;temp!=null;temp = temp.getParent()){
                allDst.addAll(temp.getSubNodes());
            }

            //不是作为订阅节点而接收的流占用的带宽需要减去
            if(!allDst.contains(this.graph.getNodeById(edge.endNode.id))){
                C[edge.startNode.id][edge.endNode.id]-=edge.flow;
            }
        }
        //判断是否满足订阅带宽
        for(Node node : G.allNodes){
            if(node.hasSub){
                //统计所有接收的主题
                Set<String> allTopics = new HashSet<>();
                for(String name : node.getAllSubTopics()){
                    TopicTreeEntry topicTreeEntry = this.topicTree.getTopicByName(name);
                    Queue<String> Q = new ArrayDeque<>();//topicTreeEntry的所有子主题
                    this.topicTree.getOrderedQueue(Q, topicTreeEntry);
                    allTopics.addAll(Q);

                }
                for(String name : allTopics){
                    TopicTreeEntry temp = this.topicTree.getTopicByName(name);
                    for(int i=0;i<temp.pubNodes.size();i++){
                        bandwidth.add(temp.getBandwidth());
                    }
                }
                //统计节点所有的入边带宽
                for(int i=node.getId(),j=0; j<G.allNodes.size();j++){
                    if(C[j][i]>0) ca.add(C[j][i]);
                }

                int allD=0,allC=0;
                for(Integer d : bandwidth)  allD+=d;
                for(Integer c : ca)  allC+=c;
                if(allC<allD){
                    System.out.println(ca);
                    System.out.println(bandwidth);
                    System.out.println("节点 " + node.id + "，入边总容量: " + allC + ", 订阅总需求: " + allD);
                    return false;//总容量C小于总需求D
                }

                if(!contained(ca, bandwidth,0)){
                    System.out.println("节点 " + node.id + " 的订阅需求: " + bandwidth + ", 无法被已有带宽"+ca+"满足...... ");
                    return false;
                }
                ca.clear();
                bandwidth.clear();
            }
        }

        return true;
    }
    Boolean contained(List<Integer> C, List<Integer> D, int num){ //容量C是否能满足需求D,num指向当前规划的D中元素
        if(num==D.size()) return true;

        int temp = D.get(num);
        for(int i=0; i<C.size();i++){
            int c=C.get(i);
            if(c>=temp){
                C.set(i,c-temp);
            }
            if(contained(C,D,num+1))  return true;
            else{
                C.set(i,c);
            }
        }

        return false;
    }
}
