=========================================================
Search Engine Index Construction - Phase 2
=========================================================

1. Project Overview
-------------------
This project is an extension of the Phase 1 Text Parser. It processes a TREC-formatted document collection to construct two core components of an Information Retrieval engine:
A) Forward Index: Maps each document to its constituent words and their frequencies.
B) Inverted Index: Maps each word to the documents it appears in and its frequency in those documents.

The application outputs these indices into respective text files and provides an interactive command-line interface to search for specific terms, retrieve their stemmed forms, and view their inverted index posting lists.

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
  |-- report.pdf

3. Build and Execution Guide
----------------------------
Step A: Compiling the Code
Open your terminal and navigate into the source code folder:
> cd text-parser-assignment/src
> javac *.java

Step B: Running the Application
Execute the Main class by passing the relative paths to the corpus folder and the stopword list:
> java Main ../input/ft911/ ../input/stopwordlist.txt

Step C: Using the Interactive Interface
Once the files are parsed and "forward_index.txt" and "inverted_index.txt" are generated, an interactive console will appear. 
- Enter a standard English word (e.g., "work", "computer").
- The system will check if it is a stopword.
- If valid, the system will stem the word and search the inverted index.
- The output will display in the format: term (ID): docID: freq ; docID: freq
- Type 'EXIT' to terminate the program.