package obliquetrianglesolver;

import java.util.List;
import java.util.Scanner;

/**
 *
 * @author user
 */
public class Main {

    private static final Scanner input
            = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("OBLIQUE TRIANGLE SURVEYING SOLVER");

        System.out.println("Enter side lengths using one consistent unit " + "(for example, meters).");

        System.out.println("All angles must be entered in degrees.\n");

        boolean running = true;

        while (running) {

            displayMenu();

             // Get the user's selected menu option.
            int choice = readMenuChoice();

            switch (choice) {

                case 1:
                    runSSS();
                    break;

                case 2:
                    runSAS();
                    break;

                case 3:
                    runASA();
                    break;

                case 4:
                    runSSA();
                    break;

                case 5:
                    runParameterSweep();
                    break;

                case 0:
                    running = false;
                    System.out.println("Program ended.");
                    break;

                default:
                    System.out.println(
                            "Invalid menu choice. "
                            + "Select a number from 0 to 5.");
            }

            System.out.println();
        }

        input.close();
    }

    // 1. DISPLAY MAIN MENU
    private static void displayMenu() {

        System.out.println("---- MAIN MENU ----");
        System.out.println("1. Solve SSS (three sides known)");
        System.out.println("2. Solve SAS (two sides and included angle known)");
        System.out.println("3. Solve ASA (two angles and included side known)");
        System.out.println("4. Solve SSA (ambiguous-case check)");
        System.out.println("5. Parameter sweep (fixed sides A and B; vary angle C)");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    // 2. SSS METHOD
    private static void runSSS() {

        System.out.println("\n--- SSS: THREE SIDES ARE KNOWN ---");

        double a = readPositiveValue("Enter side A: ");

        double b = readPositiveValue("Enter side B: ");

        double c = readPositiveValue("Enter side C: ");

         // Create a solver object using the parameterized constructor.
        // NaN is used for angles because they are not yet known.
        ObliqueTriangleSolver solver = new ObliqueTriangleSolver(a, b, c, Double.NaN, Double.NaN, Double.NaN);

        // Solve the triangle and display the result.
        ObliqueTriangleSolver.TriangleSolution result = solver.solveSSS();

        printSingleResult(result);
    }

    // 3. SAS METHOD
    private static void runSAS() {

        System.out.println("\n--- SAS: TWO SIDES AND THEIR INCLUDED ANGLE ---");

        System.out.println("This program uses sides A and B " + "with included angle C.");

        double a = readPositiveValue("Enter side A: ");

        double b = readPositiveValue("Enter side B: ");

        double angleC = readAngle("Enter included angle C (degrees): ");

        ObliqueTriangleSolver solver = new ObliqueTriangleSolver(a, b, Double.NaN, Double.NaN, Double.NaN, angleC);

        ObliqueTriangleSolver.TriangleSolution result = solver.solveSAS();

        printSingleResult(result);
    }

    // 4. ASA METHOD
    private static void runASA() {

        System.out.println("\n--- ASA: TWO ANGLES AND THEIR INCLUDED SIDE ---");

        System.out.println("This program uses angles A and B " + "with included side C.");

        double angleA = readAngle("Enter angle A (degrees): ");

        double angleB = readAngle("Enter angle B (degrees): ");

        double c = readPositiveValue("Enter included side C: ");

        ObliqueTriangleSolver solver = new ObliqueTriangleSolver(Double.NaN, Double.NaN, c, angleA, angleB, Double.NaN);

        ObliqueTriangleSolver.TriangleSolution result = solver.solveASA();

        printSingleResult(result);
    }

    // 5. SSA METHOD
    // Displays zero, one, or two possible triangles.
    private static void runSSA() {

        System.out.println("\n--- SSA: AMBIGUOUS-CASE CHECK ---");

        System.out.println("Enter angle A and its opposite side A, " + "plus side B.");

        double angleA = readAngle("Enter angle A (degrees): ");

        double a = readPositiveValue("Enter side A (opposite angle A): ");

        double b = readPositiveValue("Enter side B: ");

        ObliqueTriangleSolver solver = new ObliqueTriangleSolver(a, b, Double.NaN, angleA, Double.NaN, Double.NaN);

        List<ObliqueTriangleSolver.TriangleSolution> results = solver.solveSSA();

        if (results.isEmpty()) {

            System.out.println("No triangle is possible with " + "the given SSA measurements.");

        } else if (results.size() == 1) {

            System.out.println("Exactly one triangle is possible.");

            printSingleResult(results.get(0));

        } else {

            System.out.println("Two different triangles are possible " + "(ambiguous SSA case).");

            for (int i = 0; i < results.size(); i++) {

                System.out.println("\nPOSSIBLE TRIANGLE " + (i + 1));

                printSingleResult(results.get(i));
            }
        }
    }

    // 6. PARAMETRIC SWEEP METHOD
    // Receives two fixed sides, a starting angle,
    // an ending angle, and the step size.
    // Calls the parameter sweep method in the solver class.

    private static void runParameterSweep() {

        System.out.println("\n--- PARAMETRIC SWEEP ---");

        System.out.println("Side A and side B stay fixed " + "while included angle C changes.");

        double a = readPositiveValue("Enter fixed side A: ");

        double b = readPositiveValue("Enter fixed side B: ");

        double start = readAngle("Enter starting angle C (degrees): ");

        double end = readAngle("Enter ending angle C (degrees): ");

        double step = readPositiveValue("Enter angle step (degrees): ");

        ObliqueTriangleSolver solver = new ObliqueTriangleSolver(a, b, Double.NaN, Double.NaN, Double.NaN, Double.NaN);

        solver.printIncludedAngleSweep(start, end, step);
    }

    // 7. DISPLAY THE FINAL TRIANGLE RESULTS
    // Receives the calculated TriangleSolution object.
    // Displays side lengths, angles, area, and perimeter.
    private static void printSingleResult(ObliqueTriangleSolver.TriangleSolution result) {

        if (result == null) {

            System.out.println("No result was produced. " + "Check the measurements and try again.");

            return;
        }

        System.out.println("\n ==TRIANGLE SOLUTION== ");

        System.out.printf("%-12s %14s %14s%n", "Measurement", "Side length", "Angle (deg)");

        System.out.println("----------------------------------------------------");

        System.out.printf("%-12s %14.4f %14.4f%n", "A", result.getSideA(), result.getAngleA());

        System.out.printf("%-12s %14.4f %14.4f%n", "B", result.getSideB(), result.getAngleB());

        System.out.printf("%-12s %14.4f %14.4f%n", "C", result.getSideC(), result.getAngleC());

        System.out.println("----------------------------------------------------");

        System.out.printf("Angle sum:  %.4f degrees%n", result.getAngleA() + result.getAngleB() + result.getAngleC());

        System.out.printf("Perimeter:  %.4f units%n", result.getPerimeter());

        System.out.printf("Area:       %.4f square units (Heron's formula)%n", result.getArea());

    }

    // 8. READ MENU CHOICE WITH VALIDATION
    private static int readMenuChoice() {

        while (true) {
            if (!input.hasNext()) {
                return 0;
            }

            if (input.hasNextInt()) {
                return input.nextInt();
            }

            System.out.println("Invalid input. " + "Enter a whole-number menu choice.");

            input.next();

            System.out.print("Choose an option: ");
        }
    }

    // 9. READ POSITIVE VALUES
    // Used for side lengths and step size.
    // A physical side length must be greater than zero.
    private static double readPositiveValue(String prompt) {

        while (true) {
            double value = readFiniteDouble(prompt);

            if (Double.isNaN(value)) {
                return Double.NaN;
            }

            if (value > 0.0) {
                return value;
            }

            System.out.println("Invalid value. " + "Enter a number greater than zero.");
        }
    }

    // 10. READ ANGLES BETWEEN 0 AND 180 DEGREES
    // Ensures the angle is between 0 and 180 degrees.
    // These are the valid boundaries for an interior triangle angle.
    private static double readAngle(
            String prompt) {

        while (true) {
            double value = readFiniteDouble(prompt);

            if (Double.isNaN(value)) {
                return Double.NaN;
            }

            if (value > 0.0 && value < 180.0) {
                return value;
            }

            System.out.println("Invalid angle. Enter a value " + "greater than 0 and less than 180 degrees.");
        }
    }

    // 11. READ NUMERIC INPUT AND HANDLE INVALID VALUES
    // Checks whether the user enters a valid finite number.
    // Prevents text, Infinity, and other invalid numeric inputs.
    private static double readFiniteDouble(String prompt) {

        while (true) {
            System.out.print(prompt);

            if (!input.hasNext()) {
                return Double.NaN;
            }

            if (input.hasNextDouble()) {
                double value = input.nextDouble();

                if (Double.isFinite(value)) {
                    return value;
                }

                System.out.println("Invalid input. " + "Enter a finite numeric value.");

            } else {

                System.out.println("Invalid input. Enter a numeric value.");

                input.next();
            }
        }
    }
}
