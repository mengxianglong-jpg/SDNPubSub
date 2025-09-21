package edu.bupt.wangfu.module.util.store;

import edu.bupt.wangfu.info.device.User;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 本地发布订阅情况
 */
@Data
@Component
public class LocalSubPub {
    //本地订阅表，key —— 用户信息，value —— 订阅主题
    private Map<User, List<String>> localSubMap = new HashMap<>();

    //本地发布表，key —— 用户信息，value —— 发布主题
    private Map<User, List<String>> localPubMap = new HashMap<>();

    //本地（用户， 所属wsn地址）
    private Map<User, String> localUser2Wsn = new HashMap<>();

    //本地（wsn地址，订阅主题）
    private Map<String, Set<String>> localWsn2Sub = new HashMap<>();

    //本地（wsn地址，发布主题）
    private Map<String, Set<String>> localWsn2Pub = new HashMap<>();

    private ArrayList<String> subList = new ArrayList<>();
}
