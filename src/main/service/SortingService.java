package service;

import java.time.LocalTime;

import ds.LinkedListImpl;
import model.Patient;

/**
 * Sorting utilities for patients by age.
 * 
 * Note: These methods accept and return LinkedListImpl<Patient> because sorting
 * requires random access, which is provided by LinkedListImpl.
 * 
 * In the main application flow:
 * - Stack is converted to LinkedListImpl for sorting (in Main.java)
 * - Sorted LinkedListImpl is displayed without modifying the original stack
 */
public class SortingService {

    // Bubble sort: simple O(n^2) algorithm
    //  `ascending` flag: true => ascending (youngest first), false => descending
    public LinkedListImpl<Patient> bubbleSortByAge(LinkedListImpl<Patient> original, boolean ascending) {
        LinkedListImpl<Patient> list = new LinkedListImpl<>();
        for (int i = 0; i < original.size(); i++) {
            list.add(original.get(i));
        }
        int n = list.size();
        boolean swapped;
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                boolean needSwap = ascending
                        ? list.get(j).getAge() > list.get(j + 1).getAge()
                        : list.get(j).getAge() < list.get(j + 1).getAge();
                if (needSwap) {
                    Patient temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return list;
    }

    // Merge sort: O(n log n), better for large datasets
    public LinkedListImpl<Patient> mergeSortByAge(LinkedListImpl<Patient> original) {
        LinkedListImpl<Patient> list = new LinkedListImpl<>();
        for (int i = 0; i < original.size(); i++) {
            list.add(original.get(i));
        }
        if (list.size() <= 1) {
            return list;
        }
        mergeSort(list, 0, list.size() - 1);
        return list;
    }

    private void mergeSort(LinkedListImpl<Patient> list, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    private void merge(LinkedListImpl<Patient> list, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        LinkedListImpl<Patient> L = new LinkedListImpl<>();
        LinkedListImpl<Patient> R = new LinkedListImpl<>();

        for (int i = 0; i < n1; i++) {
            L.add(list.get(left + i));
        }
        for (int j = 0; j < n2; j++) {
            R.add(list.get(mid + 1 + j));
        }

        int i = 0, j = 0;
        int k = left;

        while (i < n1 && j < n2) {
            if (L.get(i).getAge() <= R.get(j).getAge()) {
                list.set(k, L.get(i));
                i++;
            } else {
                list.set(k, R.get(j));
                j++;
            }
            k++;
        }

        while (i < n1) {
            list.set(k, L.get(i));
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, R.get(j));
            j++;
            k++;
        }
    }

    // Selection sort for time slots represented as "HH:mm" strings.
    // ascending=true => earliest to latest (AM to PM)
    public LinkedListImpl<String> selectionSortSlots(LinkedListImpl<String> original, boolean ascending) {
        LinkedListImpl<String> list = new LinkedListImpl<>();
        for (int i = 0; i < original.size(); i++) {
            list.add(original.get(i));
        }
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int targetIndex = i;
            LocalTime targetTime = LocalTime.parse(list.get(i));
            for (int j = i + 1; j < n; j++) {
                LocalTime t = LocalTime.parse(list.get(j));
                boolean shouldChoose = ascending ? t.isBefore(targetTime) : t.isAfter(targetTime);
                if (shouldChoose) {
                    targetIndex = j;
                    targetTime = t;
                }
            }
            if (targetIndex != i) {
                String tmp = list.get(i);
                list.set(i, list.get(targetIndex));
                list.set(targetIndex, tmp);
            }
        }
        return list;
    }
}