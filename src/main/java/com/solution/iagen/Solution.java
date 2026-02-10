package com.solution.iagen;

import java.util.*;

public class Solution {
    public int[] findConcatenatedWordIndices(String s, String[] words) {
        if (s == null || s.length() == 0 || words == null || words.length == 0) {
            return new int[0];
        }

        int wordLen = words[0].length();
        int wordCount = words.length;
        int totalLen = wordLen * wordCount; // NOTE: NOT USED
        int sLen = s.length();

        // Frequency map for the required words
        Map<String, Integer> targetCounts = new HashMap<>();
        for (String word : words) {
            targetCounts.put(word, targetCounts.getOrDefault(word, 0) + 1); 
        }

        // List to store [start, end] pairs. Using arrays of int for pairs.
        List<int[]> collectedIndices = new ArrayList<>();

        // Iterate through all possible offsets (0 to wordLen - 1)
        for (int i = 0; i < wordLen; i++) {
            int left = i;
            int right = i;
            Map<String, Integer> currentCounts = new HashMap<>();
            int validWordsInWindow = 0;

            // Slide the window with steps of wordLen
            while (right + wordLen <= sLen) {
                String sub = s.substring(right, right + wordLen);
                right += wordLen;

                if (targetCounts.containsKey(sub)) {
                    currentCounts.put(sub, currentCounts.getOrDefault(sub, 0) + 1);
                    validWordsInWindow++;

                    // If we have more of 'sub' than needed, shrink from the left
                    while (currentCounts.get(sub) > targetCounts.get(sub)) {
                        String leftSub = s.substring(left, left + wordLen);
                        currentCounts.put(leftSub, currentCounts.get(leftSub) - 1);
                        validWordsInWindow--;
                        left += wordLen;
                    }

                    // Check if we have a valid concatenated substring
                    if (validWordsInWindow == wordCount) {
                        // We found a valid window from 'left' to 'right'
                        // Capture indices of individual words inside this window
                        for (int k = 0; k < wordCount; k++) {
                            int startIdx = left + (k * wordLen);
                            int endIdx = startIdx + wordLen - 1;
                            collectedIndices.add(new int[]{startIdx, endIdx});
                        }

                        // To continue finding overlaps, slide left forward by one word
                        String leftSub = s.substring(left, left + wordLen);
                        currentCounts.put(leftSub, currentCounts.get(leftSub) - 1);
                        validWordsInWindow--;
                        left += wordLen;
                    }
                } else {
                    // Encountered a word not in the target list, reset window
                    currentCounts.clear();
                    validWordsInWindow = 0;
                    left = right;
                }
            }
        }

        // The problem requires output sorted by index. 
        // Since we processed by offsets, the list is not guaranteed to be sorted.
        Collections.sort(collectedIndices, (a, b) -> Integer.compare(a[0], b[0]));

        // Flatten the list into an int array
        int[] result = new int[collectedIndices.size() * 2];
        int idx = 0;
        for (int[] pair : collectedIndices) {
            result[idx++] = pair[0];
            result[idx++] = pair[1];
        }

        return result;
    }

    public static void main(String[] args) {
        Solution sol = new Solution();

        // Example 1
        String s = "afoobarb";
        String[] words = {"foo", "bar"};
        int[] result = sol.findConcatenatedWordIndices(s, words);
        System.out.println(Arrays.toString(result)); 
        // Output: [0, 2, 3, 5, 9, 11, 12, 14]

        // Example 2 (FAILING CASE)
        String s2 = "abababab";
        String[] words2 = {"ab", "ba"};
        // "aa" at 0: [0,0], [1,1]
        // "aa" at 1: [1,1], [2,2]
        // "aa" at 2: [2,2], [3,3]
        // ...
        int[] result2 = sol.findConcatenatedWordIndices(s2, words2);
        System.out.println(Arrays.toString(result2));
    }
}