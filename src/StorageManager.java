import java.io.*;
import java.util.*;

public class StorageManager {
    // Dictionaries
    private Map<String, Integer> termToId = new TreeMap<>();
    private Map<Integer, String> idToTerm = new TreeMap<>();
    private Map<String, Integer> fileRegistry = new TreeMap<>();
    private Set<String> ignoredWords = new HashSet<>();

    // Temporary Indices (Using Strings to maintain alphabetical order)
    private Map<Integer, Map<String, Integer>> tempForward = new TreeMap<>();
    private Map<String, Map<Integer, Integer>> tempInverted = new TreeMap<>();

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

    // Accumulate occurrences using strings first
    public void addTermOccurrence(String word, int docId) {
        // Update Forward Index
        tempForward.putIfAbsent(docId, new TreeMap<>());
        Map<String, Integer> docWordCounts = tempForward.get(docId);
        docWordCounts.put(word, docWordCounts.getOrDefault(word, 0) + 1);

        // Update Inverted Index
        tempInverted.putIfAbsent(word, new TreeMap<>());
        Map<Integer, Integer> wordDocCounts = tempInverted.get(word);
        wordDocCounts.put(docId, wordDocCounts.getOrDefault(docId, 0) + 1);
    }

    public void buildDictionariesAndExport() throws IOException {
        // 1. Assign IDs Alphabetically 
        // tempInverted is a TreeMap, so its keys are automatically alphabetical
        int wordIdCounter = 1;
        for (String word : tempInverted.keySet()) {
            termToId.put(word, wordIdCounter);
            idToTerm.put(wordIdCounter, word);
            wordIdCounter++;
        }

        // 2. Export Word Dictionary
        BufferedWriter wOut = new BufferedWriter(new FileWriter("word_dict.txt"));
        for (Map.Entry<String, Integer> entry : termToId.entrySet()) {
            wOut.write(entry.getKey() + "\t" + entry.getValue() + "\n");
        }
        wOut.close();

        // 3. Export Document Dictionary
        BufferedWriter dOut = new BufferedWriter(new FileWriter("doc_dict.txt"));
        for (Map.Entry<String, Integer> entry : fileRegistry.entrySet()) {
            dOut.write(entry.getKey() + "\t" + entry.getValue() + "\n");
        }
        dOut.close();

        // 4. Export Forward Index (Translating strings to IDs)
        BufferedWriter fOut = new BufferedWriter(new FileWriter("forward_index.txt"));
        for (Map.Entry<Integer, Map<String, Integer>> entry : tempForward.entrySet()) {
            StringBuilder sb = new StringBuilder();
            sb.append(entry.getKey()).append(":");
            for (Map.Entry<String, Integer> termFreq : entry.getValue().entrySet()) {
                sb.append(" ").append(termToId.get(termFreq.getKey())).append(": ").append(termFreq.getValue()).append(";");
            }
            fOut.write(sb.toString() + "\n");
        }
        fOut.close();

        // 5. Export Inverted Index (Translating strings to IDs)
        BufferedWriter iOut = new BufferedWriter(new FileWriter("inverted_index.txt"));
        for (Map.Entry<String, Map<Integer, Integer>> entry : tempInverted.entrySet()) {
            StringBuilder sb = new StringBuilder();
            sb.append(termToId.get(entry.getKey())).append(":");
            for (Map.Entry<Integer, Integer> docFreq : entry.getValue().entrySet()) {
                sb.append(" ").append(docFreq.getKey()).append(": ").append(docFreq.getValue()).append(";");
            }
            iOut.write(sb.toString() + "\n");
        }
        iOut.close();
    }

    // Helper for testing
    public Integer getTermId(String term) {
        return termToId.get(term);
    }

    // Helper for testing
    public Map<Integer, Integer> getInvertedIndexForTerm(String term) {
        return tempInverted.getOrDefault(term, new TreeMap<>());
    }
}