package com.homework.task3;
import java.util.Random;

public class FaultyConnectionManager implements ConnectionManager {
    private final Random randnum;
    private final double badConnectionChance;
    public FaultyConnectionManager(Random randnum, double badConnectionChance) {
        this.randnum = randnum;
        this.badConnectionChance = badConnectionChance;
    }

    @Override
    public Connection getConnection() {
        return new FaultyConnection(randnum, badConnectionChance);
    }
}