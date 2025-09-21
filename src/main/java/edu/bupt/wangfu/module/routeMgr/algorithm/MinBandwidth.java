package edu.bupt.wangfu.module.routeMgr.algorithm;

import edu.bupt.wangfu.module.routeMgr.util.Graph;
import edu.bupt.wangfu.module.routeMgr.util.Node;
import edu.bupt.wangfu.module.routeMgr.util.Path;
import edu.bupt.wangfu.module.routeMgr.util.RoutingTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;

import java.util.*;

public class MinBandwidth {
    public int SolNum=0;
    public int runtimes=0;

    public TopicTree topicTree;
    public Graph Topo;
    private Queue<String> allTopics = new ArrayDeque<>();
    private Map<String, Set<Node>> pub=new HashMap<>();//主题——发布节点(topic-S)
    private Map<String, Set<Node>> sub=new HashMap<>();//主题——目的地(topic-D)
    private ArrayList<Path> toSolve = new ArrayList<>();

    //public int minCost=Integer.MAX_VALUE;
    //public RoutingTree bestSol = new RoutingTree();

    public int MaxReBandwidth=-1;
    public RoutingTree bandwidth_bestSol = new RoutingTree();


    public  MinBandwidth(TopicTree t, Graph g){
        this.topicTree = t;
        this.Topo = g;
        this.topicTree.getCengXuQueue(this.allTopics);
    }

    public int findMaxReBandwidthSol(){
        System.out.println("\n\n==============================================================================");
        System.out.println("求解带宽最优解......");
        System.out.println("==============================================================================");
        long startTime = System.currentTimeMillis();

        for(String topic:this.allTopics){
            TopicTreeEntry temp = this.topicTree.getTopicByName(topic);
            if(temp.hasPubBode){
                Set<Node> S = new HashSet<>();
                Set<Node> D = new HashSet<>();
                S.addAll(temp.pubNodes);//该主题的所有发布节点
                for(TopicTreeEntry t = temp; t!=null; t = t.getParent()){//订阅该主题或祖先主题的订阅节点
                    D.addAll(t.subNodes);
                }
                if(D.size()>0) { //有节点订阅temp主题或它的父主题
                    this.pub.put(topic, S);
                    this.sub.put(topic, D);
                    //System.out.println("主题: " + topic + ", 源、目的: ");
                    for(Node s:S){
                        for(Node d:D){
                            if(s.id==d.id) continue;
                            //System.out.println(s.id + " " + d.id);
                            Path path = new Path(s.id,d.id,temp.bandwidth,topic);
                            this.toSolve.add(path);
                        }
                    }
                }
            }
        }

        System.out.println("待求路径条数: " + this.toSolve.size());

        traverse(0);

        long endTime = System.currentTimeMillis();
        long usedTime = (endTime-startTime);
        System.out.println("==================================================================");
        System.out.println("求解最优解耗时: " + usedTime + " ms");
        System.out.println("遍历可行方案个数: "+ this.SolNum);
        System.out.println("关键语句（函数）执行次数: "+ this.runtimes);

        if (this.MaxReBandwidth==-1) return this.MaxReBandwidth;

        System.out.println("总代价为: "+ this.bandwidth_bestSol.getCost(this.Topo));
        System.out.println("选择路径上的最小冗余带宽为: "+ this.bandwidth_bestSol.getMinReBandwidth(this.Topo));
        System.out.println("==================================================================");
        System.out.println("冗余带宽最优解如下:");
        for(Path path:this.bandwidth_bestSol.allPaths) System.out.println(path);


        /*System.out.println("==================================================================");
        System.out.println("代价最优解如下...............................");
        System.out.println("选择路径上的最小冗余带宽为: "+ this.bestSol.getMinReBandwidth(this.Topo));
        System.out.println("总代价为: "+ this.bestSol.getCost(this.Topo));
        System.out.println("最优解为: ");
        for(Path path:this.bestSol.allPaths) System.out.println(path);*/


        return this.MaxReBandwidth;
    }

    public void traverse(int num){
        //System.out.println("当前回溯深度: " + num);
        RoutingTree rt = new RoutingTree();
        for(Path path:this.toSolve.subList(0,num))
            rt.addPath(path,this.Topo);
        //rt.renewEdges(this.Topo);

        if(this.toSolve.size()==num) {
            this.SolNum ++;

            int minReBandwidth = rt.getMinReBandwidth(this.Topo);
            //System.out.println("找到一个解，最小冗余带宽为: " + minReBandwidth);
            if(minReBandwidth>this.MaxReBandwidth) {
                this.MaxReBandwidth = minReBandwidth;
                for(Path path:this.toSolve)
                    this.bandwidth_bestSol.addPath(path,this.Topo);
                System.out.println("更新(冗余带宽)最优解: " + minReBandwidth);
                //for(Path path:this.toSolve) System.out.println(path);
            }

            return;
        }

        Path path = this.toSolve.get(num);//待求路径
        Set<Path> T3 = new HashSet<>();
        for(int i=0;i<num;i++) T3.add(this.toSolve.get(i));
        Queue<Path> all = this.findAllPaths(this.Topo,path,T3);
        if(all.isEmpty()){
            //System.out.println("找不到路径......");
            return;
        }
        else{
            //System.out.println(path.s + "-" + path.d + ", on topic " + path.topic +"所有可选路径: ");
            //for(Path p:all) System.out.println(p);
        }
        while (!all.isEmpty()){
            Path temp = all.poll();
            path.path.clear();;
            path.path.addAll(temp.path);

            //剪枝
            RoutingTree rt2 = new RoutingTree();
            rt2.edgesInG.addAll(rt.edgesInG);
            rt2.edges.addAll(rt.edges);
            rt2.allPaths.addAll(rt.allPaths);
            rt2.addPath(path,this.Topo);
            int minReBandwidth = rt2.getMinReBandwidth(this.Topo);
            if(minReBandwidth<=this.MaxReBandwidth){
                //System.out.println("当前最小冗余带宽: " + minReBandwidth + " , 小于等于已有最大最小冗余带宽: " + this.MaxReBandwidth + ", 剪枝......");
                continue;
            }


            traverse(num+1);
        }
    }

    Queue<Path> findAllPaths(Graph G, Path path, Set<Path> T3){ //在不占用T3中反向路径的基础上求满足带宽需求的所有路径
        this.runtimes ++;

        Queue<Path> re = new LinkedList<>();
        Map<Path, Integer> Q = new HashMap<>();
        int s= path.s, d= path.d;
        int num = G.allNodes.size();
        Boolean[] accessed = new Boolean[num];
        List<Integer> along = new LinkedList<>();

        //初始化
        RoutingTree tree = new RoutingTree();
        for(Path p:T3){
            if(p.topic.equals(path.topic)&&p.s== path.s) continue;
            tree.addPath(p,this.Topo);
        }
        int[][] C = this.Topo.getReMatrix(tree.edges);
        for (int i = 0; i < num; i++) {//初始化，并去掉不满足带宽的路径
            accessed[i] = false;
            for(int j=0;j<num;j++){
                if(C[i][j]< path.C) C[i][j] = 0;
            }
        }

        along.add(s);
        accessed[s] = true;
        getAPath(C,Q,accessed,along, num, s, d, Integer.MAX_VALUE, path.C, path.topic); //所有路径（使用了or没使用T1反向路径的路径）
        PriorityQueue<Map.Entry<Path, Integer>> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        priorityQueue.addAll(Q.entrySet());
        while (!priorityQueue.isEmpty()) {//按最小冗余带宽排序
            //System.out.println(priorityQueue.peek());
            re.add(priorityQueue.poll().getKey());
        }

        return re;
    }
    void getAPath(int[][] C, Map<Path, Integer> Q, Boolean[] accessed, List<Integer> along, int num, int temp,int dst, int min,int bandwidth, String t){
        //System.out.print("继续规划路径 for:");
        //for(Integer p: along) System.out.print("  " + p);System.out.println();
        //along为访问路径，num为节点数，temp为当前访问节点，dst为待求路径终点，min为源s到temp路径中的瓶颈带宽
        for(int i=0;i<num;i++){
            if(C[temp][i]>0 && !accessed[i]){
                accessed[i]=true;
                along.add(i);
                if(i==dst) {
                    //System.out.println("求出一条路径: ");
                    //for(Integer p: along) System.out.print("  " + p);System.out.println();
                    Path p = new Path(along.get(0),dst,bandwidth,t);
                    p.path.clear();
                    p.path.addAll(along);
                    Q.put(p, C[temp][i] < min?C[temp][i] : min); //min为瓶颈带宽
                }
                getAPath(C,Q,accessed,along, num,i, dst, C[temp][i] < min?C[temp][i] : min,bandwidth,t);
                accessed[i]=false;
                along.remove(along.indexOf(i));
            }
        }
    }

}
