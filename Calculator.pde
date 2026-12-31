import java.util.HashMap;

CalculatorModel calculator;
HashMap<String, PFont> fonts;
color darkestGrey;
color lightGrey;
color white;
color red;
color footerGrey;
PImage plusOrMinusDarkestGrey;
PImage plusOrMinusRed;

final int CONTROL_NONE = 0;
final int CONTROL_DOT = 1;
final int CONTROL_SIGN = 2;
final int CONTROL_EQUALS = 3;
final int CONTROL_ADD = 4;
final int CONTROL_SUBTRACT = 5;
final int CONTROL_MULTIPLY = 6;
final int CONTROL_DIVIDE = 7;

int feedbackControl = CONTROL_NONE;
int feedbackStartedAt;

void settings() {
  size(465, 620);
}

void setup() {
  calculator = new CalculatorModel();
  fonts = new HashMap<String, PFont>();
  fonts.put("regular", createFont(sketchPath("fonts/OpenSans-Regular.ttf"), 32, true));
  fonts.put("bold", createFont(sketchPath("fonts/OpenSans-Bold.ttf"), 32, true));
  fonts.put("light", createFont(sketchPath("fonts/OpenSans-Light.ttf"), 32, true));
  fonts.put("semibold", createFont(sketchPath("fonts/OpenSans-Semibold.ttf"), 32, true));

  PImage appIcon = loadImage(sketchPath("images/calculator-icon.png"));
  if (appIcon == null) {
    throw new IllegalStateException("The calculator app icon could not be loaded from the images folder.");
  }
  surface.setIcon(appIcon);

  darkestGrey = #313131;
  lightGrey = #E6E7E6;
  white = #FFFFFF;
  red = #FF4D19;
  footerGrey = #CECACE;

  plusOrMinusDarkestGrey = loadImage(sketchPath("symbols/plus_or_minus_darkest_grey.png"));
  plusOrMinusRed = loadImage(sketchPath("symbols/plus_or_minus_red.png"));
  if (plusOrMinusDarkestGrey == null || plusOrMinusRed == null) {
    throw new IllegalStateException("The calculator sign icons could not be loaded from the symbols folder.");
  }
}

void draw() {
  background(white);
  drawDisplay();
  drawOperatorPanel();
  drawFooter();
  updateCursor();
}

void drawDisplay() {
  fill(white);
  noStroke();
  rect(0, 0, width, 226);

  String firstLine = calculator.getFirstLine();
  drawFittedRightText(firstLine, width - 16, 115, 51.5, 23, fonts.get("regular"), darkestGrey, width - 32);

  String secondOperator = calculator.getSecondOperator();
  String secondOperand = calculator.getSecondOperand();
  drawText(secondOperator, 15, 202, 52, fonts.get("regular"), darkestGrey, LEFT, BASELINE);
  drawFittedRightText(secondOperand, width - 16, 202, 51.5, 23, fonts.get("regular"), darkestGrey, width - 110);

  fill(red);
  rect(0, 226, width, 87);
  drawText("=", 15, 291, 55, fonts.get("regular"), white, LEFT, BASELINE);
  drawFittedRightText(calculator.getResultText(), width - 16, 290, 51.5, 21, fonts.get("bold"), white, width - 96);
}

void drawOperatorPanel() {
  fill(lightGrey);
  noStroke();
  rect(0, 313, width, 250);

  drawCircle(68, 500, 70, 70, white);
  fill(isFeedbackActive(CONTROL_DOT) ? red : darkestGrey);
  ellipseMode(CENTER);
  ellipse(68, 500, 7, 7);

  drawCircle(397, 500, 70, 70, white);
  image(isFeedbackActive(CONTROL_SIGN) ? plusOrMinusRed : plusOrMinusDarkestGrey, 376, 466);

  noFill();
  stroke(white);
  strokeWeight(39);
  ellipseMode(CENTER);
  ellipse(233, 440, 151, 151);
  noStroke();
  drawCircle(233, 440, 112, 112, lightGrey);

  drawText("−", 233, 381, 48, fonts.get("semibold"), darkestGrey, CENTER, BASELINE);
  drawText("×", 309, 459, 48, fonts.get("semibold"), darkestGrey, CENTER, BASELINE);
  drawText("+", 233, 533, 48, fonts.get("semibold"), darkestGrey, CENTER, BASELINE);
  drawText("÷", 157, 459, 48, fonts.get("semibold"), darkestGrey, CENTER, BASELINE);
  drawText("=", 233, 472, 80, fonts.get("light"), isFeedbackActive(CONTROL_EQUALS) ? red : darkestGrey, CENTER, BASELINE);
}

void drawFooter() {
  fill(footerGrey);
  noStroke();
  rect(0, 563, width, 57);
  drawText("Clear", 15, 602, 25, fonts.get("semibold"), darkestGrey, LEFT, BASELINE);
  drawText("Clear All", width - 15, 602, 25, fonts.get("semibold"), darkestGrey, RIGHT, BASELINE);
}

void drawText(String value, float x, float y, float size, PFont font, color fillColor, int horizontalAlign, int verticalAlign) {
  textFont(font);
  textSize(size);
  textAlign(horizontalAlign, verticalAlign);
  fill(fillColor);
  text(value, x, y);
}

void drawFittedRightText(String value, float x, float y, float preferredSize, float minimumSize, PFont font, color fillColor, float maxWidth) {
  String fitted = value == null ? "" : value;
  textFont(font);
  float size = preferredSize;
  textSize(size);
  while (size > minimumSize && textWidth(fitted) > maxWidth) {
    size -= 1;
    textSize(size);
  }
  if (textWidth(fitted) > maxWidth) {
    String suffix = fitted;
    while (suffix.length() > 1 && textWidth("…" + suffix) > maxWidth) {
      suffix = suffix.substring(1);
    }
    fitted = "…" + suffix;
  }
  textSize(size);
  textAlign(RIGHT, BASELINE);
  fill(fillColor);
  text(fitted, x, y);
}

void drawCircle(float centerX, float centerY, float circleWidth, float circleHeight, color fillColor) {
  ellipseMode(CENTER);
  noStroke();
  fill(fillColor);
  ellipse(centerX, centerY, circleWidth, circleHeight);
}

boolean isFeedbackActive(int control) {
  return feedbackControl == control && millis() - feedbackStartedAt < 300;
}

void showFeedback(int control) {
  feedbackControl = control;
  feedbackStartedAt = millis();
}

boolean isMouseInsideCircle(float centerX, float centerY, float radius) {
  return dist(mouseX, mouseY, centerX, centerY) <= radius;
}

int getControlUnderPointer() {
  if (isMouseInsideCircle(68, 500, 35)) {
    return CONTROL_DOT;
  }
  if (isMouseInsideCircle(397, 500, 35)) {
    return CONTROL_SIGN;
  }
  if (isMouseInsideCircle(233, 440, 56)) {
    return CONTROL_EQUALS;
  }
  if (isMouseInsideCircle(233, 363, 25)) {
    return CONTROL_SUBTRACT;
  }
  if (isMouseInsideCircle(309, 440, 25)) {
    return CONTROL_MULTIPLY;
  }
  if (isMouseInsideCircle(233, 517, 25)) {
    return CONTROL_ADD;
  }
  if (isMouseInsideCircle(157, 440, 25)) {
    return CONTROL_DIVIDE;
  }
  return CONTROL_NONE;
}

void updateCursor() {
  boolean overFooterAction = mouseY >= 563 && mouseY <= height
    && (mouseX <= 180 || mouseX >= width - 180);
  cursor(getControlUnderPointer() != CONTROL_NONE || overFooterAction ? HAND : ARROW);
}

void mousePressed() {
  int control = getControlUnderPointer();
  if (control == CONTROL_DOT) {
    calculator.inputDecimal();
    showFeedback(control);
  } else if (control == CONTROL_SIGN) {
    calculator.toggleSign();
    showFeedback(control);
  } else if (control == CONTROL_EQUALS) {
    calculator.pressEquals();
    showFeedback(control);
  } else if (control == CONTROL_ADD) {
    calculator.inputOperator('+');
  } else if (control == CONTROL_SUBTRACT) {
    calculator.inputOperator('-');
  } else if (control == CONTROL_MULTIPLY) {
    calculator.inputOperator('*');
  } else if (control == CONTROL_DIVIDE) {
    calculator.inputOperator('/');
  } else if (mouseY >= 563 && mouseY <= height && mouseX <= 180) {
    calculator.clearEntry();
  } else if (mouseY >= 563 && mouseY <= height && mouseX >= width - 180) {
    calculator.clearAll();
  }
}

void keyPressed() {
  if (key == CODED) {
    if (keyCode == BACKSPACE || keyCode == DELETE) {
      calculator.clearEntry();
    } else if (keyCode == ESC) {
      key = 0;
      calculator.clearAll();
    }
    return;
  }

  if (key >= '0' && key <= '9') {
    calculator.inputDigit(key);
  } else if (key == '.' || key == ',') {
    calculator.inputDecimal();
  } else if (key == '+' || key == '-' || key == '−') {
    calculator.inputOperator(key == '+' ? '+' : '-');
  } else if (key == '*' || key == 'x' || key == 'X' || key == '×') {
    calculator.inputOperator('*');
  } else if (key == '/' || key == '÷') {
    calculator.inputOperator('/');
  } else if (key == '=' || key == ENTER || key == RETURN) {
    calculator.pressEquals();
    showFeedback(CONTROL_EQUALS);
  } else if (key == 'n' || key == 'N') {
    calculator.toggleSign();
  } else if (key == 'c' || key == 'C') {
    calculator.clearEntry();
  } else if (key == 'a' || key == 'A') {
    calculator.clearAll();
  } else if (key == BACKSPACE || key == DELETE) {
    calculator.clearEntry();
  }
}
