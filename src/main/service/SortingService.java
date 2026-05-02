package xyz.hnd.dsa.service;

import xyz.hnd.dsa.model.Patient;
import java.util.ArrayList;
import java.util.List;

/**
 * Sorting utilities for patients by age.
 * 
 * Note: These methods accept and return List<Patient> because sorting
 * requires random access, which is not available in Stack ADT.
 * 
 * In the main application flow:
 * - Stack is converted to List for sorting (in Main.java)
 * - Sorted List is displayed without modifying the original stack
 */
public class SortingService {

    // Bubble sort: simple O(n^2) algorithm, good for explanation
    public List<Patient> bubbleSortByAge(List<Patient> original) {
        List<Patient> list = new ArrayList<>(original); 
        int n = list.size();
        boolean swapped;
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (list.get(j).getAge() > list.get(j + 1).getAge()) {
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
    public List<Patient> mergeSortByAge(List<Patient> original) {
        List<Patient> list = new ArrayList<>(original);
        if (list.size() <= 1) {
            return list;
        }
        mergeSort(list, 0, list.size() - 1);
        return list;
    }

    private void mergeSort(List<Patient> list, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    private void merge(List<Patient> list, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        List<Patient> L = new ArrayList<>(n1);
        List<Patient> R = new ArrayList<>(n2);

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
}