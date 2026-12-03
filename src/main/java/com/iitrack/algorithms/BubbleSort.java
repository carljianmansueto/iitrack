package com.iitrack.algorithms;

import java.util.Comparator;
import java.util.List;

/** Bubble sort: repeatedly swaps neighbours that are out of order. Stops early when a pass makes no swaps. */
public final class BubbleSort {
    private BubbleSort() {}

    public static <T> void sort(List<T> list, Comparator<? super T> order) {
        int n = list.size();
        boolean swapped;
        do {
            swapped = false;
            for (int i = 1; i < n; i++) {
                if (order.compare(list.get(i - 1), list.get(i)) > 0) {
                    T temp = list.get(i - 1);
                    list.set(i - 1, list.get(i));
                    list.set(i, temp);
                    swapped = true;
                }
            }
            n--; // the largest item of this pass is now in its final place
        } while (swapped);
    }
}
