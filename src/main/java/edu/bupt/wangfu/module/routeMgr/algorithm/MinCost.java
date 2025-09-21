package edu.bupt.wangfu.module.routeMgr.algorithm;

import edu.bupt.wangfu.module.routeMgr.util.*;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;

import java.util.*;

public class MinCost {
    public int SolNum=0;
    public int runtimes=0;

    public TopicTree topicTree;
    public Graph Topo;
    private Queue<String> allTopics = new ArrayDeque<>();
    private Map<String, Set<Node>> pub=new HashMap<>();//主题——发布节点(topic-S)
    private Map<String, Set<Node>> sub=new HashMap<>();//主题——目的地(topic-D)
    private ArrayList<Path> toSolve = new ArrayList<>();

    public int minCost=Integer.MAX_VALUE;
    public RoutingTree bestSol = new RoutingTree();

    public int MaxReBandwidth=-1;
    public RoutingTree bandwidth_bestSol = new RoutingTree();


    public  MinCost(TopicTree t, Graph g){
        this.topicTree = t;
        this.Topo = g;
        this.topicTree.getCengXuQueue(this.allTopics);
    }

    public int findMinCostSol(){
        System.out.println("\n\n==============================================================================");
        System.out.println("求解代价最优解......");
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

        Map<String, int[][]> allMatrix = new HashMap<>();
        traverse(0, this.Topo.getCaMatrix(), allMatrix);

        long endTime = System.currentTimeMillis();
        long usedTime = (endTime-startTime);
        System.out.println("==================================================================");
        System.out.println("求解最优解耗时: " + usedTime + " ms");
        System.out.println("遍历可行方案个数: "+ this.SolNum);
        System.out.println("关键语句（函数）执行次数: "+ this.runtimes);

        if (this.minCost==Integer.MAX_VALUE) return this.minCost;

        System.out.println("总代价为: "+ this.bestSol.getCost(this.Topo));
        System.out.println("选择路径上的最小冗余带宽为: "+ this.bestSol.getMinReBandwidth(this.Topo));
        System.out.println("==================================================================");
        System.out.println("代价最优解如下:");
        for(Path path:this.bestSol.allPaths) System.out.println(path);


        /*System.out.println("==================================================================");
        System.out.println("冗余带宽最优解如下...............................");
        System.out.println("选择路径上的最小冗余带宽为: "+ this.bandwidth_bestSol.getMinReBandwidth(this.Topo));
        System.out.println("总代价为: "+ this.bandwidth_bestSol.getCost(this.Topo));
        System.out.println("最优解为: ");
        for(Path path:this.bandwidth_bestSol.allPaths) System.out.println(path);*/

        return this.minCost;
    }

    public void traverse(int deep, int C1[][], Map<String, int[][]> allMatrix){
        //System.out.println("已有路径: ");
        RoutingTree rt = new RoutingTree();
        for(int a=0;a<deep;a++){
            //System.out.println("\t"+this.toSolve.get(a));
            rt.addPath(this.toSolve.get(a),this.Topo);
        }

        if(this.toSolve.size()==deep) {
            this.SolNum ++;

            int cost = rt.getCost(this.Topo);
            //System.out.println("找到一个解，代价为: " + cost);
            if(cost<this.minCost) {
                this.minCost = cost;
                this.bestSol.allPaths.clear();
                this.bestSol.allPaths.addAll(this.toSolve);
                this.bestSol.renewEdges(this.Topo);
                //System.out.println("更新(代价)最优解代价为: " + cost);
                //for(Path path:this.toSolve) System.out.println(path);
            }

            return;
        }

        Path path = this.toSolve.get(deep);//待求路径
        //带宽矩阵——减去前面路径必须占用的带宽
        int[][] W=this.getWeightMatrix(C1,this.Topo.allNodes.size(),this.toSolve,deep,path);
        if(allMatrix.containsKey(path.topic+" " + path.s)){
            W = allMatrix.get(path.topic+" " + path.s);
            //System.out.println("case 1");
        }
        else{
            W = this.getWeightMatrix(C1,this.Topo.allNodes.size(),this.toSolve,deep,path);
            allMatrix.put(path.topic+" " + path.s, W);
            //System.out.println("case 2");
        }
        /*for(int a=0;a<this.Topo.allNodes.size();a++) {
            for (int b = 0; b < this.Topo.allNodes.size(); b++)
                System.out.print(W[a][b]==Integer.MAX_VALUE?-1 + " ":W[a][b] + " ");
            System.out.println();
        }*/
        Queue<Path> all = this.findAllPaths(path,W, this.Topo.allNodes.size());
        if(all.isEmpty()){
            //System.out.println(path.s + "-" + path.d + ", on topic " + path.topic +", 找不到路径......");
            allMatrix.remove(path.topic+" " + path.s, W);
            return;
        }
        else{
            //System.out.println(path.s + "-" + path.d + ", on topic " + path.topic +", 所有可选路径: ");
            //for(Path p:all) System.out.println("\t"+p);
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
            int cost = rt2.getCost(this.Topo);
            if(cost>this.minCost){
                //System.out.println("当前代价: " + cost + " , 大于已有最小代价: " + this.minCost + ", 剪枝......");
                continue;
            }
            traverse(deep+1, C1, allMatrix);
        }
        allMatrix.remove(path.topic+" " + path.s, W);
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
        tree.renewEdges(this.Topo);
        int C[][] = this.Topo.getReMatrix(C1, tree.edges, num);

        //权重矩阵——已占用边的权重置为 0，带宽不足的边权重置为 MAX_VALUE
        RoutingTree tree2 = new RoutingTree();
        for(int i=0;i<deep;i++) tree2.addPath(allPaths.get(i), this.Topo);
        int W[][] = this.Topo.getWeightCaMatrix();
        for(int i=0;i<this.Topo.allNodes.size();i++)
            for(int j=0;j<this.Topo.allNodes.size();j++) W[i][j] = C[i][j]>=path.C?W[i][j]:Integer.MAX_VALUE;
        for(Edge edge: tree2.edgesInG) {
            if(C[edge.startNode.id][edge.endNode.id]>=path.C)
                W[edge.startNode.id][edge.endNode.id] =0;
        }
        return W;
    }

    Queue<Path> findAllPaths(Path path, int[][] C, int num){ //在不占用T3中反向路径的基础上求满足带宽需求的所有路径
        this.runtimes ++;

        Queue<Path> re = new LinkedList<>();
        Map<Path, Integer> Q = new HashMap<>();
        int s= path.s, d= path.d;
        Boolean[] accessed = new Boolean[num];
        List<Integer> along = new LinkedList<>();
        for (int i = 0; i < num; i++)//初始化
            accessed[i] = false;

        along.add(s);
        accessed[s] = true;
        getAPath(C,Q,accessed,along, num, s, d, path.C, path.topic); //所有路径（使用了or没使用T1反向路径的路径）
        PriorityQueue<Map.Entry<Path, Integer>> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
        priorityQueue.addAll(Q.entrySet());
        while (!priorityQueue.isEmpty()) {//按最小冗余带宽排序
            //System.out.println(priorityQueue.peek());
            re.add(priorityQueue.poll().getKey());
        }

        return re;
    }
    void getAPath(int[][] C, Map<Path, Integer> Q, Boolean[] accessed, List<Integer> along, int num, int temp,int dst,int bandwidth, String t){
        //System.out.print("继续规划路径 for:");
        //for(Integer p: along) System.out.print("  " + p);System.out.println();
        //along为访问路径，num为节点数，temp为当前访问节点，dst为待求路径终点，min为源s到temp路径中的瓶颈带宽
        for(int i=0;i<num;i++){
            if(C[temp][i]<Integer.MAX_VALUE && !accessed[i]){
                accessed[i]=true;
                along.add(i);
                if(i==dst) {
                    //System.out.println("求出一条路径: ");
                    //for(Integer p: along) System.out.print("  " + p);System.out.println();
                    Path p = new Path(along.get(0),dst,bandwidth,t);
                    List<Integer> pp = p.path;
                    pp.clear();
                    pp.addAll(along);
                    int cost =0;
                    for(int j=0;j<pp.size()-1;j++) cost += C[pp.get(j)][pp.get(j+1)];
                    Q.put(p, cost); //min为瓶颈带宽
                }
                getAPath(C,Q,accessed,along, num,i, dst,bandwidth,t);
                accessed[i]=false;
                along.remove(along.indexOf(i));
            }
        }
    }
}
