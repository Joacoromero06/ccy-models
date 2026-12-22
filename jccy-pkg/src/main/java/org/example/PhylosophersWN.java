package org.example;

import java.util.concurrent.locks.ReentrantLock;

public class PhylosopherWN extends Thread{
    PhylosophersWN left, right;
    ReentrantLock mutexTable;
    boolean eating = true;

    public void think() throws InterruptedException {
        mutexTable.lock();
        try {
            eating = false;
            left.notify();
            right.notify();
        } finally { mutexTable.unlock(); }
        System.out.println("thinking ...");
        Thread.sleep(1000);
    }
    public void eat() {
        mutexTable.lock();
        try {
            while (left.eating || right.eating) {
                mutexTable.unlock();
                wait();
            }
            eating = true;
            System.out.println("eating ...");
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            eat();
        } finally { mutexTable.unlock(); }
    }
    public void run() {
        try {
            while (true) {
                think();
                eat();
            }
        } catch (InterruptedException _) {}
    }

    public static void main(String[] args) {
        ReentrantLock table = new ReentrantLock();
        PhylosopherWN[] phylosophers = new PhylosopherCV[5];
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
