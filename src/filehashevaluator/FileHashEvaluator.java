/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package filehashevaluator;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;
import javax.swing.JFileChooser;
import javax.swing.UIManager;

public class FileHashEvaluator {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // 1. Trigger the Graphical File Chooser
        String filePath = selectFileWithPopup();
        
        // If the user cancelled or closed the file chooser, exit gracefully
        if (filePath == null) {
            System.out.println("No file was selected. Exiting program.");
            scanner.close();
            return;
        }
        
        System.out.println("Selected file: " + filePath);
        
        // 2. Get the desired hash algorithm from the console
        System.out.print("Enter the algorithm (e.g., SHA-256, MD5, SHA-1):");
        String algorithm = scanner.nextLine().trim();
        
        try {
            System.out.println("\nCalculating hash... Please wait.");
            String hashResult = calculateFileHash(filePath, algorithm);
            System.out.println("\n--- Results ---");
            System.out.println("File: " + filePath);
            System.out.println(algorithm.toUpperCase() + " Hash: " +
            hashResult);
            
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error: The algorithm '" + algorithm + "' is not supported.");
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
    * Opens a graphical file chooser dialog and returns the absolute path
    of the selected file.
    * Returns null if the user cancels.
    */
    public static String selectFileWithPopup() {
        try {
            // Set native system look and feel (makes it look like Windows/Mac/Linux native window)

UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default Java look if system look fails
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a file to hash");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        System.out.println("Opening file chooser window... Check your taskbar if it doesn't pop up immediately.");

        // Show the Open Dialog. Passing 'null' creates a detached dialog window.
        int response = fileChooser.showOpenDialog(null);

        if (response == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            return selectedFile.getAbsolutePath();
        }
        return null; // User cancelled
    }
        
    public static String calculateFileHash(String filePath, String algorithm)
        throws NoSuchAlgorithmException, IOException {
        MessageDigest digest = MessageDigest.getInstance(algorithm); //[1]
        
        // Use a buffer so we don`t load the entire file into memory at once
        
        byte[] buffer = new byte[8192];
        int bytesRead;
        
        try (InputStream fis = new FileInputStream(filePath)) {
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead); //[1]
            }
        }
        
        byte[] hashBytes = digest.digest(); //[1]
        
        // Convert the byte array into a readable Hexademical string
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
