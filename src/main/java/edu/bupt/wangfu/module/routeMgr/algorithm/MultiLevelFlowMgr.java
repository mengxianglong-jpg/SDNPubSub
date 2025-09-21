package edu.bupt.wangfu.module.routeMgr.algorithm;

import edu.bupt.wangfu.info.device.Flow;
import edu.bupt.wangfu.info.device.Table;
import edu.bupt.wangfu.module.routeMgr.util.Graph;
import edu.bupt.wangfu.module.routeMgr.util.Path;
import edu.bupt.wangfu.module.topicTreeMgr.TopicTreeMgr;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.EncodeTopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTree;
import edu.bupt.wangfu.module.topicTreeMgr.topicTree.TopicTreeEntry;
import edu.bupt.wangfu.role.controller.ControllerStart;
import lombok.Data;
import org.python.antlr.ast.Str;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.*;

@Data
@Component
public class MultiLevelFlowMgr {
    public String WHITE = "\33[0m";
    public String RED = "\33[1m\33[31m";
    public String YELLOW = "\33[1m\33[33m";
    private Map<Integer, Set<Flow>> FlowTable = new HashMap<>();//交换机节点编号，流表集
    private Map<Integer, Map<String, Integer>> FlowInfo = new HashMap<>();//交换机节点编号，(主题，所在流表层次)
    /*private TopicTree topicTree;
    private EncodeTopicTree encodeTopicTree;*/
    @Autowired
    private TopicTree topicTree;
    @Autowired
    private EncodeTopicTree encodeTopicTree;
    @Autowired
    private Graph graph;
    private Map<String, Integer> s2sPort;
    private Map<String, Integer> p2s;
    private Map<String, Integer> inPortAtDes = new HashMap<>(); //节点1+节点2，节点2的入端口

    @Autowired
    @Lazy
    ControllerStart controllerStart;

    /*public MultiLevelFlowMgr(TopicTree topicTree, EncodeTopicTree encodeTopicTree, Map<String, Integer> s2sPort) {
        this.topicTree = topicTree;
        this.encodeTopicTree = encodeTopicTree;
        this.s2sPort = s2sPort;
    }
    public MultiLevelFlowMgr(TopicTree topicTree, Map<String, Integer> s2sPort) {
        this.topicTree = topicTree;
        this.encodeTopicTree = encodeTopicTree;
        this.s2sPort = s2sPort;
    }*/

    public Map<String, Map<String, Flow>> getAllAggregatedFlows(int node_id){
        Map<String, Map<String, Flow>> re = new HashMap<>();
        Queue<String> queue = new ArrayDeque<>();//主题树根节点的后序遍历序列
        this.topicTree.getOrderedQueue(queue, this.topicTree.root);
        Map<String, Set<Integer>> record = new HashMap<>();//主题，出端口
        while(!queue.isEmpty()){
            //System.out.println(queue.peek());
            TopicTreeEntry topic = this.topicTree.getTopicByName(queue.poll());
            if(topic.tree!=null && topic.isAggregated && topic.aggregatedTopic.equals(topic)){//聚合主题
                for(Path path : topic.tree.allPaths){ // 遍历所有路径，添加当前节点的聚合表项
                    List<Integer> p = path.path;
                    if(p.contains(node_id) && p.indexOf(node_id)+1<p.size()){
                        int nextNode = p.get(p.indexOf(node_id)+1);
                        int out_port = this.s2sPort.get(node_id+" "+nextNode);
                        Set<Integer> outPorts = record.getOrDefault(path.topic, new HashSet<>());
                        outPorts.add(out_port);
                        record.put(path.topic, outPorts);
                    }
                    else if(p.contains(node_id)){//终点
                        String key = path.topic;
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        Map<String, Set<String>> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub();//wsn-订阅主题集合
                        for(Map.Entry<Integer, String> wsnInfo : graph.wsnInfo.get(node_id).entrySet()){//该节点下的wsn信息（出端口，wsn）
                            String wsn = wsnInfo.getValue();
                            if(wsn2Sub.get(wsn).contains(path.topic)){//该wsn订阅了当前主题
                                outPorts.add(wsnInfo.getKey());
                            }
                        }
                        record.put(key, outPorts);
                    }
                }
                //根据records生成流表
                Map<String, Flow> flows = new HashMap<>();
                for(Map.Entry<String, Set<Integer>> entry : record.entrySet()){
                    String topic_name = entry.getKey();
                    Flow flow = new Flow(entry.getKey(), entry.getValue());
                    flow.setLevel(2);
                    //匹配前缀设置
                    flow.setMatchPreStr(this.topicTree.getTopicByName(topic_name).getPreString());
                    flow.setMatchPreLen(this.encodeTopicTree==null?-1:this.encodeTopicTree.getEncode(topic_name).length());
                    flows.put(entry.getKey(), flow);
                }
                if(!flows.isEmpty())
                re.put(topic.getTopic(), flows);
                record.clear();
            }
        }
        return re;
    }

    public Map<String, Set<Integer>> getAllAggregatedFlowsInfo(int node_id){
        Queue<String> queue = new ArrayDeque<>();//主题树根节点的后序遍历序列
        this.topicTree.getOrderedQueue(queue, this.topicTree.root);
        Map<String, Set<Integer>> record = new HashMap<>();
        while(!queue.isEmpty()){
            TopicTreeEntry topic = this.topicTree.getTopicByName(queue.poll());
            if(topic.tree!=null && topic.isAggregated && topic.aggregatedTopic.equals(topic)){//聚合主题
                for(Path path : topic.tree.allPaths){ // 遍历所有路径，添加当前节点的聚合表项
                    List<Integer> p = path.path;
                    if(p.contains(node_id) && p.indexOf(node_id)+1<p.size()){
                        int nextNode = p.get(p.indexOf(node_id)+1);
                        int out_port = this.s2sPort.get(node_id+" "+nextNode);
                        Set<Integer> outPorts = record.getOrDefault(path.topic, new HashSet<>());
                        outPorts.add(out_port);
                        record.put(path.topic, outPorts);
                    }
                    else if(p.contains(node_id)){//终点
                        String key = path.topic;
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        Map<String, Set<String>> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub();
                        for(Map.Entry<Integer, String> wsnInfo : graph.wsnInfo.get(node_id).entrySet()){//该节点下的wsn信息
                            String wsn = wsnInfo.getValue();
                            if(wsn2Sub.get(wsn).contains(path.topic)){//该wsn订阅了当前主题
                                outPorts.add(wsnInfo.getKey());
                            }
                        }
                        record.put(key, outPorts);
                    }
                }
            }
        }
        return record;
    }

    //求解编号为node_id的节点的所有非聚合表项
    public Set<Flow> getAllOtherFlows(int node_id){
        System.out.println("\n==================================================");
        System.out.println("为节点 " + node_id+" 生成普通流表……");
        Set<Flow> re = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();//主题树根节点的后序遍历序列
        this.topicTree.getOrderedQueue(queue, this.topicTree.root);
        Map<String, Set<Integer>> record = new HashMap<>();
        while(!queue.isEmpty()){
            TopicTreeEntry topic = this.topicTree.getTopicByName(queue.poll());
            if(topic.tree!=null && !topic.isAggregated ){//非聚合主题
                for(Path path : topic.tree.allPaths){ // 遍历所有路径，添加当前节点的聚合表项
                    List<Integer> p = path.path;
                    if(p.contains(node_id) && p.indexOf(node_id)+1<p.size()){
                        int nextNode = p.get(p.indexOf(node_id)+1);
                        int out_port = this.s2sPort.get(node_id+" "+nextNode);
                        String key = p.get(0)+" " + path.topic;
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        outPorts.add(out_port);
                        record.put(key, outPorts);//源，主题——出端口
                    }
                    else if(p.contains(node_id)){//终点
                        String key = p.get(0)+" " + path.topic;
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        Map<String, Set<String>> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub();
                        for(Map.Entry<Integer, String> wsnInfo : graph.wsnInfo.get(node_id).entrySet()){//该节点下的wsn信息
                            String wsn = wsnInfo.getValue();
                            if(wsn2Sub.computeIfAbsent(wsn, k->new HashSet<>()).contains(path.topic)){//该wsn订阅了当前主题
                                outPorts.add(wsnInfo.getKey());
                            }
                        }
                        record.put(key, outPorts);
                    }
                }
            }
        }
        //根据records生成流表
        for(Map.Entry<String, Set<Integer>> entry : record.entrySet()){
            String[] strings = entry.getKey().split(" ");
            String topic_name = strings[1];
            int startNode = Integer.parseInt(strings[0]);
            Flow flow = new Flow(topic_name, entry.getValue());
            flow.setSrc_node_id(startNode);
            flow.setLevel(1);//表项所在流表层级
            //匹配前缀设置
            flow.setMatchPreStr(this.topicTree.getTopicByName(topic_name).getPreString());
            flow.setMatchPreLen(this.encodeTopicTree==null?-1:this.encodeTopicTree.getEncode(topic_name).length());
            re.add(flow);
        }
        if(re.isEmpty()) {
            System.out.println("节点 " + node_id+" 不存在普通流表……");
            System.out.println("==================================================");
            return re;
        }
        System.out.println("/* * 节点 " + node_id + " 生成的普通流表项如下 * */");
        System.out.println("第 1 级流表:");
        for(Flow flow : re){
            System.out.println("  " + flow);
        }
        System.out.println("==================================================");
        return re;
    }
    public Map<String, Table> getMultiLevelFlow(int node_id){
        System.out.println("\n==================================================");
        System.out.println("为节点 " + node_id+" 生成多级流表……");
        Queue<TopicTreeEntry> topics_queue = new ArrayDeque<>(); //层次遍历队列
        Map<String, Map<String, Flow>> allAggregatedFlows = this.getAllAggregatedFlows(node_id);//(聚合主题，对应表项集合)
        Map<String, Set<Integer>> flowInfo_port = this.getAllAggregatedFlowsInfo(node_id);//(主题，出端口)
        Map<String, Integer> flowInfo_level = new HashMap<>();//(主题，所在流表层次)
        Map<Integer, Set<Flow>> re = new HashMap<>();//(流表层次，对应层次流表集)
        //Map<String, Set<Flow>> ans = new HashMap<>();//流表名，流表项集合
        Map<String, Table> ans = new HashMap<>();//流表名，流表
        Map<String, Flow> goto_flows = new HashMap<>();//goto表项集合
        Set<String> allAddedTopics = new HashSet<>();//添加了虚拟表项的主题
        Set<String> canBeRemoved = new HashSet<>();//由于被聚合到上级主题，可能被删除的表项（和虚拟表项不同，它可能是原本就存在的表项）
        String highest_topic = "forward_"+this.topicTree.getRoot().getTopic();
        Table start_table = ans.computeIfAbsent(highest_topic, k->new Table(highest_topic));//初始流表
        int total_before = 0;
        for(Map.Entry<String, Map<String, Flow>> entry : allAggregatedFlows.entrySet()){//依次遍历各棵聚合树
            String topic_name = entry.getKey();//聚合主题名
            Map<String, Flow> flows = entry.getValue();//该聚合树中所有主题的流表项
            TopicTreeEntry topic = this.topicTree.getTopicByName(topic_name);//当前聚合主题
            String default_table_name = "forward_"+topic_name;
            System.out.println(default_table_name);
            Table default_table = ans.get(default_table_name);
            if(default_table==null){
                default_table = new Table(default_table_name, highest_topic);
                start_table.getAllChildTables().add(default_table_name);
                ans.put(default_table_name, default_table);//添加默认流表
                default_table.setParent_table(start_table);
            }
            topics_queue.addAll(topic.getChildList());
            System.out.println("主题 " + topic_name + " 的聚合前表项: ");
            total_before += flows.size();
            for(Map.Entry<String, Flow> flow : flows.entrySet()){
                flow.getValue().setTable_name(default_table_name);
                System.out.println("\t" + flow.getValue());
            }
            //如果被聚合主题没有表项
            /*if(!flows.containsKey(topic_name)){
                Flow f = new Flow(topic_name);
                f.setLevel(2);
                f.setMatchPreStr(this.topicTree.getTopicByName(topic_name).getPreString());
                f.setMatchPreLen(this.encodeTopicTree==null?-1:this.encodeTopicTree.getEncode(topic_name).length());
                f.setTable_name(default_table_name);
                flows.put(topic_name, f);
                System.out.println("新增虚拟表项："+f);
                allAddedTopics.add(topic_name);
            }*/
            //各主题在聚合树中的“父主题”
            Map<String, TopicTreeEntry> parent_map = new HashMap<>();
            for(String s : flows.keySet()){
                TopicTreeEntry temp = this.topicTree.getTopicByName(s);
                parent_map.put(s, this.getTheParent(temp, topic));
            }
            //添加父主题虚拟表项
            Set<String> topics = flows.keySet();
            Set<String> toAdd = new HashSet<>();
            for(TopicTreeEntry topicTreeEntry : parent_map.values()){
                if(topicTreeEntry!=null && !topics.contains(topicTreeEntry.getTopic()))
                    toAdd.add(topicTreeEntry.getTopic());
            }
            while(!toAdd.isEmpty()){
                for(String s : toAdd){
                    TopicTreeEntry p = this.topicTree.getTopicByName(s);
                    if(p==null || topics.contains(p.getTopic())) continue; //聚合主题的父主题or已经存在对应表项
                    String name = p.getTopic();
                    parent_map.put(name, topic);
                    Flow f = new Flow(name);
                    f.setLevel(2);
                    f.setMatchPreStr(this.topicTree.getTopicByName(name).getPreString());
                    f.setMatchPreLen(this.encodeTopicTree==null?-1:this.encodeTopicTree.getEncode(name).length());
                    f.setTable_name(default_table_name);

                    Map<Set<Integer>, Integer> record = new HashMap<>();
                    int max=0;
                    String target = "";
                    for(String child : getNearestChildren(p, flows.keySet())){
                        Set<Integer> ports = flowInfo_port.get(child);
                        int num = record.getOrDefault(ports, 0)+1;
                        if(num>max){
                            max = num;
                            target = child;
                        }
                        record.put(ports, num);
                    }
                    f.setOutPorts(new HashSet<>(flowInfo_port.get(target)));
                    flowInfo_port.put(name, new HashSet<>(flowInfo_port.get(target)));
                    flows.put(name, f);

                    System.out.println("新增虚拟表项："+f);
                    allAddedTopics.add(s);
                }
                if(toAdd.size()==1 && toAdd.contains(topic_name)) break;
                topics = flows.keySet();
                for(String s:toAdd) parent_map.put(s, this.getTheParent(topicTree.getTopicByName(s), topic));
                toAdd.clear();
                for(TopicTreeEntry topicTreeEntry : parent_map.values()){
                    if(topicTreeEntry!=null && !topics.contains(topicTreeEntry.getTopic()))
                        toAdd.add(topicTreeEntry.getTopic());
                }
            }
            while(!topics_queue.isEmpty()){//根据当前主题树中被聚合主题表项，生成多级流表
                TopicTreeEntry temp = topics_queue.poll();
                //for(TopicTreeEntry topicTreeEntry:temp.getChildList()) System.out.println(topicTreeEntry);
                topics_queue.addAll(temp.getChildList());
                if(!flows.containsKey(temp.getTopic())) continue;
                //if(!temp.isAggregated || !flows.containsKey(temp.getTopic())) continue;
                //当前主题包含在聚合树中
                System.out.println("当前主题: "+temp);
                Set<String> allDescendant = this.topicTree.getTheDescendant(temp.getTopic());//temp在聚合树中的直系子孙主题(含当前主题)
                //去掉在当前路由节点没有表项的主题
                for (Iterator<String> it = allDescendant.iterator(); it.hasNext(); ) {
                    if(!flows.containsKey(it.next())) it.remove();
                }
                //TopicTreeEntry parent = this.getTheParent(temp);//temp在聚合树中的直系祖先主题
                TopicTreeEntry parent = parent_map.get(temp.getTopic());//temp在聚合树中的直系祖先主题
                //System.out.println("\t父主题: "+parent.getTopic());
                Flow temp_flow = flows.get(temp.getTopic()); // temp对应的流表项
                Flow parent_flow = flows.get(parent.getTopic()); // parent对应的流表项
                System.out.println("\t父主题："+parent_flow);
                int parent_level = parent_flow.getLevel();//父主题所在层级
                if( !this.portsMostSame(parent.getTopic(), allDescendant, flowInfo_port) ){//父主题与子主题转发端口不一致
                    if(this.portsAllSame(temp.getTopic(), allDescendant, flowInfo_port)){//当前主题端口与子主题端口一致
                        //子主题也许能聚合到当前流表，无需预先加入跳转表项（但是如果最终都没聚合，可能导致当前层级流表项过多）
                        System.out.println("yes");
                        temp_flow.setLevel(parent_level);
                        continue;
                    }
                    else if(portsSame(flowInfo_port.get(temp.getTopic()), flowInfo_port.get(parent.getTopic()))){
                        //父主题与当前主题端口一致
                        //当前表项聚合到父表项
                        Flow current = parent_flow;
                        for (; current.getIsAggregated(); current=flows.get(parent_map.get(current.getTopic()).getTopic()));
                        current.getOutPorts().addAll(temp_flow.getOutPorts());
                        current.getForwardTopics().add(temp.getTopic());
                        //预备删除现有表项(不一定真删)
                        //allAddedTopics.add(temp_flow.getTopic());
                        canBeRemoved.add(temp_flow.getTopic());
                    }
                    //可以再增加一种情况：子主题端口完全一致，但与当前主题和父主题都不一致

                    String new_table = "forward_"+temp.getTopic();
                    temp_flow.setLevel(parent_level + 1);//修改当前主题表项层级
                    temp_flow.setTable_name(new_table);

                    Flow goto_flow = new Flow(temp.getTopic(), Flow.GOTO);
                    goto_flow.setMatchPreLen(this.encodeTopicTree==null?-1:encodeTopicTree.getEncode(temp.getTopic()).length());
                    goto_flow.setMatchPreStr(this.topicTree.getTopicByName(temp.getTopic()).getPreString());
                    goto_flow.setGoto_level(parent_level+1);
                    goto_flow.setGoto_table(new_table);
                    goto_flow.setTable_name(parent_flow.getTable_name()); //放到现在的表里
                    Set<Flow> flows1 = re.computeIfAbsent(parent_level,k->new HashSet<>());
                    flows1.add( goto_flow );//在父主题的同级添加temp流表跳转表项
                    goto_flows.put(new_table, goto_flow);

                    //将对应子主题放到新的流表中
                    Table current_table = ans.get(parent_flow.getTable_name());
                    Table goto_table = new Table(new_table, parent_flow.getTable_name());
                    goto_table.setParent_table(current_table);
                    current_table.getAllChildTables().add(goto_table.getTable_name());
                    ans.put(new_table, goto_table);
                    for(String s : this.topicTree.getAllDescendant(temp.getTopic())){
                        if(flows.containsKey(s)){
                            Flow f = flows.get(s);
                            f.setTable_name(new_table);
                        }
                    }
                    System.out.println("\tResult——Case 1 ......");
                }
                //父主题与子主题转发端口一致，但与当前主题不一致
                else if( !portsSame(flowInfo_port.get(parent.getTopic()), flowInfo_port.get(temp.getTopic())) ){
                    temp_flow.setLevel(parent_level);//修改当前主题表项层级——放在父主题同层级
                    if(temp.childList.size()>0)temp_flow.setMatchPreLen(128);
                    System.out.println("\tResult——Case 2 ......");
                    for(String child : allDescendant){
                        //if(flowInfo_port.get(child).equals(flowInfo_port.get(parent.getTopic())))
                        parent_map.put(child, parent);
                    }
                }
                else{//父、当前、子主题大部分一致，聚合到一个表项
                    //parent主题表项成为聚合表项——temp主题聚合到父主题
                    temp_flow.setIsAggregated(true);//当前表项被聚合
                    temp_flow.setLevel(parent_level);
                    temp_flow.setAggregatedTopic(parent.getTopic());
                    //parent_flow.getOutPorts().addAll(temp_flow.getOutPorts());
                    //parent_flow.getForwardTopics().add(temp.getTopic());
                    Flow current = parent_flow;
                    for (; current.getIsAggregated(); current=flows.get(parent_map.get(current.getTopic()).getTopic()));
                    current.getOutPorts().addAll(temp_flow.getOutPorts());
                    current.getForwardTopics().add(temp.getTopic());
                    System.out.println("\tResult——Case 3 ......");
                }
            }

            //根据结果将当前聚合树的结果加入返回变量
            for(Map.Entry<String, Flow> entry1 : flows.entrySet()){
                Flow flow = entry1.getValue();
                System.out.println(flow+"，转发主题："+flow.getForwardTopics()+", in allAddedTopics: "+allAddedTopics.contains(flow.getTopic())
                        +", in canBeRemoved: "+canBeRemoved.contains(flow.getTopic()));
                /*被聚合到上级主题*/
                if(flow.getIsAggregated()) continue;
                /*被聚合到上级主题的更上级主题*/
                /*TopicTreeEntry parent = this.getTheParent(this.topicTree.getTopicByName(entry1.getKey()));
                TopicTreeEntry ancestor = parent==null?null:this.getTheParent(parent);
                System.out.println(entry1.getKey()+"---"+ancestor);
                Flow ancestor_flow = ancestor==null?null:flows.get(ancestor.getTopic());
                if(ancestor_flow!=null && portsSame(ancestor_flow.getOutPorts(), flow.getOutPorts()) ) continue;*/
                if((allAddedTopics.contains(flow.getTopic()) || canBeRemoved.contains(flow.getTopic()))&&( flow.getForwardTopics().isEmpty() || allAddedTopics.containsAll(flow.getForwardTopics()) )) {
                    System.out.println("\t删除该流表......");
                    continue;
                }
                //加入对应层级流表
                Set<Flow> flowSet = re.computeIfAbsent(flow.getLevel(), k->new HashSet<>());
                flowSet.add(flow);
                Set<Flow> table = ans.get(flow.getTable_name()).getEntries();
                table.add(flow);
            }
            for(Flow flow : goto_flows.values()){
                ans.get(flow.getTable_name()).getEntries().add(flow);
            }

        }
        if(re.isEmpty()) {
            System.out.println("节点 " + node_id+" 不存在多级流表……");
            System.out.println("==================================================");
            return ans;
        }

        System.out.println(this.RED+"(优化前)按流表层级查看......"+this.WHITE);
        int total = 0;
        for(Map.Entry<Integer, Set<Flow>> entry : re.entrySet()){
            System.out.println("第 " + entry.getKey() + " 级流表: ");
            total += entry.getValue().size();
            for(Flow flow : entry.getValue()){
                System.out.println("  " + flow);
            }
        }
        System.out.println(this.RED+"(优化前)按所属不同流表查看......"+this.WHITE);
        for(Map.Entry<String, Table> entry : ans.entrySet()){
            System.out.println("流表\""+entry.getKey()+"\"中表项：");
            Set<Flow> flowSet = entry.getValue().getEntries();
            for(Flow flow : flowSet){
                System.out.println("  " + flow);
            }
        }

        //对跳转进行优化
        System.out.println(this.RED+"开始优化......"+this.WHITE);
        ArrayDeque<String> Q1 = new ArrayDeque<>(), Q2 = new ArrayDeque<>();
        this.topicTree.getCengXuQueue(Q1);
        for(String s : Q1){//自底向上开始聚合
            s = "forward_"+s;
            if(!ans.containsKey(s)) continue;
            Q2.push(s);
            System.out.println(s);
        }
        Q2.remove(highest_topic);
        while(!Q2.isEmpty()){
            String current_table_name = Q2.pop();
            System.out.println("当前处理流表："+current_table_name);
            Table current_table = ans.get(current_table_name);
            Table parent_table = current_table.getParent_table();
            String parent_tableName = parent_table.getTable_name();
            int current_size = current_table.getEntries().size(), parent_size =  parent_table.getEntries().size();
            if(current_size<2 || parent_size<2 || (current_size==2&&parent_size==2)){
                System.out.println(this.RED+"将流表 "+current_table.getTable_name()+" 合并到父级流表 "+ parent_table.getTable_name() +"......"+this.WHITE);
                String target_table_name = parent_table.getTable_name();
                for(Flow flow : current_table.getEntries()){
                    flow.setLevel(flow.getLevel()-1);
                    flow.setTable_name(target_table_name);
                }
                parent_table.getEntries().addAll(current_table.getEntries());
                parent_table.getAllChildTables().remove(current_table_name);
                parent_table.getAllChildTables().addAll(current_table.getAllChildTables());
                parent_table.getEntries().remove(goto_flows.get(current_table_name));

                for(String s : current_table.getAllChildTables()){
                    System.out.println(s);
                    Table child = ans.get(s);
                    child.setParent_name(parent_tableName);
                    child.setParent_table(parent_table);
                }
                ans.remove(current_table_name);
            }
        }

        System.out.println("/* * 节点 " + node_id + " 生成的多级流表如下 * */");
        System.out.println(this.RED+"按所属不同流表查看......"+this.WHITE);
        int now = 0;
        for(Map.Entry<String, Table> entry : ans.entrySet()){
            System.out.println("流表\""+entry.getKey()+"\"中表项：");
            Set<Flow> flowSet = entry.getValue().getEntries();
            now+=flowSet.size();
            for(Flow flow : flowSet){
                System.out.println("  " + flow);
            }
        }
        System.out.println(this.RED+"初始流表项数(源节点聚合后)："+total_before+", 编码后各级流表共 "+total+" 项, 优化后共 "+now+" 项......"+this.WHITE);
        System.out.println(this.RED+"表项数目减少："+(total_before-now)+this.WHITE);
        System.out.println("==================================================");



        return ans;
    }
    public Map<Integer, Set<Flow>> getAllFilterEntries(int node_id, Map<String, Table> allAggregatedFlows){
        Map<Integer, Set<Flow>> ans = new HashMap<>();
        Map<String, Flow> initial_entries = this.getAllInitialFlows(node_id);
        Map<String, Flow> final_entries = new HashMap<>();
        for(Table table : allAggregatedFlows.values()){
            for(Flow flow: table.getEntries()){
                if(flow.getAction()==Flow.GOTO) continue;
                final_entries.put(flow.getTopic(), flow);
            }
        }
        System.out.println(this.RED+"当前节点："+node_id+", 初始流表项数(源节点聚合前)："+initial_entries.size()+", 最终流表项数："+final_entries.size());
        System.out.println("开始生成过滤表项......"+this.WHITE);
        int num = 0;
        for(Flow flow: initial_entries.values()){
            System.out.println("\t初始表项："+flow);
            String topic = flow.getTopic();
            //找到转发表项
            List<String> all = this.topicTree.getTheAncestors(topic);
            String forward_topic=topic;
            Set<String> exist = final_entries.keySet();
            if(!exist.contains(topic)){//从祖先主题转发
                for(String s : all){
                    if(exist.contains(s) && final_entries.get(s).getMatchPreLen()!=128){
                        forward_topic = s;
                        break;
                    }
                }
            }
            Flow forward_entry = final_entries.get(forward_topic);
            System.out.println("\t转发表项："+forward_entry);
            Set<Integer> need_forward = flow.getOutPorts();
            for(Integer port : forward_entry.getOutPorts()){
                if(!need_forward.contains(port)){//不该从这个端口转发
                    num++;
                    int des = this.p2s.get(node_id+" "+port);//目标节点
                    int src = flow.getSrc_node_id();
                    int in_port = this.inPortAtDes.get(node_id+" "+des);
                    Flow filter_entry = new Flow(src, topic, in_port);//通过源，主题，入端口过滤
                    filter_entry.setAction(Flow.DROP);
                    ans.computeIfAbsent(des, k->new HashSet<>()).add(filter_entry);
                    System.out.println(this.RED+"\t端口 "+port+" 属于聚合引入的端口，为下游节点 "+des+" 生成过滤表项:"+filter_entry+this.WHITE);
                }
            }
        }
        System.out.println(this.RED+"共生成过滤表项数目："+num+this.WHITE);
        return ans;
    }
    public Map<String, Flow> getAllInitialFlows(int node_id){
        Map<String, Flow> re = new HashMap<>();
        Queue<String> queue = new ArrayDeque<>();//主题树根节点的后序遍历序列
        this.topicTree.getOrderedQueue(queue, this.topicTree.root);
        Map<String, Set<Integer>> record = new HashMap<>();//主题，出端口
        while(!queue.isEmpty()){
            //System.out.println(queue.peek());
            TopicTreeEntry topic = this.topicTree.getTopicByName(queue.poll());
            if(topic.tree!=null && topic.isAggregated && topic.aggregatedTopic.equals(topic)){//聚合主题
                for(Path path : topic.tree.allPaths){ // 遍历所有路径，添加当前节点的聚合表项
                    List<Integer> p = path.path;
                    String key = p.get(0)+" " + path.topic;;
                    if(p.contains(node_id) && p.indexOf(node_id)+1<p.size()){
                        int nextNode = p.get(p.indexOf(node_id)+1);
                        int out_port = this.s2sPort.get(node_id+" "+nextNode);
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        outPorts.add(out_port);
                        record.put(key, outPorts);
                    }
                    else if(p.contains(node_id)){//终点
                        Set<Integer> outPorts = record.getOrDefault(key, new HashSet<>());
                        Map<String, Set<String>> wsn2Sub = controllerStart.getLocalSubPub().getLocalWsn2Sub();//wsn-订阅主题集合
                        for(Map.Entry<Integer, String> wsnInfo : graph.wsnInfo.get(node_id).entrySet()){//该节点下的wsn信息（出端口，wsn）
                            String wsn = wsnInfo.getValue();
                            if(wsn2Sub.get(wsn).contains(path.topic)){//该wsn订阅了当前主题
                                outPorts.add(wsnInfo.getKey());
                            }
                        }
                        record.put(key, outPorts);
                    }
                }
                //根据records生成流表
                for(Map.Entry<String, Set<Integer>> entry : record.entrySet()){
                    String[] sa = entry.getKey().split(" ");
                    int src = Integer.parseInt(sa[0]);
                    Flow flow = new Flow(src,sa[1], entry.getValue());
                    re.put(entry.getKey(), flow);
                }
                record.clear();
            }
        }
        return re;
    }

    public Set<TopicTreeEntry> getTheDescendant(String topic_name){
        TopicTreeEntry topic = this.topicTree.getTopicByName(topic_name);
        Set<TopicTreeEntry> re = new HashSet<>();
        if(topic.getChildList().size()==0) return re;
        for(TopicTreeEntry topicTreeEntry : topic.getChildList()){
            if(topicTreeEntry.isAggregated) re.add(topicTreeEntry);
            else re.addAll(getTheDescendant(topicTreeEntry.getTopic()));
        }
        return re;
    }
    public Set<String> getNearestChildren(TopicTreeEntry topic, Set<String> all){
        Set<String> ans = new HashSet<>();
        for(TopicTreeEntry topicTreeEntry : topic.getChildList()){
            if(topicTreeEntry.isAggregated && all.contains(topicTreeEntry.getTopic())){
                ans.add(topicTreeEntry.getTopic());
            }
            else if(!topicTreeEntry.childList.isEmpty()) ans.addAll(getNearestChildren(topicTreeEntry, all));
        }
        return ans;
    }
    public TopicTreeEntry getTheParent(TopicTreeEntry topic, TopicTreeEntry root){
        if(topic.equals(root)) return null;
        TopicTreeEntry re = topic.getParent();
        return re;
        /*while(re!=null && ! (re.isAggregated && all.contains(re.getTopic())) )
            re = re.getParent();
        return re!=null? re : null;*/
    }
    public Boolean portsMostSame(String topic_name, Set<String> targets, Map<String, Set<Integer>> flowInfo){
        if(targets.size()==0) return true;
        int num = 0;
        for(String s : targets){
            System.out.println("\tportsMostSame:"+flowInfo.get( topic_name ) + "——" +flowInfo.get( s ));
            if( portsSame(flowInfo.get( topic_name ), flowInfo.get( s )) ){
                num++;
            }
        }
        if(num > 0 && targets.size()/num <= 2) return true;
        return false;
    }
    public Boolean portsSame(Set<Integer> ports1, Set<Integer> ports2){
        if(ports1==null) return true;
        if(ports1.size()!=ports2.size()) return false;
        for(Integer i : ports1){
            if(!ports2.contains(i)) return false;
        }
        return true;
    }
    public Boolean portsAllSame(String topic_name, Set<String> targets, Map<String, Set<Integer>> flowInfo){
        System.out.println("\tportsAllSame,Compare......");
        if(targets.size()==0) return true;
        for(String s : targets){
            System.out.println("\t"+flowInfo.get( topic_name ) + "——" +flowInfo.get( s ));
            if( !portsSame(flowInfo.get( topic_name ), flowInfo.get( s )) ){
                return false;
            }
        }
        return true;
    }

    public void flowDown(){

    }
}
