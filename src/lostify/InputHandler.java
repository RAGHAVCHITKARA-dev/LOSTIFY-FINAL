package lostify;

import java.util.Scanner;

public class InputHandler {
    private final Scanner scanner = new Scanner(System.in);

    private String readLine() {
        if (System.console() == null) return scanner.nextLine();
        String line = System.console().readLine();
        if (line == null) throw new java.util.NoSuchElementException();
        return line;
    }
    public String readText(String prompt) {
        System.out.print(prompt);
        String value = readLine().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("This field cannot be empty.");
        return value;
    }

    public String readPassword() {
        // VS Code may not provide a console; use scanner in that case.
        if (System.console() != null) {
            char[] value = System.console().readPassword("Password: ");
            if (value == null) throw new java.util.NoSuchElementException();
            String password = new String(value);
            java.util.Arrays.fill(value, '\0');
            return password;
        }
        return readText("Password (visible in this terminal): ");
    }

    public int readInt(String prompt, int min, int max) {
        System.out.print(prompt);
        String value = readLine().trim();
        try {
            int number = Integer.parseInt(value);
            if (number < min || number > max) throw new IllegalArgumentException("Choose a number from " + min + " to " + max + ".");
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid whole number.");
        }
    }
}
