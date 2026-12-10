
import java.util.Scanner;

public class ConsoleCalculator {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            // Display calculator operations
            System.out.println("===== SIMPLE CALCULATOR =====");
            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");

            // Get user's choice
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            // Get two numbers
            System.out.print("Enter first number: ");
            double num1 = sc.nextDouble();

            System.out.print("Enter second number: ");
            double num2 = sc.nextDouble();

            double result = 0;

            // Perform calculation
            switch (choice) {

                case 1:
                    result = num1 + num2;
                    break;

                case 2:
                    result = num1 - num2;
                    break;

                case 3:
                    result = num1 * num2;
                    break;

                case 4:
                    if (num2 == 0) {
                        throw new ArithmeticException(
                            "Cannot divide by zero!");
                    }
                    result = num1 / num2;
                    break;

                default:
                    System.out.println("Invalid choice!");
                    sc.close();
                    return;
            }

            System.out.println("Result: " + result);

        } catch (ArithmeticException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Invalid input! Please enter numbers.");

        } finally {
            sc.close();
            System.out.println("Calculator closed.");
        }
    }
}
