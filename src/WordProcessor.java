public class WordProcessor {
    private StorageManager db;
    private Porter stemmerTool;

    public WordProcessor(StorageManager db) {
        this.db = db;
        this.stemmerTool = new Porter();
    }

    public void processStringBlock(String rawContent, int docId) {
        String[] extractedTokens = rawContent.toLowerCase().split("[^a-z0-9]+");
        
        for (String singleToken : extractedTokens) {
            if (singleToken.isEmpty() || singleToken.matches(".*\\d.*") || db.checkStopWord(singleToken)) {
                continue;
            }
            
            String finalizedWord = stemmerTool.stripAffixes(singleToken);
            
            if (finalizedWord.length() > 0) {
                db.addTermOccurrence(finalizedWord, docId);
            }
        }
    }
}