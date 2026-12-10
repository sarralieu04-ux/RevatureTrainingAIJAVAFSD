
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Q9 {
    public static void findFirstNonRepeated(String str) {
        if (str == null || str.isEmpty()) {
            System.out.println("No non-repeated character");
            return;
        }

        // LinkedHashMap maintains insertion order
        Map<Character, Integer> charCounts = new LinkedHashMap<>();

        // Pass 1: Count frequency of each character
        for (int i = 0; i < str.length(); i++) {
            char current = str.charAt(i);
            charCounts.put(current, charCounts.getOrDefault(current, 0) + 1);
        }

        // Pass 2: Find the first entry with a count of 1
        for (Map.Entry<Character, Integer> entry : charCounts.entrySet()) {
            if (entry.getValue() == 1) {
                System.out.println(entry.getKey());
                return;
            }
        }

        System.out.println("No non-repeated character");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a string: ");
        String input = scanner.nextLine();

        findFirstNonRepeated(input);
        scanner.close();
    }
}

public static void scan(String[] args) {
        Scanner sc = new Scanner(System.in);

        // 1. Integer types
        byte byteVal = sc.nextByte();
        short shortVal = sc.nextShort();
        int intVal = sc.nextInt();
        long longVal = sc.nextLong();

        // 2. Floating-point types
        float floatVal = sc.nextFloat();
        double doubleVal = sc.nextDouble();

        // 3. Boolean type
        boolean boolVal = sc.nextBoolean();

        // 4. Character type (Scanner lacks a direct nextChar() method)
        char charVal = sc.next().charAt(0);

        // 5. String types
        String singleWord = sc.next();      // Reads up to the next whitespace
        sc.nextLine();                      // Clears the leftover newline character
        String fullLine = sc.nextLine();    // Reads the entire remaining line

        System.out.println("The temperature in " + city + " is " + temperature + " degrees.");

        // Print values to verify
        System.out.println("byte: " + byteVal);
        System.out.println("short: " + shortVal);
        System.out.println("int: " + intVal);
        System.out.println("long: " + longVal);
        System.out.println("float: " + floatVal);
        System.out.println("double: " + doubleVal);
        System.out.println("boolean: " + boolVal);
        System.out.println("char: " + charVal);
        System.out.println("Word: " + singleWord);
        System.out.println("Line: " + fullLine);

        sc.close();
    }


/*
Q10 predicted output:
True, false, true, java programming, java.




*/