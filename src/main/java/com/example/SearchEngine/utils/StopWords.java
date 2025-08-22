package com.example.SearchEngine.utils;

import java.util.HashSet;
import java.util.Set;

public class StopWords {
    private static final Set<String> STOP_WORDS = new HashSet<>(Set.of(
        "the","is","and","a","an","of","on","in","to","with","for","this","that"
    ));

    public static boolean isStopWord(String word) {
        return STOP_WORDS.contains(word);
    }
}
