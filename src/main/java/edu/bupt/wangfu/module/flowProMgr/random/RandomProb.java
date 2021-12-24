package edu.bupt.wangfu.module.flowProMgr.random;/**
 * Created by IntelliJ IDEA.
 * User: 15373
 * Date: 2020/12/6
 */

/**
 * Created by-logan on 2020/12/6.
 */

public class RandomProb {
    private double prob;
    public int rand;
    public  RandomProb(double prob){
        this.prob = prob;
        this.rand = (int)(1 + Math.random()*100);
    }
    public void set(double p){
        this.prob = p;
    }
    public double get(){
        return this.prob;
    }
    public int getRand(){
        return this.rand;
    }
    public boolean isInPro(){
        return this.rand <= prob * 100;
    }

    public static void main(String[] args) {
        for(int i=0;i<10;i++){
            RandomProb r = new RandomProb(0.1);
            System.out.println(r.getRand());
            System.out.println(r.isInPro());
        }
    }
}
