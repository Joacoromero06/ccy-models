package org.example;

import javax.print.DocFlavor;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class DiningPhilosophers {
    public static class Phylosopher extends Thread{
        private Object leftFork, rightFork;
        private Random rand;
        private int id, timeThinking, timeEating;
        public static volatile int n = 0;

        public Phylosopher(Object l, Object r) {
            id = n;
            n++;
            this.leftFork = l;
            this.rightFork = r;
            this.rand = new Random();
            this.timeEating = this.timeThinking = 1000;
        }
        public Phylosopher(Object l, Object r, int timeThinking, int timeEating) {
            id = n;
            n++;
            this.leftFork = l;
            this.rightFork = r;
            this.rand = new Random();
            this.timeThinking = timeThinking;
            this.timeEating = timeEating;
        }

        public void run() {
            while (true) {
                System.out.println("(P" + id + ") thinking...");
                try {
                    Thread.sleep(rand.nextInt(timeThinking));
                } catch (InterruptedException _) {}
                synchronized (leftFork) {
                    synchronized (rightFork) {
                        System.out.println("(P" + id + ") eating...");
                        try {
                            Thread.sleep(rand.nextInt(timeEating));
                        } catch (InterruptedException _) {}
                    }
                }
            }
        }

    }
    public static class Phylosopher2 extends Thread {
        private ReentrantLock leftFork, rightFork;
        public static volatile int n = 0;
        private int thinkingTime, eatingTime;
        public final int id;
        public Phylosopher2(ReentrantLock l, ReentrantLock r) {
            id = n;
            n++;
            leftFork = l;
            rightFork = r;
            thinkingTime = eatingTime = 1000;
        }
        public void run() {
            try {
                while (true) {
                    System.out.println("(P" + id + ") thinking...");
                    Thread.sleep(thinkingTime);

                    leftFork.lock();
                    try {
                        if (rightFork.tryLock(1000, TimeUnit.MILLISECONDS)) {
                            try {
                                System.out.println("(P" + id + ") eating...");
                                Thread.sleep(eatingTime);
                            } finally { rightFork.unlock(); }
                        } else {
                            System.out.println("(P" + id + ") fail locking rightFork");
                        }
                    } finally { leftFork.unlock(); }
                }
            } catch (InterruptedException _) {}
        }
    }
    public static void deadlockDining() {
        Object[] forks = new Object[5];
        Phylosopher[] phylosophers = new Phylosopher[5];
        for (int i = 0; i < 5; ++i) phylosophers[i] = new Phylosopher(i, (i+1)%5);
        for (int i = 0; i < 5; ++i) phylosophers[i].start();
        try {
            for (int i = 0; i < 5; ++i) phylosophers[i].join();
        } catch (InterruptedException _) {}
    }
    public static void solveDining() {
        Object[] forks = new Object[5];
        Phylosopher[] phylosophers = new Phylosopher[5];
        for (int i = 0; i < 5; ++i)
            if ((i+1)%5 < i)
                phylosophers[i] = new Phylosopher((i+1) % 5, i);
            else
                phylosophers[i] = new Phylosopher(i, (i+1) % 5);
        for (int i = 0; i < 5; ++i) phylosophers[i].start();
        try {
            for (int i = 0; i < 5; ++i) phylosophers[i].join();
        } catch (InterruptedException _) {}


    }
    public static void dining(int n, int timeThinking, int timeEating) {
        int[] timesE = new int[n];
        for (int i = 0; i < n; ++i) timesE[i] = timeEating;
        int[] timesT = new int[n];
        for (int i = 0; i < n; ++i) timesT[i] = timeThinking;

        Object[] forks = new Object[n];
        Phylosopher[] phylosophers = new Phylosopher[n];
        for (int i = 0; i < n; ++i) phylosophers[i] = new Phylosopher(i, (i+1)%5, timesT[i], timesE[i]);
        for (int i = 0; i < n; ++i) phylosophers[i].start();
        try {
            for (int i = 0; i < n; ++i) phylosophers[i].join();
        } catch (InterruptedException _) {}
    }
    public static void livelock(int n) {
        ReentrantLock[] forks = new ReentrantLock[n];
        for (int i = 0; i < n; ++i) forks[i] = new ReentrantLock();
        Phylosopher2[] phylosopher2s = new Phylosopher2[n];
        for (int i = 0; i < n; ++i) phylosopher2s[i] = new Phylosopher2(forks[i], forks[(i+1) % n]);
        for (int i = 0; i < n; ++i) phylosopher2s[i].start();
        try {
            for (int i = 0; i < n; ++i) phylosopher2s[i].join();
        } catch (InterruptedException _) {}
    }
    public static void main() {
        livelock(3);
    }
}
