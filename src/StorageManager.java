import java.io.*;
import java.util.*;

public class StorageManager {
    private Set<String> dictionaryTerms = new TreeSet<>();
    private Map<String, Integer> fileRegistry = new TreeMap<>();
    private Set<String> ignoredWords = new HashSet<>();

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

    public void insertTerm(String term) {
        dictionaryTerms.add(term);
    }

    public void insertDocument(String docName, int generatedId) {
        fileRegistry.put(docName, generatedId);
    }

    public void exportData(String outputPath) throws IOException {
        BufferedWriter out = new BufferedWriter(new FileWriter(outputPath));
        
        int termIndex = 1;
        for (String t : dictionaryTerms) {
            out.write(t + "\t" + termIndex + "\n");
            termIndex++;
        }
        
        for (Map.Entry<String, Integer> mapItem : fileRegistry.entrySet()) {
            out.write(mapItem.getKey() + "\t" + mapItem.getValue() + "\n");
        }
        
        out.close();
    }
}