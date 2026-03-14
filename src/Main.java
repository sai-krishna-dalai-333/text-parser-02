import java.io.IOException;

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

            scanner.readDirectory(corpusDir);
            
            storage.exportData("parser_output.txt");
            System.out.println("Processing finished. Data exported to parser_output.txt");

        } catch (IOException ex) {
            System.err.println("System encountered an IO Error: " + ex.getMessage());
        }
    }
}