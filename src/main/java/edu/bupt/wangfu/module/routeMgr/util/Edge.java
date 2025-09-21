package edu.bupt.wangfu.module.routeMgr.util;

import java.util.HashSet;
import java.util.Set;

/**
 * 边，存储起始和终止节点、长度
 */

public class Edge implements Comparable{
	public int length;
	public Node startNode;
	public Node endNode;
	public int capability;  //节点的总带宽容量
	public int residual;  //节点的剩余带宽容量
	public int weight = 0;  //链路权重

	public int s; //便是流所属的源
	public String topic;
	public int flow=0;

	public Edge() {}

	public Edge(Node startNode, Node endNode, int bandWidth) {//一般用于拓扑中的边
		// TODO Auto-generated constructor stub
		this.startNode = startNode;
		this.endNode = endNode;
		this.capability = bandWidth;
		this.weight = weight;
	}

	public Edge(Node startNode, Node endNode, int bandWidth, int weight) {//一般用于拓扑中的边
		// TODO Auto-generated constructor stub
		this.startNode = startNode;
		this.endNode = endNode;
		this.capability = bandWidth;
		this.weight = weight;
	}

	public Edge(Node startNode, Node endNode, int bandWidth, int s, String topic) {//一般用于路由中的边
		// TODO Auto-generated constructor stub
		this.startNode = startNode;
		this.endNode = endNode;
		this.flow = bandWidth;
		this.s = s;
		this.topic = topic;
	}

	public void setLength(int length){
		this.length = length;
	}
	
	public int getLength(){
		return this.length;
	}
	
	public void setStartNode(Node startNode){
		this.startNode = startNode;
	}
	
	public Node getStartNode(){
		return this.startNode;
	}
	
	public void setEndNode(Node endNode){
		this.endNode = endNode;
	}
	
	public Node getEndNode(){
		return this.endNode;
	}

	//根据边的长度升序排列
	@Override
	public int compareTo(Object o) {
		// TODO Auto-generated method stub
		Edge other = (Edge)o;
		if(this.length > other.length)
			return 1;
		else
			return -1;
	}

	@Override
	public String toString() {
		return "startNode=" + startNode.id +
				", endNode=" + endNode.id +
				", weight=" + weight +
				", capability=" + capability ;
	}
}
