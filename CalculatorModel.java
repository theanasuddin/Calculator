import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CalculatorModel {
  private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;
  private static final int MAX_INPUT_DIGITS = 16;
  private static final int MAX_OPERANDS = 64;
  private static final int DISPLAY_DECIMAL_PLACES = 12;
  private static final BigDecimal ZERO = BigDecimal.ZERO;
  private static final String DIVISION_ERROR = "Cannot divide by zero";

  private final List<BigDecimal> values = new ArrayList<BigDecimal>();
  private final List<Character> operators = new ArrayList<Character>();
  private final List<BigDecimal> lastExpressionValues = new ArrayList<BigDecimal>();
  private final List<Character> lastExpressionOperators = new ArrayList<Character>();

  private String entry = "0";
  private boolean hasEntryInput;
  private boolean awaitingOperand;
  private boolean resultShown;
  private boolean error;
  private String inputWarning;
  private BigDecimal resultValue = ZERO;
  private Character repeatedOperator;
  private BigDecimal repeatedOperand;

  public void inputDigit(char digit) {
    if (digit < '0' || digit > '9') {
      return;
    }
    if (error) {
      clearAll();
    }
    if (resultShown) {
      startFreshEntry();
    }
    if (awaitingOperand) {
      entry = "";
      hasEntryInput = false;
      awaitingOperand = false;
    }
    if (!hasEntryInput) {
      entry = digit == '0' ? "0" : Character.toString(digit);
      hasEntryInput = true;
      return;
    }
    if (digitCount(entry) >= MAX_INPUT_DIGITS) {
      inputWarning = "Entry limit reached";
      return;
    }
    inputWarning = null;
    if ("0".equals(entry)) {
      entry = digit == '0' ? "0" : Character.toString(digit);
    } else if ("-0".equals(entry)) {
      entry = digit == '0' ? "-0" : "-" + digit;
    } else {
      entry += digit;
    }
  }

  public void inputDecimal() {
    if (error) {
      clearAll();
    }
    if (resultShown) {
      startFreshEntry();
    }
    inputWarning = null;
    if (awaitingOperand) {
      entry = "0.";
      hasEntryInput = true;
      awaitingOperand = false;
    } else if (!hasEntryInput) {
      entry = "0.";
      hasEntryInput = true;
    } else if (entry.indexOf('.') < 0) {
      entry += ".";
    }
  }

  public void inputOperator(char operator) {
    if (error || !isOperator(operator)) {
      return;
    }
    inputWarning = null;
    repeatedOperator = null;
    repeatedOperand = null;
    if (resultShown) {
      values.clear();
      operators.clear();
      values.add(resultValue);
      resultShown = false;
      entry = "";
      hasEntryInput = false;
      awaitingOperand = true;
      operators.add(operator);
      return;
    }
    if (awaitingOperand) {
      if (!operators.isEmpty()) {
        operators.set(operators.size() - 1, operator);
      }
      return;
    }
    if (operators.size() >= MAX_OPERANDS - 1) {
      inputWarning = "Calculation limit reached";
      return;
    }
    values.add(parseEntry());
    operators.add(operator);
    entry = "";
    hasEntryInput = false;
    awaitingOperand = true;
  }

  public void toggleSign() {
    if (error) {
      return;
    }
    inputWarning = null;
    if (resultShown) {
      resultValue = resultValue.negate();
      entry = resultValue.toPlainString();
      lastExpressionValues.clear();
      lastExpressionOperators.clear();
      lastExpressionValues.add(resultValue);
      repeatedOperator = null;
      repeatedOperand = null;
      return;
    }
    if (awaitingOperand) {
      entry = "-0";
      hasEntryInput = true;
      awaitingOperand = false;
    } else if (entry.startsWith("-")) {
      entry = entry.substring(1);
      hasEntryInput = true;
    } else {
      entry = "-" + entry;
      hasEntryInput = true;
    }
  }

  public void pressEquals() {
    if (error) {
      return;
    }
    inputWarning = null;
    if (resultShown) {
      repeatLastOperation();
      return;
    }

    List<BigDecimal> calculationValues = new ArrayList<BigDecimal>(values);
    List<Character> calculationOperators = new ArrayList<Character>(operators);
    if (calculationOperators.isEmpty()) {
      calculationValues.add(parseEntry());
    } else if (awaitingOperand) {
      if (calculationValues.isEmpty()) {
        return;
      }
      calculationValues.add(calculationValues.get(calculationValues.size() - 1));
    } else {
      calculationValues.add(parseEntry());
    }

    if (calculationValues.size() != calculationOperators.size() + 1) {
      return;
    }
    rememberExpression(calculationValues, calculationOperators);
    if (calculationOperators.isEmpty()) {
      resultValue = calculationValues.get(0);
      repeatedOperator = null;
      repeatedOperand = null;
    } else {
      repeatedOperator = calculationOperators.get(calculationOperators.size() - 1);
      repeatedOperand = calculationValues.get(calculationValues.size() - 1);
    }
    try {
      resultValue = evaluate(calculationValues, calculationOperators);
      error = false;
    } catch (ArithmeticException exception) {
      error = true;
      repeatedOperator = null;
      repeatedOperand = null;
    }
    resultShown = true;
    values.clear();
    operators.clear();
    entry = resultValue.toPlainString();
    hasEntryInput = false;
    awaitingOperand = false;
  }

  public void clearEntry() {
    if (error || resultShown) {
      clearAll();
      return;
    }
    entry = "0";
    inputWarning = null;
    hasEntryInput = true;
    awaitingOperand = false;
  }

  public void clearAll() {
    values.clear();
    operators.clear();
    lastExpressionValues.clear();
    lastExpressionOperators.clear();
    entry = "0";
    hasEntryInput = false;
    awaitingOperand = false;
    resultShown = false;
    error = false;
    inputWarning = null;
    resultValue = ZERO;
    repeatedOperator = null;
    repeatedOperand = null;
  }

  public String getFirstLine() {
    if (!resultShown && !error && operators.isEmpty()) {
      return formatEntry(entry);
    }
    List<BigDecimal> displayValues = getDisplayValues();
    List<Character> displayOperators = getDisplayOperators();
    if (displayOperators.isEmpty()) {
      return displayValues.isEmpty() ? "0" : formatValue(displayValues.get(0));
    }
    int prefixCount = isDisplayWaiting() ? displayValues.size() : displayValues.size() - 1;
    if (prefixCount <= 0) {
      return "0";
    }
    return joinExpression(displayValues, displayOperators, prefixCount);
  }

  public String getSecondLine() {
    List<BigDecimal> displayValues = getDisplayValues();
    List<Character> displayOperators = getDisplayOperators();
    if (displayOperators.isEmpty()) {
      return "";
    }
    char lastOperator = displayOperators.get(displayOperators.size() - 1);
    String operatorText = displayOperator(lastOperator);
    if (isDisplayWaiting() || displayValues.isEmpty()) {
      return operatorText;
    }
    return operatorText + "  " + formatValue(displayValues.get(displayValues.size() - 1));
  }

  public String getSecondOperator() {
    List<Character> displayOperators = getDisplayOperators();
    return displayOperators.isEmpty() ? "" : displayOperator(displayOperators.get(displayOperators.size() - 1));
  }

  public String getSecondOperand() {
    List<BigDecimal> displayValues = getDisplayValues();
    if (getDisplayOperators().isEmpty() || isDisplayWaiting() || displayValues.isEmpty()) {
      return "";
    }
    if (!resultShown && !error) {
      return formatEntry(entry);
    }
    return formatValue(displayValues.get(displayValues.size() - 1));
  }

  public String getResultText() {
    if (error) {
      return DIVISION_ERROR;
    }
    if (inputWarning != null) {
      return inputWarning;
    }
    if (resultShown) {
      return formatValue(resultValue);
    }
    if (awaitingOperand) {
      return "";
    }
    if (operators.isEmpty()) {
      return formatEntry(entry);
    }
    List<BigDecimal> calculationValues = new ArrayList<BigDecimal>(values);
    calculationValues.add(parseEntry());
    try {
      return formatValue(evaluate(calculationValues, operators));
    } catch (ArithmeticException exception) {
      return DIVISION_ERROR;
    }
  }

  public boolean isError() {
    return error;
  }

  private List<BigDecimal> getDisplayValues() {
    if (resultShown || error) {
      return new ArrayList<BigDecimal>(lastExpressionValues);
    }
    List<BigDecimal> displayValues = new ArrayList<BigDecimal>(values);
    if (!awaitingOperand) {
      displayValues.add(parseEntry());
    }
    return displayValues;
  }

  private List<Character> getDisplayOperators() {
    return new ArrayList<Character>(resultShown || error ? lastExpressionOperators : operators);
  }

  private boolean isDisplayWaiting() {
    return !resultShown && !error && awaitingOperand;
  }

  private void repeatLastOperation() {
    if (repeatedOperator == null || repeatedOperand == null) {
      return;
    }
    List<BigDecimal> repeatedValues = new ArrayList<BigDecimal>();
    List<Character> repeatedOperators = new ArrayList<Character>();
    repeatedValues.add(resultValue);
    repeatedValues.add(repeatedOperand);
    repeatedOperators.add(repeatedOperator);
    rememberExpression(repeatedValues, repeatedOperators);
    try {
      resultValue = apply(resultValue, repeatedOperator, repeatedOperand);
      entry = resultValue.toPlainString();
      error = false;
      inputWarning = null;
    } catch (ArithmeticException exception) {
      error = true;
    }
  }

  private void startFreshEntry() {
    values.clear();
    operators.clear();
    lastExpressionValues.clear();
    lastExpressionOperators.clear();
    entry = "0";
    hasEntryInput = false;
    awaitingOperand = false;
    resultShown = false;
    error = false;
    inputWarning = null;
    repeatedOperator = null;
    repeatedOperand = null;
  }

  private void rememberExpression(List<BigDecimal> expressionValues, List<Character> expressionOperators) {
    lastExpressionValues.clear();
    lastExpressionValues.addAll(expressionValues);
    lastExpressionOperators.clear();
    lastExpressionOperators.addAll(expressionOperators);
  }

  private BigDecimal parseEntry() {
    if (entry == null || entry.length() == 0 || "-".equals(entry) || ".".equals(entry) || "-.".equals(entry)) {
      return ZERO;
    }
    String normalized = entry.endsWith(".") ? entry.substring(0, entry.length() - 1) : entry;
    return new BigDecimal(normalized);
  }

  private static BigDecimal evaluate(List<BigDecimal> expressionValues, List<Character> expressionOperators) {
    if (expressionValues.size() != expressionOperators.size() + 1) {
      throw new IllegalArgumentException("The expression must have one more operand than operator.");
    }
    List<BigDecimal> reducedValues = new ArrayList<BigDecimal>();
    List<Character> reducedOperators = new ArrayList<Character>();
    BigDecimal term = expressionValues.get(0);
    for (int index = 0; index < expressionOperators.size(); index++) {
      char operator = expressionOperators.get(index);
      BigDecimal next = expressionValues.get(index + 1);
      if (operator == '*' || operator == '/') {
        term = apply(term, operator, next);
      } else {
        reducedValues.add(term);
        reducedOperators.add(operator);
        term = next;
      }
    }
    reducedValues.add(term);

    BigDecimal result = reducedValues.get(0);
    for (int index = 0; index < reducedOperators.size(); index++) {
      result = apply(result, reducedOperators.get(index), reducedValues.get(index + 1));
    }
    return result;
  }

  private static BigDecimal apply(BigDecimal left, char operator, BigDecimal right) {
    switch (operator) {
      case '+':
        return left.add(right, MATH_CONTEXT);
      case '-':
        return left.subtract(right, MATH_CONTEXT);
      case '*':
        return left.multiply(right, MATH_CONTEXT);
      case '/':
        if (right.compareTo(ZERO) == 0) {
          throw new ArithmeticException(DIVISION_ERROR);
        }
        return left.divide(right, MATH_CONTEXT);
      default:
        throw new IllegalArgumentException("Unsupported operator: " + operator);
    }
  }

  private static boolean isOperator(char operator) {
    return operator == '+' || operator == '-' || operator == '*' || operator == '/';
  }

  private static String joinExpression(List<BigDecimal> expressionValues, List<Character> expressionOperators, int count) {
    StringBuilder text = new StringBuilder();
    int lastValueIndex = Math.min(count, expressionValues.size()) - 1;
    for (int index = 0; index <= lastValueIndex; index++) {
      if (index > 0) {
        text.append("  ").append(displayOperator(expressionOperators.get(index - 1))).append("  ");
      }
      text.append(formatValue(expressionValues.get(index)));
    }
    return text.toString();
  }

  private static String displayOperator(char operator) {
    if (operator == '*') {
      return "×";
    }
    if (operator == '/') {
      return "÷";
    }
    if (operator == '-') {
      return "−";
    }
    return Character.toString(operator);
  }

  private static String formatEntry(String value) {
    if (value == null || value.length() == 0) {
      return "0";
    }
    boolean negative = value.startsWith("-");
    String unsigned = negative ? value.substring(1) : value;
    int decimalPoint = unsigned.indexOf('.');
    String integerPart = decimalPoint >= 0 ? unsigned.substring(0, decimalPoint) : unsigned;
    String fractionalPart = decimalPoint >= 0 ? unsigned.substring(decimalPoint) : "";
    String grouped = groupInteger(integerPart);
    return (negative ? "−" : "") + grouped + fractionalPart;
  }

  private static String formatValue(BigDecimal value) {
    if (value.compareTo(ZERO) == 0) {
      return "0";
    }
    if (value.abs().compareTo(new BigDecimal("0.00000001")) < 0) {
      String scientific = value.round(new MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros().toString().replace("E", "e");
      return scientific.startsWith("-") ? "−" + scientific.substring(1) : scientific;
    }
    BigDecimal rounded = value.setScale(DISPLAY_DECIMAL_PLACES, RoundingMode.HALF_UP).stripTrailingZeros();
    int integerDigits = Math.max(1, rounded.precision() - rounded.scale());
    if (integerDigits > 15) {
      String scientific = rounded.round(new MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros().toString().replace("E", "e");
      return scientific.startsWith("-") ? "−" + scientific.substring(1) : scientific;
    }
    String plain = rounded.toPlainString();
    int decimalPoint = plain.indexOf('.');
    String integerPart = decimalPoint >= 0 ? plain.substring(0, decimalPoint) : plain;
    String fractionalPart = decimalPoint >= 0 ? plain.substring(decimalPoint) : "";
    boolean negative = integerPart.startsWith("-");
    String unsignedInteger = negative ? integerPart.substring(1) : integerPart;
    return (negative ? "−" : "") + groupInteger(unsignedInteger) + fractionalPart;
  }

  private static String groupInteger(String digits) {
    StringBuilder grouped = new StringBuilder();
    for (int index = 0; index < digits.length(); index++) {
      if (index > 0 && (digits.length() - index) % 3 == 0) {
        grouped.append(',');
      }
      grouped.append(digits.charAt(index));
    }
    return grouped.toString();
  }

  private static int digitCount(String value) {
    int count = 0;
    for (int index = 0; index < value.length(); index++) {
      if (Character.isDigit(value.charAt(index))) {
        count++;
      }
    }
    return count;
  }
}
