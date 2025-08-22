package com.example.SearchEngine.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.SearchEngine.model.Document;
import com.example.SearchEngine.utils.TextProcessor;

@Service
public class InvertedIndexService {
    
    //this index will store the term -> (docId -> frequency of the term)
    // banana -> {doc1, 2} {doc2, 1}
    private final Map<String, Map<String, Integer>> index = new ConcurrentHashMap<>();

    private final Map<String, Document> documents = new ConcurrentHashMap<>();

    public void addDocument(Document doc){
        documents.put(doc.getId(), doc);
        List<String> tokens = TextProcessor.tokenizeAndStem(doc.getContent());
        Map<String , Integer> termFreq = new HashMap<>();
        for(String token: tokens){
            termFreq.put(token, termFreq.getOrDefault(tokens, 0) + 1);
        }
        for(Map.Entry<String,Integer> e : termFreq.entrySet()){
            index.computeIfAbsent(e.getKey(), k -> new ConcurrentHashMap<>())
            .put(doc.getId(), e.getValue());
        }  
    }

    public Map<String, Map<String, Integer>> getIndex(){
        return index;
    }

    public Map<String, Document> getDocuments(){
        return documents;
    }

    public int getDocumentCount(){
        return documents.size();
    }

}
