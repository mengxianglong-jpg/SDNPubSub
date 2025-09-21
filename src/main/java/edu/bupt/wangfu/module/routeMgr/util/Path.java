package edu.bupt.wangfu.module.routeMgr.util;

import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Path {
    public int s;
    public int d;
    public int C;
    public String topic;
    //public List<String> topics = new ArrayList<>();//如果是聚合树则同s-d之间可能有多个传输主题
    public List<Integer> path = new ArrayList<>();
    public Path(int s, int d, int C, String t){
        this.s = s;
        this.d = d;
        this.C = C;
        this.topic = t;
        //this.topics.add(t);
    }
    public Path(){}
    public String toString(){
        return "主题: " + this.topic + ", 路径: "+ this.path;
    }
}
