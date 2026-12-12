package wild_life_rescue.ui;

import java.util.Scanner;
import wild_life_rescue.exception.RescueSystemException;
import wild_life_rescue.model.AnimalCondition;
import wild_life_rescue.model.AnimalType;
import wild_life_rescue.service.Validator;

public class InputReader {
    private static Scanner scanner = new Scanner(System.in);

    private InputReader(){}

    public static String readLine(String prompt) {
        System.out.print("  " + prompt);
        String line = scanner.nextLine();
        return line;
    }


    //loops until the user enter a valid input between min and max
    public static int askChoice(int min, int max) {
        int choice = -1;
        boolean valid = false;
        while (!valid) {
            System.out.println();
            String text = readLine("Enter your choice: ");
            try {
                choice = Integer.parseInt(text.trim());
                if (choice >= min && choice <= max) {
                    valid = true;
                } else {
                    ConsolePrinter.printMessage("Choose a number from " + min + " to " + max);
                }
            } catch (NumberFormatException e) {
                ConsolePrinter.printMessage("Please enter a number.");
            }
        }
        return choice;
    }




    //passes the user input into the text validator and return the validated string
    public static String askText(String prompt, String fieldName) {
        String result = "";
        boolean valid = false;
        while (!valid) {
            String text = readLine(prompt);
            try {
                result = Validator.textValidator(text, fieldName);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }



    //asks the user for input and validate the input by passing it into location validator
    public static String askLocation() {
        String result = "";
        boolean valid = false;
        while (!valid) {
            String text = readLine("Location: ");
            try {
                result = Validator.locationValidator(text);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }


    //passes the user input numbers to intvalidator method
    public static int askNumber(String prompt, String fieldName) {
        int result = 0;
        boolean valid = false;
        while (!valid) {
            String text = readLine(prompt);
            try {
                result = Validator.intvalidator(text, fieldName);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }

    //validates yes or no question inputs
    public static boolean askYesNo(String prompt) {
        boolean result = false;
        boolean valid = false;
        while (!valid) {
            String text = readLine(prompt + " (yes/no): ");
            try {
                result = Validator.polarValidator(text);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }



    //validates the user input for animal type
    public static AnimalType askAnimalType() {
        AnimalType result = null;
        boolean valid = false;
        while (!valid) {
            String text = readLine("Animal type (Bird, Reptile, Mammal): ");
            try {
                result = Validator.animalTypeValidator(text);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }



    //validates the user input for animal condition
    public static AnimalCondition askCondition() {
        AnimalCondition result = null;
        boolean valid = false;
        while (!valid) {
            String text = readLine("Condition (Trapped, Abandoned, Injured): ");
            try {
                result = Validator.animalConditionValidator(text);
                valid = true;
            } catch (RescueSystemException e) {
                ConsolePrinter.printMessage(e.getMessage());
            }
        }
        return result;
    }
}
