package org.example;

import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentSortedLLD {
    private static class Node {
        Node prev, next;
        int data;
        ReentrantLock lock;
        public Node(Node l, Node r, int x) { prev = l; next = r; data = x; lock = new ReentrantLock(); }
        public Node() {}
    }
    private final Node head;
    private final Node tail;

    public ConcurrentSortedLLD() {
        head = new Node();
        tail = new Node();
        head.next = tail;
        tail.prev = head;
    }

    public void insert(int x) {
        Node current = head;
        current.lock.lock();
        Node next = current.next;
        try { while (true) {
            next.lock.lock();
            try { if (next == tail || next.data >= x) {
                Node nuevo = new Node(current, next, x);
                current.next = nuevo;
                next.prev = nuevo;
                return;
            } } finally { current.lock.unlock(); }
            current = next;
            next = next.next;
        } } finally { next.lock.unlock(); }
    }
    public void insert2(int x) {
        Node current = head;
        current.lock.lock();
        Node next = current.next;
        while (next != tail && next.data < x) {
            current.lock.unlock();
            current = next;
            next = next.next;
            next.lock.lock();
        }
        if (next != tail) {
            Node nuevo = new Node(current, next, x);
            current.next = next.prev = nuevo;
        }
    }
    public int size() {
        Node current = tail;
        int count = 0;
        while (current.prev != head) {
            ReentrantLock lock = current.lock;
            lock.lock();
            try {
                count ++;
                current = current.prev;
            } finally { lock.unlock(); }
            current = current.prev;
        }
        return count;
    }
}
