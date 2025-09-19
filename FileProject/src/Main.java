import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import static java.lang.System.exit;

public class Main {

    protected static Map<String, Integer> numberOfLines = new HashMap<>();
    protected static Map<String, Integer> numberOfWords = new HashMap<>();
    protected static Logger logger = Logger.getLogger(Main.class.getName());
    protected static FileHandler fileHandler;

    public static void main(String[] args) {
        //Set up the logging function using built-in logger
        try{
            fileHandler = new FileHandler("logger.txt", true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            logger.severe("Failed to set up file handler: " + e.getMessage());
        }
        logger.info("Main application started.");

        //Takes input from cli
        Scanner scanner = new Scanner(System.in);
        while (true){
            System.out.println("Enter file path or type \"Exit\" to end application");
            String fileLocation = scanner.nextLine();
            if (fileLocation.equalsIgnoreCase("exit")){
                logger.info("Main application Stopped.");
                scanner.close();
                exit(0);
            }
            if (isAllowedFile(fileLocation)){
                logger.info("Now processing file =<" + fileLocation + ">");
                processFile(fileLocation);
                logger.info("Finished processing file.");
            } else {
                logger.severe("Error with file as it is not a txt or csv file. File path = <" + fileLocation + ">");
            }

        }
    }

    /**
     * Process the inputted file path and extract data
     * @param fileName filepath
     */
    private static void processFile(String fileName){
        try {
            File newFile = new File(fileName);
            BufferedReader br = new BufferedReader(new FileReader(newFile.getName()));

            String line;
            int linesCount = 0;
            int wordsCount = 0;

            // Read the file line by line
            while ((line = br.readLine()) != null) {
                if(!line.replaceAll("\\s+","").isEmpty()){
                    String[] tempArray = line.split("\\s");
                    wordsCount += tempArray.length;
                }
                linesCount++;
            }

            saveToDatabase(newFile.getName(),wordsCount, linesCount);
        } catch (Exception e){
            logger.severe("Error reading the file: " + e.getMessage());
        }
    }

    /**
     * Checks whether the file extension ends with .txt or .csv
     * @param filePath filePath
     * @return true if it is .txt or .csv, false if otherwise
     */
    private static boolean isAllowedFile(String filePath){
        String extName = filePath.lastIndexOf(".") > 0 ? filePath.substring(filePath.lastIndexOf(".") + 1) : "";
        return (extName.equalsIgnoreCase("txt") || extName.equalsIgnoreCase("csv"));
    }

    /**
     * Saves data to an in-memory map with filename as key and count as value. if filename already exists, overwrite existing data
     * @param fileName name of file
     * @param wordsCount number of words in file
     * @param linesCount number of lines in file
     */
    private static void saveToDatabase(String fileName, int wordsCount, int linesCount){
        numberOfWords.put(fileName, wordsCount);
        numberOfLines.put(fileName, linesCount);
        logger.info("Current words storage =<" + numberOfWords + ">");
        logger.info("Current lines storage =<" + numberOfLines + ">");
    }
}