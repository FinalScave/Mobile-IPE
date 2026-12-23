package com.rapid.api.component.input;

import java.util.List;

/**
 * 用户输入请求链
 */
public class InputRequestChain {
    /**
     * 此处使用链式结构，使得用户交互可以链式触发
     */
    public InputRequestChain next;
    public InputRequest request;

    public InputRequestChain(InputRequest request) {
        this.request = request;
    }

    public static InputRequestChain from(InputRequestChain[] interactions) {
        InputRequestChain head = interactions[0];
        InputRequestChain node = head;
        for (int i = 1; i < interactions.length; i++) {
            node.next = interactions[i];
            node = interactions[i];
        }
        return head;
    }

    public static InputRequestChain from(List<InputRequestChain> interactions) {
        InputRequestChain head = interactions.get(0);
        InputRequestChain node = head;
        for (int i = 1; i < interactions.size(); i++) {
            InputRequestChain curr = interactions.get(i);
            node.next = curr;
            node = curr;
        }
        return head;
    }
}
