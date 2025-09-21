package edu.bupt.wangfu.info.device;

import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.Set;

import static edu.bupt.wangfu.module.util.Constant.PRIORITY;
import static edu.bupt.wangfu.module.util.Constant.TABLE_ID;
import static edu.bupt.wangfu.module.util.Constant.threshold;

/**
 * 流表项信息
 *
 * @author caoming
 */
@Data
public class Flow extends DevInfo{

    //流表项id
    private int flow_id;
    //流表项所属流表id
    private String table_id;
    //流表项优先级
    private String priority;
    private String swtId;
    //进出端口号
    private String in;
    private String out;
    //v4源、目的地址；v6目的地址
    private String v4_src;
    private String v4_dst;
    private String v6;

    public static final int FORWARD = 0;
    public static final int GOTO = 1;
    public static final int DROP = 2;
    private String v6_src;
    private int src_node_id=-1;
    private String topic;
    private Set<Integer> outPorts = new HashSet<>();
    private int level = 0;
    private int matchPreLen=128;
    private String matchPreStr;
    private int action = FORWARD;
    private int goto_level ;//如果为跳转表项，则变量指示跳转的流表级数
    private String goto_table;
    private Boolean isAggregated = false;
    private String aggregatedTopic;//如果表项被聚合，则变量指示聚合的主题
    private Set<String> forwardTopics=new HashSet<>(); //通过这条流表进行转发的主题
    private String table_name = "forward_0";
    private int in_port;

    public Flow(int src_node_id, String v6_src, String topic, Set<Integer> outPorts) {
        this.src_node_id = src_node_id;
        this.v6_src = v6_src;
        this.topic = topic;
        this.outPorts = outPorts;
    }

    public Flow(int src_node_id,  String topic, Set<Integer> outPorts) {
        this.src_node_id = src_node_id;
        this.topic = topic;
        this.outPorts = outPorts;
    }

    public Flow(int src_node_id,  String topic, int in_port) {
        this.src_node_id = src_node_id;
        this.topic = topic;
        this.in_port = in_port;
    }

    public Flow(String topic, Set<Integer> outPorts) {
        this.topic = topic;
        this.outPorts = outPorts;
    }

    public Flow(String topic, int action) {
        this.topic = topic;
        this.action = action;
    }
    public Flow(String topic) {
        this.topic = topic;
    }

    public Flow() {
    }

    public Flow(String priority, String in, String out, String v6) {
        this.priority = priority;
        this.in = in;
        this.out = out;
        this.v6 = v6;
    }

    public String toStringOutput() {
        return String.format("priority=%s,in_port=%s,dl_type=0x86DD,ipv6_dst=%s,actions=output:%s",
                PRIORITY, in, v6, out);
    }


    public String toString() {
        String actionStr ;
        //action==FORWARD?"Forward"+", 出端口: "+outPorts : "Goto "+this.goto_table+", 所属层级："+this.goto_level;
        if(action==FORWARD) actionStr = "Forward"+", 出端口: "+outPorts;
        else if (action==GOTO) actionStr = "Goto "+this.goto_table+", 所属层级："+this.goto_level;
        else actionStr = "Drop";
        String s = "主题: "+topic + ", 匹配: "+this.matchPreStr+"--(" +matchPreLen +"), 动作: "+ actionStr;
        if(this.src_node_id>=0) s="源: "+src_node_id + ", "+s;
        return s;
        //return "topic: " + topic + ", swtId: " + swtId + ", out port: " + out;
    }

    public String toStringEnQueue() {
        return String.format("table=%s,priority=%s,dl_type=%s,in_port=%s,ipv6_dst=%s,action=enqueue:%s", table_id, priority, "0x86DD", in, v6, out);
    }

    public String toStringDelete() {
        return String.format("table=%s,dl_type=%s,in_port=%s,ipv6_dst=%s,out_port=%s", TABLE_ID, "0x86DD", in, v6, out);
    }

    public boolean isSame(Flow other) {
        if (priority.equals(other.priority) && in.equals(other.in) &&
                v6.equals(other.v6) && !out.equals(other.out)) {
            return true;
        }
        return false;
    }
}
