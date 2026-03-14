import java.io.*;
import java.util.Arrays;

public class FileScanner {
    private StorageManager db;
    private WordProcessor processor;

    public FileScanner(StorageManager db, WordProcessor processor) {
        this.db = db;
        this.processor = processor;
    }

    public void readDirectory(String targetDirectory) throws IOException {
        File folder = new File(targetDirectory);
        
        if (folder.isDirectory()) {
            File[] allDocs = folder.listFiles();
            if (allDocs != null) {
                Arrays.sort(allDocs); 
                for (File currentFile : allDocs) {
                    if (currentFile.isFile()) {
                        parseContent(currentFile);
                    }
                }
            }
        } else if (folder.isFile()) {
            parseContent(folder);
        }
    }

    private void parseContent(File document) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(document));
        String textLine;
        boolean captureMode = false;
        StringBuilder accumulatedText = new StringBuilder();

        while ((textLine = reader.readLine()) != null) {
            if (textLine.contains("<DOCNO>")) {
                String fetchedId = textLine.replace("<DOCNO>", "").replace("</DOCNO>", "").trim();
                try {
                    String[] hyphenSplit = fetchedId.split("-");
                    if (hyphenSplit.length > 1) {
                        int numericValue = Integer.parseInt(hyphenSplit[1].trim());
                        db.insertDocument(fetchedId, numericValue);
                    }
                } catch (NumberFormatException e) {
                    // Ignore malformed IDs
                }
            } else if (textLine.contains("<TEXT>")) {
                captureMode = true;
            } else if (textLine.contains("</TEXT>")) {
                captureMode = false;
                processor.processStringBlock(accumulatedText.toString());
                accumulatedText.setLength(0); // clear for next document
            } else if (captureMode) {
                accumulatedText.append(textLine).append(" ");
            }
        }
        reader.close();
    }
}