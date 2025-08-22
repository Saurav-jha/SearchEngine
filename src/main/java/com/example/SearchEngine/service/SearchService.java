package com.example.SearchEngine.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.SearchEngine.model.Document;
import org.springframework.stereotype.Service;

import com.example.SearchEngine.utils.TextProcessor;

@Service
public class SearchService {
    
    private final InvertedIndexService invertedIndexService;

    public SearchService(InvertedIndexService invertedIndexService){
        this.invertedIndexService = invertedIndexService;
    }

    public List<String> search(String query, int limit, int page){
        List<String> terms = TextProcessor.tokenizeAndStem(query);
        List<Map.Entry<String, Double>> results = getEntryList(terms);
        results.sort((a,b) -> Double.compare(b.getValue(), a.getValue()));

        // pagination: calculate fromIndex and toIndex
        int fromIndex = Math.max(0, (page - 1) * limit);
        int toIndex = Math.min(results.size(), fromIndex + limit);
        if (fromIndex >= results.size()) {
            return Collections.emptyList();
        }
        Map<String, Document> docs = invertedIndexService.getDocuments();
        List<String> contents = new ArrayList<>();
        for (Map.Entry<String, Double> entry : results.subList(fromIndex, toIndex)) {
            Document doc = docs.get(entry.getKey());
            if (doc != null) {
                contents.add(doc.getContent());
            }
        }
        return contents;
    }

    private List<Map.Entry<String, Double>> getEntryList(List<String> terms) {
        Map<String, Double> docScores = new HashMap<>();
        int noOfDocs = invertedIndexService.getDocumentCount();
        Map<String, Map<String,Integer>> index = invertedIndexService.getIndex();
        for(String term: terms){
            Map<String,Integer> posting = index.get(term);
            if(posting == null) continue;
            //df - in how many documents this term is present
            int df = posting.size();
            double idf = Math.log((double)noOfDocs / (df + 1));

            for(Map.Entry<String,Integer> e: posting.entrySet()){
                String docId = e.getKey();
                //tf - frequency of term in a doc
                int tf = e.getValue();
                double score = (double)tf * idf;
                docScores.put(docId, docScores.getOrDefault(docId, 0.0) + score);
            }
        }
        return new ArrayList<>(docScores.entrySet());
    }

}
