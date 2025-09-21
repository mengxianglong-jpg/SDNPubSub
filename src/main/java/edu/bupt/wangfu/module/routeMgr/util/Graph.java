package edu.bupt.wangfu.module.routeMgr.util;

import lombok.Data;
import org.springframework.stereotype.Component;
import edu.bupt.wangfu.module.util.*;

import java.io.File;
import java.util.*;


@Data
@Component
public class Graph {
    public List<Node> allNodes = new ArrayList<>();  //所有节点（节点id与在数组中的位置保持一致)
    public List<Edge> allEdges = new ArrayList<>();  //所有边
    public Map<String, Integer> s2sPort = new HashMap<>(); //节点间端口连接情况 节点1+节点2，节点1的出端口
    public Map<String, Integer> p2s = new HashMap<>(); //节点+出端口，目的节点
    public Map<String, Integer> inPortAtDes = new HashMap<>(); //节点1+节点2，节点2的入端口
    public Map<Integer, Map<Integer, String>> wsnInfo = new HashMap<>();//节点->(端口->wsn)

    //public Graph(){}
    public void loadGraph(){
        System.out.println(new File(this.getClass().getResource("/").getPath()));
        List<String> records = ReadCsv.readFile("F:\\实验室\\SDNPubSub_lgFinal-merge\\graph.csv");
        int num = Integer.parseInt(records.get(0)); //节点数目
        System.out.println("节点数目: "+num);
        for(int i=0; i<num; i++){
            Node n = new Node(i);
            n.setName("N"+i);
            allNodes.add(n);
        }
        for(String s : records.subList(1, records.size())){//起点-终点-带宽-权重-连接出端口
            //System.out.println(s);
            String[] strings = s.split(",");
            int start = Integer.parseInt(strings[0]);
            int end = Integer.parseInt(strings[1]);
            int band = Integer.parseInt(strings[2]);
            int weight = Integer.parseInt(strings[3]);
            int out_port = Integer.parseInt(strings[4]);
            int in_port = Integer.parseInt(strings[5]);
            Edge edge = new Edge(getNodeById(start), getNodeById(end), band, weight);
            allEdges.add(edge);
            //System.out.println(start+" "+end);
            s2sPort.put(start+" "+end, out_port);
            p2s.put(start+" "+out_port, end);
            inPortAtDes.put(start+" "+end, in_port);
        }

    }

    public void loadLocalWsn(){
        System.out.println(new File(this.getClass().getResource("/").getPath()));
        List<String> records = ReadCsv.readFile("F:\\实验室\\SDNPubSub_lgFinal-merge\\wsn.csv");
        for(String s : records.subList(1, records.size())){//起点-终点-带宽-权重-连接出端口
            //System.out.println(s);
            String[] strings = s.split(",");
            String wsn = strings[0];
            int node = Integer.parseInt(strings[1]);
            int port = Integer.parseInt(strings[2]);
            wsnInfo.computeIfAbsent(node, k->new HashMap<>()).put(port, wsn);
        }

    }


    public Node getNodeById(int id) {  //按节点ID获取节点
        for(Node n : allNodes){
            if(n.id==id)    return n;
        }
        return null;
    }

    public Node getNodeByName(String name) {  //按节点ID获取节点
        for(Node n : allNodes){
            if(n.getName().equals(name))    return n;
        }
        return null;
    }

    public Edge getEdgeByNode(int start, int end) {  //按节点ID获取节点
        for(Edge e : allEdges){
            if(e.startNode.id==start&&e.endNode.id==end)    return e;
        }
        return null;
    }


    public int[][] getReMatrix(Set<Edge> edges){
        int[][] re = getCaMatrix();
        for(Edge e: edges){
            re[e.startNode.id][e.endNode.id] -= e.flow;
        }
        return re;
    }

    public int[][] getReMatrix(Set<Edge> edges, Boolean flag){
        int[][] re = getCaMatrix();
        for(Edge e: edges){
            if(flag)
            System.out.println("减去链路: 主题="+ e.topic + ", " + e.startNode.id + "-" + e.endNode.id + "的带宽损耗: " + e.flow);
            re[e.startNode.id][e.endNode.id] -= e.flow;
        }
        return re;
    }

    /*public int[][] getReMatrix(int[][] C, Set<Edge> edges){
        for(Edge e: edges){
            //System.out.println("减去edge: "+ e.startNode.id + "-" + e.endNode.id + "的流量: " + e.flow);
            C[e.startNode.id][e.endNode.id] -= e.flow;
        }
        return C;
    }*/
    public int[][] getReMatrix(int[][] C, Set<Edge> edges, int num){
        int[][] C1 = new int[num][num];
        for (int i = 0; i < num; i++)
            for (int j = 0; j < num; j++) {
                C1[i][j]=C[i][j];
            }
        for(Edge e: edges){
            //System.out.println("减去edge: "+ e.startNode.id + "-" + e.endNode.id + "的流量: " + e.flow);
            C1[e.startNode.id][e.endNode.id] -=  e.flow;
        }
        return C1;
    }

    public int[][] getCaMatrix(){
        int num=allNodes.size();
        int[][] re = new int[num][num];
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                re[i][j] = 0;
            }
        }
        for(Edge e: allEdges){
            re[e.startNode.id][e.endNode.id] = e.capability;
        }
        return re;
    }

    public int[][] getWeightCaMatrix(){
        int num=allNodes.size();
        int[][] re = new int[num][num];
        for (int i = 0; i < num; i++) {
            for (int j = 0; j < num; j++) {
                re[i][j] = Integer.MAX_VALUE;
            }
        }
        for(Edge e: allEdges){
            re[e.startNode.id][e.endNode.id] = e.weight;
        }
        return re;
    }

    /*public int[][] computeReMatrix(Set<Path> T){
        int[][] re = getCaMatrix();
        for(Path p : T){
            int start,end;
            for (int i = 0; i < p.path.size()-1; i++) {
                start = p.path.get(i);
                end = p.path.get(i+1);
                re[start][end] -= p.C;
            }
        }
        return re;
    }*/
}
