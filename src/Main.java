import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Error: Missing arguments.");
            System.err.println("Usage: java Main <path_to_corpus> <path_to_stopwords>");
            System.exit(1);
        }

        String corpusDir = args[0];
        String stoplistDir = args[1];

        try {
            StorageManager storage = new StorageManager();
            storage.initStopWords(stoplistDir);

            WordProcessor wordProc = new WordProcessor(storage);
            FileScanner scanner = new FileScanner(storage, wordProc);

            System.out.println("Starting indexing process...");
            long startTime = System.currentTimeMillis();
            
            scanner.readDirectory(corpusDir);
            storage.exportIndices("forward_index.txt", "inverted_index.txt");
            
            long endTime = System.currentTimeMillis();
            System.out.println("Processing finished in " + (endTime - startTime) + " ms.");
            System.out.println("Data exported to forward_index.txt and inverted_index.txt");

            Scanner console = new Scanner(System.in);
            Porter stemmer = new Porter();

            System.out.println("\n--- Search Engine Index Tester ---");
            while (true) {
                System.out.print("\nEnter a term to search (or type 'EXIT' to quit): ");
                String query = console.nextLine().trim();
                
                if (query.equalsIgnoreCase("EXIT")) {
                    break;
                }

                if (query.isEmpty()) {
                    continue;
                }

                if (storage.checkStopWord(query.toLowerCase())) {
                    System.out.println("The term '" + query + "' is a stopword and is not indexed.");
                    continue;
                }

                String stemmedQuery = stemmer.stripAffixes(query);

                Integer wordId = storage.getTermId(stemmedQuery);
                if (wordId == null) {
                    System.out.println("The term '" + query + "' (stemmed as '" + stemmedQuery + "') does not exist in the dictionary.");
                } else {
                    Map<Integer, Integer> postingList = storage.getInvertedIndexForTerm(wordId);
                    
                    StringBuilder sb = new StringBuilder();
                    sb.append(query).append(" (ID: ").append(wordId).append("):");
                    
                    for (Map.Entry<Integer, Integer> entry : postingList.entrySet()) {
                        sb.append(" ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" ;");
                    }
                    
                    System.out.println(sb.toString());
                }
            }
            console.close();

        } catch (IOException ex) {
            System.err.println("System encountered an IO Error: " + ex.getMessage());
        }
    }
}