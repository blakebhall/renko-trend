package com.rabbitholecapital.renkotrend.thread;

public interface Worker extends Runnable{

    String getName();
    Integer getPriority();
}
