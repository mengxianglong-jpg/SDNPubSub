package edu.bupt.wangfu.module.topicTreeMgr.topicTree;

import lombok.Data;

import java.util.*;

import edu.bupt.wangfu.module.routeMgr.util.Node;
import edu.bupt.wangfu.module.routeMgr.util.RoutingTree;

/**
 * 主题树节点，用于保存单个主题节点，包含主题名{@code topic}、父主题{@code parent}、
 * 子主题集合{@code childList}
 * 主题存储路径{@code path}
 * 主题标记{@code layer}
 * 与之对应的是编码后的主题节点
 *
 * @see EncodeTopicTreeEntry
 */

@Data
public class TopicTreeEntry {
    private String topic;
    private TopicTreeEntry parent;
    public List<TopicTreeEntry> childList = new ArrayList<>();
    public String path;
    private int layer;

    public Boolean hasPubBode = false;  //是否有发布节点
    public Boolean hasSubBode = false;  //是否有订阅节点
    public Boolean isAggregated = false;  //是否语义聚合到某个主题（默认为false)
    public TopicTreeEntry aggregatedTopic;  //若isAggregated，则指向被聚合的目标主题
    public Set<Node> pubNodes = new HashSet<>();  //发布该主题的节点
    public Set<Node> subNodes = new HashSet<>();  //订阅该主题的节点
    public int bandwidth=0;  //该主题所需带宽
    public RoutingTree tree=null;   //所在的路由树（如果isAggregated为TRUE，则子孙主题的路	由也在这棵树中）

    @Override
    public String toString() {
        String re = "主题名: " + this.topic + ", 占用带宽: " + this.bandwidth +",发布节点: (" + this.hasPubBode + ")";
        for (Node node: this.pubNodes) {
            re += node.id + " ";
        }
        re += ", 订阅节点: (" + this.hasSubBode + ")";
        for (Node node: this.subNodes) {
            re += node.id + " ";
        }
        /*re += ", 子主题: ";
        for (TopicTreeEntry node: this.childList) {
            re += node.topic + " ";
        }
        if(this.parent!=null)
        re += ", 父主题: " + this.parent.topic;*/

        return re;
    }



    public String getPreString(){
        String re = this.topic + "/";
        TopicTreeEntry parent = this.parent;
        while(parent!=null){
            re = parent.topic + "/" + re;
            parent = parent.getParent();
        }
        return re;
    }
}
