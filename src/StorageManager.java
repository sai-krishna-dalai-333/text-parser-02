import java.io.*;
import java.util.*;

public class StorageManager {
    private Map<String, Integer> termToId = new TreeMap<>();
    private Map<Integer, String> idToTerm = new TreeMap<>();
    private Map<String, Integer> fileRegistry = new TreeMap<>();
    private Set<String> ignoredWords = new HashSet<>();
    private int termIdCounter = 0;

    private Map<Integer, Map<Integer, Integer>> forwardIndex = new TreeMap<>();
    private Map<Integer, Map<Integer, Integer>> invertedIndex = new TreeMap<>();

    public void initStopWords(String filepath) throws IOException {
        BufferedReader fileReader = new BufferedReader(new FileReader(filepath));
        String row;
        while ((row = fileReader.readLine()) != null) {
            String formatWord = row.trim().toLowerCase();
            if (formatWord.length() > 0) {
                ignoredWords.add(formatWord);
            }
        }
        fileReader.close();
    }

    public boolean checkStopWord(String w) {
        return ignoredWords.contains(w);
    }

    public void insertDocument(String docName, int generatedId) {
        fileRegistry.put(docName, generatedId);
    }

    
    public void addTermOccurrence(String word, int docId) {
        if (!termToId.containsKey(word)) {
            termIdCounter++;
            termToId.put(word, termIdCounter);
            idToTerm.put(termIdCounter, word);
        }
        int wordId = termToId.get(word);

        forwardIndex.putIfAbsent(docId, new TreeMap<>());
        Map<Integer, Integer> docWordCounts = forwardIndex.get(docId);
        docWordCounts.put(wordId, docWordCounts.getOrDefault(wordId, 0) + 1);
        invertedIndex.putIfAbsent(wordId, new TreeMap<>());
        Map<Integer, Integer> wordDocCounts = invertedIndex.get(wordId);
        wordDocCounts.put(docId, wordDocCounts.getOrDefault(docId, 0) + 1);
    }

    public Integer getTermId(String term) {
        return termToId.get(term);
    }

    
    public Map<Integer, Integer> getInvertedIndexForTerm(int wordId) {
        return invertedIndex.getOrDefault(wordId, new TreeMap<>());
    }

    public void exportIndices(String forwardPath, String invertedPath) throws IOException {
        BufferedWriter fOut = new BufferedWriter(new FileWriter(forwardPath));
        for (Map.Entry<Integer, Map<Integer, Integer>> entry : forwardIndex.entrySet()) {
            StringBuilder sb = new StringBuilder();
            sb.append(entry.getKey()).append(":");
            for (Map.Entry<Integer, Integer> termFreq : entry.getValue().entrySet()) {
                sb.append(" ").append(termFreq.getKey()).append(": ").append(termFreq.getValue()).append(";");
            }
            fOut.write(sb.toString() + "\n");
        }
        fOut.close();

        BufferedWriter iOut = new BufferedWriter(new FileWriter(invertedPath));
        for (Map.Entry<Integer, Map<Integer, Integer>> entry : invertedIndex.entrySet()) {
            StringBuilder sb = new StringBuilder();
            sb.append(entry.getKey()).append(":");
            for (Map.Entry<Integer, Integer> docFreq : entry.getValue().entrySet()) {
                sb.append(" ").append(docFreq.getKey()).append(": ").append(docFreq.getValue()).append(";");
            }
            iOut.write(sb.toString() + "\n");
        }
        iOut.close();
    }
}