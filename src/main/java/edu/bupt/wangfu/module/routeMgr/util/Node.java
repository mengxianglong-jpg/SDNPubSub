package edu.bupt.wangfu.module.routeMgr.util;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 将网络拓扑中的集群抽象为节点
 *
 * @author caoming
 * @see Neighbor
 */
@Data
public class Node {
    //集群名
    private String name;
    public Node(){}
    public Node(String name){
        this.name = name;
    }
    //邻居节点
    private List<Neighbor> neighbors = new ArrayList<>();

    //保存当前节点与目标节点的距离，中间会有过路节点
    private int sum;

    public int id;
    public Node(int id){
        this.id = id;
    }
    public Boolean hasPub=false;  //是否发布主题
    public Boolean hasSub=false;  //是否订阅主题
    private List<String> allPubTopics = new ArrayList<>();;  //本节点发布的所有主题名;
    private List<String> allSubTopics = new ArrayList<>();;  //本节点订阅的所有主题名;
}
