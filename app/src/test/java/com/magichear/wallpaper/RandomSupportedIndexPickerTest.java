package com.magichear.wallpaper;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class RandomSupportedIndexPickerTest {

    @Test(expected = IllegalArgumentException.class)
    public void throwsWhenRandomIsNull() {
        new RandomSupportedIndexPicker((java.util.Random) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwsWhenRandomSourceIsNull() {
        new RandomSupportedIndexPicker((RandomSupportedIndexPicker.RandomSource) null);
    }

    @Test
    public void retriesUntilFindsSupportedEntry() {
        RandomSupportedIndexPicker picker = new RandomSupportedIndexPicker(new SequenceRandomSource(0, 0, 0));
        int selectedIndex = picker.pickIndex(Arrays.asList(false, false, true));
        assertEquals(2, selectedIndex);
    }

    @Test
    public void returnsMinusOneWhenNoSupportedEntries() {
        RandomSupportedIndexPicker picker = new RandomSupportedIndexPicker(new SequenceRandomSource(0, 1, 2));
        int selectedIndex = picker.pickIndex(Arrays.asList(false, false, false));
        assertEquals(-1, selectedIndex);
    }

    @Test
    public void returnsMinusOneWhenListIsEmpty() {
        RandomSupportedIndexPicker picker = new RandomSupportedIndexPicker(new SequenceRandomSource());
        int selectedIndex = picker.pickIndex(Collections.emptyList());
        assertEquals(-1, selectedIndex);
    }

    private static final class SequenceRandomSource implements RandomSupportedIndexPicker.RandomSource {

        private final int[] values;
        private int index;

        SequenceRandomSource(int... values) {
            this.values = values;
        }

        @Override
        public int nextInt(int bound) {
            if (values.length == 0) {
                return 0;
            }

            int value = values[index % values.length];
            index++;

            int normalized = value % bound;
            return normalized < 0 ? normalized + bound : normalized;
        }
    }
}
