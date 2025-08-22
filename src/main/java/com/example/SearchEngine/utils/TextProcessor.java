package com.example.SearchEngine.utils;

import java.util.ArrayList;
import java.util.List;
import org.apache.lucene.analysis.en.PorterStemFilter;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.core.LowerCaseFilter;
import org.apache.lucene.analysis.core.WhitespaceTokenizer;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import java.io.StringReader;

public class TextProcessor {
    
    public static List<String> tokenizeAndStem(String text) {
        List<String> result = new ArrayList<>();
        try {
            Analyzer analyzer = new Analyzer() {
                @Override
                protected TokenStreamComponents createComponents(String fieldName) {
                    WhitespaceTokenizer tokenizer = new WhitespaceTokenizer();
                    TokenStream filter = new LowerCaseFilter(tokenizer);
                    filter = new PorterStemFilter(filter);
                    return new TokenStreamComponents(tokenizer, filter);
                }
            };

            TokenStream tokenStream = analyzer.tokenStream(null, new StringReader(
                text.replaceAll("[^a-zA-Z0-9 ]"," ")
            ));
            CharTermAttribute attr = tokenStream.addAttribute(CharTermAttribute.class);
            tokenStream.reset();
            while (tokenStream.incrementToken()) {
                String token = attr.toString();
                if (!StopWords.isStopWord(token)) {
                    result.add(token);
                }
            }
            tokenStream.end();
            tokenStream.close();
            analyzer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
