public class CalculatorModelTest {
  private static int assertions;

  public static void main(String[] args) {
    evaluatesWithMathematicalPrecedence();
    acceptsSignedDecimalOperands();
    roundsNonTerminatingDivision();
    formatsSmallResultsInScientificNotation();
    rejectsDivisionByZeroAndRecovers();
    distinguishesEntryClearFromAllClear();
    repeatsTheLastOperationOnEquals();
    normalizesDecimalInputAndGroupsThousands();
    replacesAnUncommittedOperator();
    reportsInputAndExpressionLimits();
    System.out.println("CalculatorModelTest: " + assertions + " assertions passed.");
  }

  private static void evaluatesWithMathematicalPrecedence() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '2');
    operator(model, '+');
    digit(model, '3');
    operator(model, '*');
    digit(model, '4');
    equal("2  +  3", model.getFirstLine());
    equal("×", model.getSecondOperator());
    equal("4", model.getSecondOperand());
    equal("14", model.getResultText());
    model.pressEquals();
    equal("14", model.getResultText());
  }

  private static void acceptsSignedDecimalOperands() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '1');
    operator(model, '+');
    model.toggleSign();
    model.inputDecimal();
    digit(model, '5');
    equal("0.5", model.getResultText());
    model.pressEquals();
    equal("0.5", model.getResultText());
  }

  private static void roundsNonTerminatingDivision() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '1');
    operator(model, '/');
    digit(model, '3');
    equal("0.333333333333", model.getResultText());
    model.pressEquals();
    equal("0.333333333333", model.getResultText());
  }

  private static void formatsSmallResultsInScientificNotation() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '1');
    operator(model, '/');
    digit(model, '1');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    digit(model, '0');
    equal("1e-9", model.getResultText());
  }

  private static void rejectsDivisionByZeroAndRecovers() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '1');
    operator(model, '/');
    digit(model, '0');
    equal("Cannot divide by zero", model.getResultText());
    model.pressEquals();
    check(model.isError(), "equals should preserve a division-by-zero error");
    equal("Cannot divide by zero", model.getResultText());
    digit(model, '8');
    check(!model.isError(), "digit input should recover from an error");
    equal("8", model.getResultText());
  }

  private static void distinguishesEntryClearFromAllClear() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '1');
    digit(model, '2');
    operator(model, '+');
    digit(model, '3');
    model.clearEntry();
    equal("12", model.getFirstLine());
    equal("0", model.getSecondOperand());
    equal("12", model.getResultText());
    digit(model, '5');
    equal("17", model.getResultText());
    model.clearAll();
    equal("0", model.getFirstLine());
    equal("", model.getSecondOperand());
    equal("0", model.getResultText());
  }

  private static void repeatsTheLastOperationOnEquals() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '2');
    operator(model, '+');
    digit(model, '3');
    model.pressEquals();
    model.pressEquals();
    equal("8", model.getResultText());
  }

  private static void normalizesDecimalInputAndGroupsThousands() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '0');
    digit(model, '0');
    digit(model, '1');
    digit(model, '2');
    model.inputDecimal();
    model.inputDecimal();
    digit(model, '3');
    equal("12.3", model.getFirstLine());

    model.clearAll();
    digit(model, '4');
    digit(model, '6');
    digit(model, '6');
    digit(model, '4');
    digit(model, '6');
    digit(model, '4');
    digit(model, '6');
    digit(model, '4');
    equal("46,646,464", model.getFirstLine());
  }

  private static void replacesAnUncommittedOperator() {
    CalculatorModel model = new CalculatorModel();
    digit(model, '7');
    operator(model, '+');
    operator(model, '*');
    digit(model, '2');
    equal("×", model.getSecondOperator());
    equal("14", model.getResultText());
  }

  private static void reportsInputAndExpressionLimits() {
    CalculatorModel inputLimited = new CalculatorModel();
    for (int index = 0; index < 16; index++) {
      digit(inputLimited, '9');
    }
    digit(inputLimited, '9');
    equal("Entry limit reached", inputLimited.getResultText());
    inputLimited.pressEquals();
    check(!"Entry limit reached".equals(inputLimited.getResultText()), "equals should calculate the accepted entry at the digit limit");

    CalculatorModel expressionLimited = new CalculatorModel();
    digit(expressionLimited, '1');
    for (int index = 0; index < 63; index++) {
      operator(expressionLimited, '+');
      digit(expressionLimited, '1');
    }
    operator(expressionLimited, '+');
    equal("Calculation limit reached", expressionLimited.getResultText());
    expressionLimited.pressEquals();
    equal("64", expressionLimited.getResultText());
  }

  private static void digit(CalculatorModel model, char value) {
    model.inputDigit(value);
  }

  private static void operator(CalculatorModel model, char value) {
    model.inputOperator(value);
  }

  private static void equal(String expected, String actual) {
    assertions++;
    if (!expected.equals(actual)) {
      throw new AssertionError("Expected \"" + expected + "\" but got \"" + actual + "\".");
    }
  }

  private static void check(boolean condition, String message) {
    assertions++;
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
