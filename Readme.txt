=========================================================
Text Parser Assignment - Information Retrieval
=========================================================

1. Project Overview
-------------------
This project is a modular Java application built to parse TREC-formatted document collections. It extracts text, tokenizes it by removing non-alphanumeric characters and numbers, removes standard stopwords, and reduces words to their root form using the Porter Stemmer. Finally, it generates a sorted mapping of unique terms and document IDs.

2. Directory Layout
-------------------
text-parser-assignment/
  |-- input/
  |    |-- ft911/               (Folder containing the TREC documents)
  |    |-- stopwordlist.txt     (Text file containing stopwords)
  |
  |-- src/
  |    |-- FileScanner.java
  |    |-- Main.java
  |    |-- Porter.java
  |    |-- StorageManager.java
  |    |-- WordProcessor.java
  |
  |-- Readme.txt

3. Component Explanations
-------------------------
* Main.java
  The entry point of the program. It validates the command-line arguments, initializes the storage and processing instances, and triggers the file scanning workflow.

* StorageManager.java
  Acts as the memory database for the application. It utilizes a TreeSet to automatically sort unique words alphabetically and a TreeMap to store document IDs. It also handles the final I/O operations to write the results to "parser_output.txt".

* FileScanner.java
  Responsible for safely traversing the input directory, opening each file, and isolating the specific strings located between the <DOCNO> and <TEXT> tags. 

* WordProcessor.java
  Contains the core text-cleaning logic. It splits raw sentences into individual tokens, filters out strings containing digits or matching the stopword list, and feeds the surviving tokens into the stemmer.

* Porter.java
  The provided class used to apply the Porter Stemming Algorithm to the cleaned tokens.

4. Build and Execution Guide
----------------------------
Step A: Compiling the Code
Open your terminal and navigate into the source code folder:
> cd text-parser-assignment/src
> javac *.java

(Note: You may see a standard warning stating "Porter.java uses or overrides a deprecated API." This is normal and expected behavior for the provided stemmer file. It will compile successfully.)

Step B: Running the Application
While still inside the "src" directory, execute the Main class by passing the relative paths to the ft911 folder and the stopword list:
> java Main ../input/ft911/ ../input/stopwordlist.txt

Step C: Viewing the Output
Once the terminal displays "Processing finished. Data exported to parser_output.txt", you will find the newly generated "parser_output.txt" file directly inside the "src" folder.