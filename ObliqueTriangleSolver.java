package obliquetrianglesolver;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Domain/model class for solving oblique surveying triangles.
 *
 * Side A is opposite Angle A. Side B is opposite Angle B. Side C is opposite
 * Angle C.
 *
 * All angles are measured in degrees. Double.NaN means that a measurement has
 * not been supplied.
 */
public class ObliqueTriangleSolver {

      // Small tolerance used to handle minor decimal rounding errors.
    private static final double EPSILON = 1.0e-10;
    
     // Maximum number of rows allowed in the parameter sweep.
    private static final int MAX_SWEEP_ROWS = 1000;

    // 1. PRIVATE ENCAPSULATED ATTRIBUTES
    private double sideA;
    private double sideB;
    private double sideC;

    private double angleA;
    private double angleB;
    private double angleC;

    // 2. DEFAULT CONSTRUCTOR: Initializes all measurements as NaN.
    // NaN means that no value has been entered yet.
    public ObliqueTriangleSolver() {
        sideA = Double.NaN;
        sideB = Double.NaN;
        sideC = Double.NaN;

        angleA = Double.NaN;
        angleB = Double.NaN;
        angleC = Double.NaN;
    }

    // 3. PARAMETERIZED CONSTRUCTOR: Receives the three sides and three angles.
    // It uses setters so that all values pass through validation.
    public ObliqueTriangleSolver(
            double sideA, double sideB, double sideC,
            double angleA, double angleB, double angleC) {

        this();

        setSideA(sideA);
        setSideB(sideB);
        setSideC(sideC);

        setAngleA(angleA);
        setAngleB(angleB);
        setAngleC(angleC);
    }

    // 4. VALIDATED SETTERS: prevents invalid measurements from being stored.
    public void setSideA(double sideA) {
        this.sideA = validateSide("Side A", sideA, this.sideA);
    }

    public void setSideB(double sideB) {
        this.sideB = validateSide("Side B", sideB, this.sideB);
    }

    public void setSideC(double sideC) {
        this.sideC = validateSide("Side C", sideC, this.sideC);
    }

    public void setAngleA(double angleA) {
        this.angleA = validateAngle("Angle A", angleA, this.angleA);
    }

    public void setAngleB(double angleB) {
        this.angleB = validateAngle("Angle B", angleB, this.angleB);
    }

    public void setAngleC(double angleC) {
        this.angleC = validateAngle("Angle C", angleC, this.angleC);
    }

   // Checks if a side length is positive and finite.
   // Invalid values are rejected and the previous value is kept.
    private double validateSide(String label, double value, double previousValue) {

        if (Double.isNaN(value)) {
            return Double.NaN;
        }
       // A side length must be greater than zero.
        if (!Double.isFinite(value) || value <= 0.0) {
            System.out.println("Validation error: " + label + " must be a positive finite number." + " Previous value was kept.");

            return previousValue;
        }

        return value;
    }

    // Checks if an angle is greater than 0 and less than 180 degrees.
    private double validateAngle(String label, double value, double previousValue) {

        if (Double.isNaN(value)) {
            return Double.NaN;
        }

        if (!Double.isFinite(value) || value <= 0.0 || value >= 180.0) {

            System.out.println("Validation error: " + label + " must be greater than 0" + " and less than 180 degrees." + " Previous value was kept.");

            return previousValue;
        }

        return value;
    }

    // 5. getters
    public double getSideA() {
        return sideA;
    }

    public double getSideB() {
        return sideB;
    }

    public double getSideC() {
        return sideC;
    }

    public double getAngleA() {
        return angleA;
    }

    public double getAngleB() {
        return angleB;
    }

    public double getAngleC() {
        return angleC;
    }

    // 6. SSS - THREE SIDES KNOWN
    // Uses the Law of Cosines to calculate all three angles.
    //
    // cos(A) = (b² + c² - a²) / 2bc
    // cos(B) = (a² + c² - b²) / 2ac
    //
    // Angle C is calculated by subtracting A and B from 180.

    public TriangleSolution solveSSS() {
        
        // Check if the three sides can form a valid triangle.
        if (!hasValidTriangleSides(sideA, sideB, sideC)) {

            System.out.println("Cannot solve SSS: Enter three positive sides " + "that satisfy the triangle inequality.");

            return null;
        }
        // Calculate angle A using the Law of Cosines.
        double computedA = degreesFromCosine((sideB * sideB + sideC * sideC - sideA * sideA) / (2.0 * sideB * sideC));

        // Calculate angle B using the Law of Cosines.
        double computedB = degreesFromCosine((sideA * sideA + sideC * sideC - sideB * sideB) / (2.0 * sideA * sideC));

        // ensures the sum of the three angles is 180 degrees.
        double computedC = 180.0 - computedA - computedB;

         // Create and return the completed triangle solution.
        return createSolution(
                sideA, sideB, sideC,
                computedA, computedB, computedC);
    }

    // 7. SAS - TWO SIDES AND INCLUDED ANGLE KNOWN
    // Uses the Law of Cosines to calculate the missing side.
    //
    // c² = a² + b² - 2ab cos(C)

    public TriangleSolution solveSAS() {
   
        // Side A, Side B, and Angle C are required.
        if (!isPositiveFinite(sideA) || !isPositiveFinite(sideB) || !isValidAngle(angleC)) {

            System.out.println("Cannot solve SAS: Side A, Side B, " + "and included Angle C are required.");

            return null;
        }

        // Calculate the square of the missing side C.
        double cSquared = sideA * sideA + sideB * sideB - 2.0 * sideA * sideB * Math.cos(Math.toRadians(angleC));

        // Correct a very small negative result caused by rounding.
        if (cSquared < 0.0 && cSquared > -EPSILON) {
            cSquared = 0.0;
        }

        // Reject invalid or impossible side calculations.
        if (cSquared <= 0.0 || !Double.isFinite(cSquared)) {

            System.out.println("Cannot solve SAS: The supplied values " + "do not produce a valid third side.");

            return null;
        }

        // Get the actual side length by taking the square root.
        double computedC = Math.sqrt(cSquared);

        // Calculate angle A using the Law of Cosines.
        double computedA = degreesFromCosine((sideB * sideB + computedC * computedC - sideA * sideA) / (2.0 * sideB * computedC));

         // Calculate the remaining angle.
        double computedB = 180.0 - angleC - computedA;

        return createSolution(sideA, sideB, computedC, computedA, computedB, angleC);
    }

    // 8. ASA - TWO ANGLES AND INCLUDED SIDE KNOWN
    // Uses the Law of Sines to calculate the missing sides.
    //
    // C = 180 - A - B
    // a / sin(A) = b / sin(B) = c / sin(C)
    
    public TriangleSolution solveASA() {

        // Check if angles A and B and side C are valid.
        if (!isValidAngle(angleA) || !isValidAngle(angleB) || !isPositiveFinite(sideC)) {

            System.out.println("Cannot solve ASA: Angles A and B " + "and included Side C are required.");

            return null;
        }

        // The sum of two known angles must be less than 180 degrees.
        double angleSum = angleA + angleB;

        if (angleSum >= 180.0) {

            System.out.println("Cannot solve ASA: Angles A and B " + "must add up to less than 180 degrees.");

            return null;
        }

        // Calculate the missing angle C.
        double computedC = 180.0 - angleSum;

        // Calculate the sine of angle C.
        double sinC = Math.sin(Math.toRadians(computedC));

        // Law of Sines: a = c sin(A) / sin(C)
        double computedA = sideC * Math.sin(Math.toRadians(angleA)) / sinC;

         // Law of Sines: b = c sin(B) / sin(C)
        double computedB = sideC * Math.sin(Math.toRadians(angleB)) / sinC;

        return createSolution(computedA, computedB, sideC, angleA, angleB, computedC);
    }

    // 9. SSA - AMBIGUOUS CASE
    // Uses the Law of Sines to check possible triangle solutions.
    //
    // sin(B) = b sin(A) / a
    //
    // SSA may produce:
    // 0 triangles, 1 triangle, or 2 triangles. 
    
    public List<TriangleSolution> solveSSA() {

        // Create a list to store possible triangle solutions.
        List<TriangleSolution> solutions = new ArrayList<TriangleSolution>();

        // Check if the required measurements are available.
        if (!isValidAngle(angleA) || !isPositiveFinite(sideA) || !isPositiveFinite(sideB)) {

            System.out.println("Cannot solve SSA: Angle A, its opposite " + "Side A, and Side B are required.");

            return solutions;
        }

        // Law of Sines: sin(B) = b sin(A) / a
        double sinB = sideB * Math.sin(Math.toRadians(angleA)) / sideA;

        // A sine value greater than 1 is impossible.
        if (sinB > 1.0 + EPSILON) {
            return solutions;
        }

         // Keep the value within the valid inverse sine range.
        sinB = clamp(sinB, -1.0, 1.0);

        // First possible angle B.
        double firstB = Math.toDegrees(Math.asin(sinB));

        addSsaCandidate(solutions, firstB);

        // The second possible angle has the same sine value.
        // It is equal to 180 degrees minus the first angle.
        double secondB = 180.0 - firstB;

        // Avoid adding the same triangle twice.
        if (Math.abs(secondB - firstB) > EPSILON) {
            addSsaCandidate(solutions, secondB);
        }

        return solutions;
    }

    // Checks and adds a possible SSA triangle.
    private void addSsaCandidate(List<TriangleSolution> solutions, double candidateB) {

        double candidateC = 180.0 - angleA - candidateB;

        if (candidateB <= 0.0 || candidateC <= 0.0) {
            return;
        }

        // Law of Sines:
        // c / sin(C) = a / sin(A)
        double computedC = sideA * Math.sin(Math.toRadians(candidateC)) / Math.sin(Math.toRadians(angleA));

        if (!isPositiveFinite(computedC)) {
            return;
        }

        TriangleSolution candidate = createSolution(sideA, sideB, computedC, angleA, candidateB, candidateC);

        if (candidate != null) {
            solutions.add(candidate);
        }
    }

    // 10. HERON'S FORMULA
    // Calculates the triangle area using its three side lengths.
    //
    // s = (a + b + c) / 2
    // Area = sqrt[s(s-a)(s-b)(s-c)] 
    
    public double calculateHeronArea() {
        return calculateHeronArea(sideA, sideB, sideC);
    }

    public double calculateHeronArea(double a, double b, double c) {

        if (!hasValidTriangleSides(a, b, c)) {

            System.out.println("Cannot calculate Heron's area: " + "The sides do not form a valid triangle.");

            return Double.NaN;
        }

        // Semi-perimeter.
        double semiPerimeter = (a + b + c) / 2.0;

        // Heron's formula:
        // Area = sqrt(s(s-a)(s-b)(s-c))
        double areaSquared = semiPerimeter * (semiPerimeter - a) * (semiPerimeter - b) * (semiPerimeter - c);

        return Math.sqrt(Math.max(0.0, areaSquared));
    }

    // 11. PERIMETER CALCULATION
    // Perimeter is the total length of all three sides.
    //
    // P = a + b + c
    public double calculatePerimeter(double a, double b, double c) {

        if (!hasValidTriangleSides(a, b, c)) {

            System.out.println("Cannot calculate perimeter: " + "The sides do not form a valid triangle.");

            return Double.NaN;
        }

        return a + b + c;
    }

    // 12. PARAMETRIC SWEEP
    // Keeps Side A and Side B fixed.
    // Changes the included Angle C.
    // Displays Side C and Area in a formatted table.
    public void printIncludedAngleSweep(double startAngle, double endAngle, double stepDegrees) {

        if (!isPositiveFinite(sideA) || !isPositiveFinite(sideB)) {

            System.out.println("Sweep error: Set valid positive " + "Side A and Side B first.");

            return;
        }

        // Validate the starting angle, ending angle, and step.
        if (!isValidAngle(startAngle) || !isValidAngle(endAngle) || !Double.isFinite(stepDegrees) || stepDegrees <= 0.0) {

            System.out.println("Sweep error: Start and end angles must " + "be between 0 and 180 degrees, " + "and step must be positive.");

            return;
        }

        // The ending angle cannot be smaller than the starting angle.
        if (endAngle < startAngle) {

            System.out.println("Sweep error: End angle must be greater " + "than or equal to start angle.");

            return;
        }

        // Calculate how many rows the table will have.
        int rowCount = (int) Math.floor((endAngle - startAngle) / stepDegrees + EPSILON) + 1;

        // Prevent an excessively large sweep.
        if (rowCount > MAX_SWEEP_ROWS) {

            System.out.println("Sweep error: Choose a larger step. " + "Maximum is " + MAX_SWEEP_ROWS + " rows.");

            return;
        }

        System.out.println("\nPARAMETRIC SWEEP: FIXED SIDE A AND SIDE B; " + "VARYING INCLUDED ANGLE C");

        System.out.printf(Locale.US, "%12s | %16s | %16s%n", "Angle C (deg)", "Side C", "Area");

        System.out.println("---------------------------------------------------------------");

        for (int i = 0; i < rowCount; i++) {

            double includedAngle = startAngle + i * stepDegrees;

            if (includedAngle > endAngle + EPSILON) {
                break;
            }

            // Law of Cosines:
            // c² = a² + b² - 2ab cos(C)
            double cSquared = sideA * sideA + sideB * sideB - 2.0 * sideA * sideB * Math.cos(Math.toRadians(includedAngle));

            double computedC = Math.sqrt(Math.max(0.0, cSquared));

            // Area = 1/2 ab sin(C)
            double area = 0.5 * sideA * sideB * Math.sin(Math.toRadians(includedAngle));

            System.out.printf(Locale.US, "%12.2f | %16.4f | %16.4f%n", includedAngle, computedC, area);
        }

        System.out.println("---------------------------------------------------------------");
    }

    // 13. SHARED VALIDATION METHODS
    // Checks if three sides can form a triangle.
    // Triangle inequality:
    // a + b > c
    // a + c > b
    // b + c > a
    private boolean hasValidTriangleSides(double a, double b, double c) {

        if (!isPositiveFinite(a) || !isPositiveFinite(b) || !isPositiveFinite(c)) {

            return false;
        }

        double tolerance = EPSILON * Math.max(a, Math.max(b, c));

        return a + b > c + tolerance && a + c > b + tolerance && b + c > a + tolerance;
    }

    private boolean isPositiveFinite(double value) {
        return Double.isFinite(value) && value > 0.0;
    }

    private boolean isValidAngle(double value) {
        return Double.isFinite(value) && value > 0.0 && value < 180.0;
    }

    // Converts a cosine value into an angle in degrees.
    private double degreesFromCosine(double cosine) {

        return Math.toDegrees(Math.acos(clamp(cosine, -1.0, 1.0)));
    }

    // Prevents floating-point values from going outside a given range.
    private double clamp(double value, double minimum, double maximum) {

        return Math.max(minimum, Math.min(maximum, value));
    }

    // 14. CREATES AND VALIDATES THE FINAL SOLUTION
    private TriangleSolution createSolution(double a, double b, double c, double aAngle, double bAngle, double cAngle) {

        if (!hasValidTriangleSides(a, b, c) || !isValidAngle(aAngle) || !isValidAngle(bAngle) || !isValidAngle(cAngle)) {

            System.out.println("Calculation error: The supplied values " + "did not produce a valid triangle.");

            return null;
        }

        double angleSum = aAngle + bAngle + cAngle;

        if (Math.abs(angleSum - 180.0) > 1.0e-6) {

            System.out.println("Calculation error: Computed angles " + "do not sum to 180 degrees.");

            return null;
        }

        double area = calculateHeronArea(a, b, c);

        double perimeter = calculatePerimeter(a, b, c);

        if (!Double.isFinite(area) || !Double.isFinite(perimeter)) {

            return null;
        }

        return new TriangleSolution(a, b, c, aAngle, bAngle, cAngle, area, perimeter);
    }

    // 15. NESTED RESULT CLASS
    // Stores the calculated triangle results.
    // Its attributes are also private.
    public static class TriangleSolution {

        private final double sideA;
        private final double sideB;
        private final double sideC;

        private final double angleA;
        private final double angleB;
        private final double angleC;

        private final double area;
        private final double perimeter;

        private TriangleSolution(
                double sideA, double sideB, double sideC,
                double angleA, double angleB, double angleC,
                double area, double perimeter) {

            this.sideA = sideA;
            this.sideB = sideB;
            this.sideC = sideC;

            this.angleA = angleA;
            this.angleB = angleB;
            this.angleC = angleC;

            this.area = area;
            this.perimeter = perimeter;
        }

        public double getSideA() {
            return sideA;
        }

        public double getSideB() {
            return sideB;
        }

        public double getSideC() {
            return sideC;
        }

        public double getAngleA() {
            return angleA;
        }

        public double getAngleB() {
            return angleB;
        }

        public double getAngleC() {
            return angleC;
        }

        public double getArea() {
            return area;
        }

        public double getPerimeter() {
            return perimeter;
        }
    }
}
