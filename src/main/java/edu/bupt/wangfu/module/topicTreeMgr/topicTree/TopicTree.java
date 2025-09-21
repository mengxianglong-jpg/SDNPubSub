package edu.bupt.wangfu.module.topicTreeMgr.topicTree;

import edu.bupt.wangfu.module.routeMgr.util.Edge;
import edu.bupt.wangfu.module.routeMgr.util.Path;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * <p>
 *      所有主题的树形保存格式，包含一棵树的所有节点{@code nodes}、根节点{@code root}
 *      这里建议采用层序的方式存储
 * </p>
 *
 * @see EncodeTopicTree
 */

@Data
@Component
public class TopicTree {
    public List<TopicTreeEntry> nodes = new ArrayList<>();
    public TopicTreeEntry root;
    public Set<Path> allPaths = new HashSet<>(); // 树上包含的所有路径
    public Set<Edge> allEdges = new HashSet<>();

    public TopicTreeEntry getTopicByName(String name){
        for (TopicTreeEntry n: nodes) {
            if(n.getTopic().equals(name))
                return n;
        }
        return null;
    }

    public void getOrderedQueue(Queue<String> Q, TopicTreeEntry root){
        for(TopicTreeEntry child:root.childList){
            getOrderedQueue(Q,child);
        }
        Q.add(root.getTopic());
    }

    public void getCengXuQueue(Queue<String> Q){
        Q.add(this.root.getTopic());
        for(TopicTreeEntry child:this.root.childList){
            getOrderedQueue(Q,child);
        }
    }

    public List<String> getTheAncestors(String topic_name){
        List<String> ans = new ArrayList<>();
        for(TopicTreeEntry topic = this.getTopicByName(topic_name).getParent(); topic!=null; topic=topic.getParent()){
            ans.add(topic.getTopic());
        }
        return ans;
    }

    public Set<Edge> getAllCostUnder(TopicTreeEntry topic){
        Set<Edge> re = new HashSet<>();
        Queue<String> Q = new ArrayDeque<>();
        this.getOrderedQueue(Q, topic);
        for(String s:Q){
            TopicTreeEntry child = this.getTopicByName(s);
            if(child.tree!=null){
                //System.out.println("添加主题 " + child.getTopic()+" 的边: ");
                //for(Edge e:child.tree.edgesInG) System.out.println(e);
                re.addAll(child.tree.edgesInG);
            }
            //System.out.println(child.getTopic() + " cost: " + cost);
        }
        return re;
    }


    public Set<String> getTheDescendant(String topic_name){//获得直系子主题
        TopicTreeEntry topic = this.getTopicByName(topic_name);
        Set<String> re = new HashSet<>();
        if(topic.getChildList().size()==0) return re;
        for(TopicTreeEntry topicTreeEntry : topic.getChildList()){
            re.add(topicTreeEntry.getTopic());
        }
        return re;
        /*for(TopicTreeEntry topicTreeEntry : topic.getChildList()){
            if(topicTreeEntry.isAggregated) re.add(topicTreeEntry.getTopic());
            else re.addAll(getTheDescendant(topicTreeEntry.getTopic()));
        }
        return re;*/
    }
    public Set<String> getAllDescendant(String topic_name){//获得所有子孙主题
        TopicTreeEntry topic = this.getTopicByName(topic_name);
        Set<String> re = new HashSet<>();
        if(topic.getChildList().size()==0) return re;
        Queue<String> queue = new ArrayDeque<>();
        getOrderedQueue(queue, topic);
        re.addAll(queue);
        re.remove(topic_name);
        return re;
    }
}
