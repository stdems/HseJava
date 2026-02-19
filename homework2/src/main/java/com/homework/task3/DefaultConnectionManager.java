package com.homework.task3;
import java.util.Random;

public class DefaultConnectionManager implements ConnectionManager {
    private final Random randnum;
    private final double badConnectionChance;
    private final double executeFailChance;
    public DefaultConnectionManager(Random randnum, double badConnectionChance, double executeFailChance) {
        this.randnum = randnum;
        this.badConnectionChance = badConnectionChance;
        this.executeFailChance = executeFailChance;
    }

    @Override
    public Connection getConnection() {
        if (randnum.nextDouble() < badConnectionChance) {
            return new FaultyConnection(randnum, executeFailChance);
        }
        return new StableConnection();
    }
}