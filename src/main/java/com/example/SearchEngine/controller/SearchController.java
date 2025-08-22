package com.example.SearchEngine.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.SearchEngine.model.Document;
import com.example.SearchEngine.service.InvertedIndexService;
import com.example.SearchEngine.service.SearchService;

@RestController
@RequestMapping("/api")
public class SearchController {
    
    private final SearchService searchService;
    private final InvertedIndexService invertedIndexService;

    public SearchController(SearchService searchService, InvertedIndexService invertedIndexService){
        this.searchService = searchService;
        this.invertedIndexService = invertedIndexService;
    }

    @PostMapping("/documents")
    public String addDocument(@RequestBody String content){
        String id = UUID.randomUUID().toString();
        invertedIndexService.addDocument(new Document(id, content));
        return "Document added with id: " + id;
    }

    @GetMapping("/search")
    public List<String> search(
        @RequestParam String query,
        @RequestParam(defaultValue = "10") int limit,
        @RequestParam(defaultValue = "1") int page){
        return searchService.search(query, limit, page);
    }
}
