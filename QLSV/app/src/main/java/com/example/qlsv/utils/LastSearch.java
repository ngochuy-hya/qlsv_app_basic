package com.example.qlsv.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class LastSearch {
    private static final String PREF_NAME = "last_search_pref";
    private static final String KEY_SEARCH_LIST = "last_search_list";
    private static final int MAX_ITEMS = 10;

    private SharedPreferences sharedPreferences;

    public LastSearch(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSearch(String keyword) {
        List<String> currentList = getSearchList();
        currentList.remove(keyword); // Tránh trùng
        currentList.add(0, keyword); // Thêm lên đầu

        if (currentList.size() > MAX_ITEMS) {
            currentList = currentList.subList(0, MAX_ITEMS);
        }

        sharedPreferences.edit().putStringSet(KEY_SEARCH_LIST, new HashSet<>(currentList)).apply();
    }

    public List<String> getSearchList() {
        return new ArrayList<>(sharedPreferences.getStringSet(KEY_SEARCH_LIST, new HashSet<>()));
    }

    public void removeSearch(String keyword) {
        List<String> currentList = getSearchList();
        currentList.remove(keyword);
        sharedPreferences.edit().putStringSet(KEY_SEARCH_LIST, new HashSet<>(currentList)).apply();
    }

    public void clearAll() {
        sharedPreferences.edit().remove(KEY_SEARCH_LIST).apply();
    }
}
