package org.example;

import java.awt.desktop.AppHiddenEvent;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class PhylosopherCV extends Thread {
    ReentrantLock table;
    boolean eating;
    PhylosopherCV left;
    PhylosopherCV right;
    Condition condition;
    Random rand;
    int id;
    static volatile int n;

    public PhylosopherCV(ReentrantLock table) {
        id = n++;
        this.table = table;
        eating = false;
        condition = table.newCondition();
        rand = new Random();
    }
    public void setLeft(PhylosopherCV l) {this.left = l;}
    public void setRight(PhylosopherCV r) {this.right = r;}
    private void think() throws InterruptedException {
        table.lock();
        try {
            eating = false;
            left.condition.signal();
            right.condition.signal();
        } finally { table.unlock(); }
        System.out.println("(P" + id + ") thinking...");
        Thread.sleep(1000);
    }
    private void eat() throws InterruptedException {
        table.lock();
        try {
            while (left.eating || right.eating)
                condition.await();
            eating = true;
        } finally { table.unlock(); }
        System.out.println("(P" + id + ") eating...");
        Thread.sleep(1000);
    }
    public void run() {
        try {
            while (true) {
                think();
                eat();
            }
        } catch (InterruptedException _){}
    }

    public static void main(String[] args) {
        ReentrantLock table = new ReentrantLock();
        PhylosopherCV[] phylosophers = new PhylosopherCV[5];
        for (int i = 0; i < 5; ++i) phylosophers[i] = new PhylosopherCV(table);
        for (int i = 0; i < 5; ++i) {
            phylosophers[i].setLeft(phylosophers[(5+i-1) % 5]);
            phylosophers[i].setRight(phylosophers[(i+1) % 5]);
        }
        for (int i = 0; i < 5; ++i) phylosophers[i].start();
        try {
            for (int i = 0; i < 5; ++i) phylosophers[i].join();
        } catch (InterruptedException _) {}
    }
}
