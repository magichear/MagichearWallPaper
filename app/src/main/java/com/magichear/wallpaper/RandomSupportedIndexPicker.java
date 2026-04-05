package com.magichear.wallpaper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class RandomSupportedIndexPicker {

    interface RandomSource {
        int nextInt(int bound);
    }

    private final RandomSource randomSource;

    public RandomSupportedIndexPicker(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("random must not be null");
        }
        this.randomSource = random::nextInt;
    }

    RandomSupportedIndexPicker(RandomSource randomSource) {
        if (randomSource == null) {
            throw new IllegalArgumentException("randomSource must not be null");
        }
        this.randomSource = randomSource;
    }

    public int pickIndex(List<Boolean> supportedFlags) {
        if (supportedFlags == null || supportedFlags.isEmpty()) {
            return -1;
        }

        List<Integer> remainingIndices = new ArrayList<>(supportedFlags.size());
        for (int index = 0; index < supportedFlags.size(); index++) {
            remainingIndices.add(index);
        }

        while (!remainingIndices.isEmpty()) {
            int randomPosition = randomSource.nextInt(remainingIndices.size());
            int candidateIndex = remainingIndices.remove(randomPosition);
            if (Boolean.TRUE.equals(supportedFlags.get(candidateIndex))) {
                return candidateIndex;
            }
        }

        return -1;
    }
}
