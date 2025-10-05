package com.example.lab5colorchooser;

// ColorChooserController.java
// Controller for the ColorChooser app with bidirectional bindings
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.converter.NumberStringConverter;

public class ColorChooserController {
    // instance variables for interacting with GUI components
    @FXML private Slider redSlider;
    @FXML private Slider greenSlider;
    @FXML private Slider blueSlider;
    @FXML private Slider alphaSlider;
    @FXML private TextField redTextField;
    @FXML private TextField greenTextField;
    @FXML private TextField blueTextField;
    @FXML private TextField alphaTextField;
    @FXML private Rectangle colorRectangle;

    // properties for bidirectional binding
    private DoubleProperty redProperty = new SimpleDoubleProperty(0);
    private DoubleProperty greenProperty = new SimpleDoubleProperty(0);
    private DoubleProperty blueProperty = new SimpleDoubleProperty(0);
    private DoubleProperty alphaProperty = new SimpleDoubleProperty(1.0);

    public void initialize() {
        // Set up text formatters for validation
        setupTextFieldFormatter(redTextField, 0, 255);
        setupTextFieldFormatter(greenTextField, 0, 255);
        setupTextFieldFormatter(blueTextField, 0, 255);
        setupTextFieldFormatter(alphaTextField, 0.0, 1.0);

        // Create bidirectional bindings between properties and sliders
        redProperty.bindBidirectional(redSlider.valueProperty());
        greenProperty.bindBidirectional(greenSlider.valueProperty());
        blueProperty.bindBidirectional(blueSlider.valueProperty());
        alphaProperty.bindBidirectional(alphaSlider.valueProperty());

        // Create bidirectional bindings between properties and text fields
        redTextField.textProperty().bindBidirectional(redProperty, new NumberStringConverter());
        greenTextField.textProperty().bindBidirectional(greenProperty, new NumberStringConverter());
        blueTextField.textProperty().bindBidirectional(blueProperty, new NumberStringConverter());
        alphaTextField.textProperty().bindBidirectional(alphaProperty, new NumberStringConverter("%.2f"));

        // Listener that updates the rectangle color when any property changes
        ChangeListener<Number> colorChangeListener = new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observable,
                                Number oldValue, Number newValue) {
                updateColorRectangle();
            }
        };

        // Add listeners to all color properties
        redProperty.addListener(colorChangeListener);
        greenProperty.addListener(colorChangeListener);
        blueProperty.addListener(colorChangeListener);
        alphaProperty.addListener(colorChangeListener);

        // Initialize the color rectangle
        updateColorRectangle();
    }

    // Helper method to set up text formatters for input validation
    private void setupTextFieldFormatter(TextField textField, double min, double max) {
        TextFormatter<Number> formatter = new TextFormatter<>(new NumberStringConverter(), min,
                change -> {
                    try {
                        String newText = change.getControlNewText();
                        if (newText.isEmpty()) {
                            return change;
                        }

                        double value = Double.parseDouble(newText);
                        if (value >= min && value <= max) {
                            return change;
                        }
                    } catch (NumberFormatException e) {
                        // Invalid number format
                    }
                    return null; // Reject the change
                });

        textField.setTextFormatter(formatter);
    }

    // Updates the color rectangle based on current property values
    private void updateColorRectangle() {
        int red = (int) Math.round(redProperty.get());
        int green = (int) Math.round(greenProperty.get());
        int blue = (int) Math.round(blueProperty.get());
        double alpha = alphaProperty.get();

        // Ensure values are within valid ranges
        red = clamp(red, 0, 255);
        green = clamp(green, 0, 255);
        blue = clamp(blue, 0, 255);
        alpha = clamp(alpha, 0.0, 1.0);

        colorRectangle.setFill(Color.rgb(red, green, blue, alpha));
    }

    // Helper method to clamp values within a range
    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
