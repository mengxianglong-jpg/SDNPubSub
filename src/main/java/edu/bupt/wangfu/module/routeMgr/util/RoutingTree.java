package edu.bupt.wangfu.module.routeMgr.util;

import java.util.HashSet;
import java.util.Set;

//路由树
public class RoutingTree {
    public Set<Edge> edges = new HashSet<>();  //树上的所有主题路由边（源-主题-起始端点-结束端点）——不同流+拓扑边的组合
    public Set<Edge> edgesInG = new HashSet<>();  //树所占用的拓扑上的边（起始端点-结束端点）
    public Set<String> topics = new HashSet<>();  //树上传输的所有主题
    public Set<Path> allPaths = new HashSet<>(); // 树上包含的所有路径
    public int cost=0;  //树的代价
    public Boolean isAggregated = false;
    public int bandWidth_forAggregated = 0;
    public void addPath(Path path, Graph G){//新增路径后修改edges和edgesInG
        this.allPaths.add(path);
        int len = path.path.size();
        for(int i =0; i<len-1;i++){
            int start = path.path.get(i);
            int end = path.path.get(i+1);

            Boolean flag = true;
            for(Edge key : this.edges){
                if(key.startNode.id==start && key.endNode.id==end && key.s==path.s && key.topic.equals(path.topic)){
                    flag = false;
                    break;
                }
            }
            if(flag){
                Edge e = new Edge(G.getNodeById(start), G.getNodeById(end), path.C, path.s, path.topic);
                this.edges.add(e);
            }

            Boolean f = true;
            for(Edge key : this.edgesInG){
                if(key.startNode.id==start && key.endNode.id==end){
                    f = false;
                    break;
                }
            }
            if(f){
                Edge e = G.getEdgeByNode(start, end);
                if(e!=null && !this.edgesInG.contains(e)){
                    this.edgesInG.add(e);
                    this.cost += e.weight;
                }
                else{
                    //System.out.println("Not find the edge or has existed in set!!!");
                }
            }
        }

    }
    public void renewEdges(Graph G){//根据allPaths更新edges
        this.cost = 0;
        this.edges.clear();
        this.edgesInG.clear();
        for(Path path : this.allPaths){
            this.addPath(path,G);
        }

        if(this.isAggregated){
            this.edges.clear();
            for(Edge key : this.edgesInG){
                Edge edge = new Edge();
                edge.startNode = key.startNode;
                edge.endNode = key.endNode;
                edge.flow = this.bandWidth_forAggregated;
                this.edges.add(edge);
            }
        }
    }
    public int getCost(Graph G){
       int cost =0;
       for(Edge edge:this.edgesInG){
           //System.out.println(edge);
           cost+=edge.weight;
       }
       return cost;
    }
    public int getMinReBandwidth(Graph G){
        int C0[][] = G.getCaMatrix();
        int C[][] = G.getReMatrix(this.edges);
        int minBadwidth = Integer.MAX_VALUE;
        int maxCa = 0;
        Edge min = null;
        //System.out.println("覆盖的路径: ");
        for(Edge edge:this.edgesInG){
            int s=edge.startNode.id;
            int d=edge.endNode.id;
            //System.out.println(s+ "-" +d + ", 剩余带宽: " + C[s][d]);
            if(C[s][d]<minBadwidth){
                minBadwidth= C[s][d];
                min = edge;
            }
        }
        for(int i=0;i<G.allNodes.size();i++){
            for(int j=0;j<G.allNodes.size();j++){
                if(C0[i][j]>maxCa){
                    maxCa= C0[i][j];
                }
            }
        }
        System.out.println("拓扑中最大带宽容量: " + maxCa);
        System.out.println("最小剩余带宽边: " + min.startNode.id+ "-" +min.endNode.id + ", 容量 : " + C0[min.startNode.id][min.endNode.id]);
        return minBadwidth;
    }

    public String toString(){
        String re = "";
        for(Path p : this.allPaths){
            for(Integer i: p.path){
                re += (" "+i);
            }
            re += "\n";
        }
        return re;
    }
}
