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
            
            // Call the newly updated export method
            storage.buildDictionariesAndExport();
            
            long endTime = System.currentTimeMillis();
            System.out.println("Processing finished in " + (endTime - startTime) + " ms.");
            System.out.println("Data exported: forward_index.txt, inverted_index.txt, word_dict.txt, doc_dict.txt");

            // --- Phase 2 Interactive Testing Interface ---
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
                    System.out.println("The term '" + query + "' does not exist in the dictionary.");
                } else {
                    // Look up using the string since tempInverted uses strings
                    Map<Integer, Integer> postingList = storage.getInvertedIndexForTerm(stemmedQuery);
                    
                    StringBuilder sb = new StringBuilder();
                    sb.append(query).append(": ");
                    
                    boolean first = true;
                    for (Map.Entry<Integer, Integer> entry : postingList.entrySet()) {
                        if (!first) {
                            sb.append("; ");
                        }
                        sb.append(entry.getKey()).append(":").append(entry.getValue());
                        first = false;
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