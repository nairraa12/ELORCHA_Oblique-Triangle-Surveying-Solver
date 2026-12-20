# Oblique Triangle Surveying Solver (Law of Sines and Cosines)
Solving SSS, SAS, and ASA surveying triangles, ambiguous-case check, and Heron's area

## 1. Project Overview

This Java Console Engineering Solver is designed to solve oblique triangles using different surveying measurement combinations.

The program uses the **Law of Sines, Law of Cosines, and Heron's Formula** to calculate missing sides, angles, area, and perimeter.

### Main Features

- **SSS (Side-Side-Side):** Calculates the three missing angles when all three sides are known using the Law of Cosines.
- **SAS (Side-Angle-Side):** Calculates the missing side using the Law of Cosines, then calculates the remaining angles.
- **ASA (Angle-Side-Angle):** Calculates the missing angle and remaining sides using the Law of Sines.
- **SSA (Side-Side-Angle):** Checks the ambiguous case and determines whether zero, one, or two triangles are possible.
- **Heron's Formula:** Calculates the area of a triangle using its three side lengths.
- **Perimeter Calculation:** Calculates the total length of the three sides.
- **Parametric Sweep:** Keeps Side A and Side B fixed while changing the included Angle C. Displays the calculated Side C and area in a formatted table.

All side lengths must use the same unit, while angles must be entered in degrees.

## 2. Source Code Files

The project consists of two separate Java source files.

| File | Description |
|---|---|
| `ObliqueTriangleSolver.java` | Domain/Model Class. Contains private attributes, constructors, getters, validated setters, mathematical calculations, and the parameter sweep. Does not contain Scanner input. |
| `Main.java` | Driver Class. Handles the menu, user input through Scanner, and display of results. |

The model class also contains a nested `TriangleSolution` class that stores the calculated sides, angles, area, and perimeter.


## 3. Mathematical Formulas Used

The program uses the following formulas:

### Law of Sines

\[
\frac{a}{\sin A}=\frac{b}{\sin B}=\frac{c}{\sin C}
\]

Used in ASA and SSA calculations.

### Law of Cosines

\[
c^2=a^2+b^2-2ab\cos C
\]

\[
\cos A=\frac{b^2+c^2-a^2}{2bc}
\]

Used in SSS and SAS calculations.

### Sum of Interior Angles

\[
A+B+C=180^\circ
\]

Used to calculate missing angles.

### Heron's Formula

\[
s=\frac{a+b+c}{2}
\]

\[
Area=\sqrt{s(s-a)(s-b)(s-c)}
\]

Used to calculate the area using the three side lengths.

### Perimeter Formula

\[
P=a+b+c
\]

Used to calculate the total length of the triangle's sides.

### Parameter Sweep Formula

\[
c=\sqrt{a^2+b^2-2ab\cos C}
\]

\[
Area=\frac{1}{2}ab\sin C
\]

Used to calculate the third side and area while varying the included angle.



## 4. AI Usage Disclosure

I used AI Assistance as guides in developing the initial code, understanding Java syntax and OOP concepts, applying the Law of Sines, Law of Cosines, and Heron's Formula, and organizing the program's input validation and output format. AI assistance was also used for adding code comments and checking the program. The formulas and calculations were verified through manual solutions and sample program tests.
