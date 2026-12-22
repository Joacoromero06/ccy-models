package org.example;


import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantDeadlock {
    public void intrinsicDeadlock() throws InterruptedException{
        Object o1 = new Object(); Object o2 = new Object();
        Thread a = new Thread(() -> {
            try {
                synchronized (o1) {
                    Thread.sleep(1000);
                    synchronized (o2) {
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("a interrupted");
            }
        });
        Thread b = new Thread(() -> {
            try {
                synchronized (o2) {
                    Thread.sleep(1000);
                    synchronized (o1) {
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("b interrupted");
            }
        });
        a.start(); b.start(); Thread.sleep(2000);
        a.interrupt(); b.interrupt();
        a.join(); b.join();
    }
    public void reentrantDeadlock() throws InterruptedException {
        ReentrantLock lock1 = new ReentrantLock();
        ReentrantLock lock2 = new ReentrantLock();
        Thread a = new Thread(() -> {
            try {
                lock1.lockInterruptibly();
                Thread.sleep(1000);
                lock2.lockInterruptibly();
            } catch (InterruptedException e) {
                System.out.println("thread a interrupted");
            }
        });
        Thread b = new Thread(() -> {
           try {
               lock2.lockInterruptibly();
               Thread.sleep(1000);
               lock1.lockInterruptibly();
           } catch (InterruptedException _) {
               System.out.println("thread b interrupted");
           }
        });
        a.start(); b.start(); Thread.sleep(2000);
        a.interrupt(); b.interrupt();
        a.join(); b.join();
    }
    public void livelock() throws InterruptedException {
        ReentrantLock lock1 = new ReentrantLock();
        ReentrantLock lock2 = new ReentrantLock();

        Thread a = new Thread(() -> {
           try {
               lock1.lock();
               Thread.sleep(1000); // ensure b lock lock2
               if (lock2.tryLock(1000, TimeUnit.MILLISECONDS))
                   System.out.println("a hold lock2");
               else
                   System.out.println("a fail locking lock2");
           } catch (InterruptedException _) {}
        });
        Thread b = new Thread(() -> {
            try {
                lock2.lock();
                Thread.sleep(1000);
                if (lock1.tryLock(1000, TimeUnit.MILLISECONDS))
                    System.out.println("b hold lock1");
                else
                    System.out.println("b fail locking lock1");
            } catch (InterruptedException _) {}
        });
        a.start(); b.start();
        Thread.sleep(2000);
    }
    public static void main() {
        ReentrantDeadlock rd = new ReentrantDeadlock();
        try {
            rd.livelock();
        } catch (InterruptedException _) {}
    }
}
