package com.homework.task3;
import java.util.Random;

public class FaultyConnection implements Connection {
    private final Random random;
    private final double executeFailChance;
    public FaultyConnection(Random random, double executeFailChance) {
        this.random = random;
        this.executeFailChance = executeFailChance;
    }

    @Override
    public void execute(String command) {
        if (random.nextDouble() < executeFailChance) {
            throw new ConnectionException("Execution failed");
        }
    }

    @Override
    public void close() {
    }
}