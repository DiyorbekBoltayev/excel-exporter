package com.excelexporter.model;

import lombok.Builder;
import lombok.Value;

import java.util.function.Predicate;

/**
 * Conditional style that applies based on cell value.
 * 
 * <p>Example usage:</p>
 * <pre>
 * // Style for negative numbers
 * ColumnStyle redStyle = ColumnStyle.builder()
 *     .font(FontConfig.builder().color("FF0000").bold(true).build())
 *     .build();
 * ConditionalStyle negativeStyle = ConditionalStyle.negative(redStyle);
 * 
 * // Custom condition
 * ConditionalStyle customStyle = ConditionalStyle.when(
 *     value -&gt; value instanceof Number &amp;&amp; ((Number) value).doubleValue() &gt; 1000,
 *     greenStyle
 * );
 * </pre>
 */
@Value
@Builder
public class ConditionalStyle {
    
    /**
     * Predicate to test cell value.
     */
    Predicate<Object> condition;
    
    /**
     * Style to apply when condition matches.
     */
    ColumnStyle style;
    
    /**
     * Test if the condition matches the given value.
     * 
     * @param value the cell value to test
     * @return true if condition matches, false otherwise
     */
    public boolean matches(Object value) {
        return condition != null && condition.test(value);
    }
    
    /**
     * Create a conditional style with a custom condition.
     * 
     * @param condition the predicate to test cell values
     * @param style the style to apply when condition matches
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle when(Predicate<Object> condition, ColumnStyle style) {
        return ConditionalStyle.builder()
                .condition(condition)
                .style(style)
                .build();
    }
    
    /**
     * Create a conditional style for negative numbers.
     * 
     * @param style the style to apply to negative numbers
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle negative(ColumnStyle style) {
        return when(value -> value instanceof Number && ((Number) value).doubleValue() < 0, style);
    }
    
    /**
     * Create a conditional style for positive numbers.
     * 
     * @param style the style to apply to positive numbers
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle positive(ColumnStyle style) {
        return when(value -> value instanceof Number && ((Number) value).doubleValue() > 0, style);
    }
    
    /**
     * Create a conditional style for zero values.
     * 
     * @param style the style to apply to zero values
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle zero(ColumnStyle style) {
        return when(value -> value instanceof Number && ((Number) value).doubleValue() == 0, style);
    }
    
    /**
     * Create a conditional style for values greater than threshold.
     * 
     * @param threshold the minimum value threshold
     * @param style the style to apply
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle greaterThan(double threshold, ColumnStyle style) {
        return when(value -> value instanceof Number && ((Number) value).doubleValue() > threshold, style);
    }
    
    /**
     * Create a conditional style for values less than threshold.
     * 
     * @param threshold the maximum value threshold
     * @param style the style to apply
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle lessThan(double threshold, ColumnStyle style) {
        return when(value -> value instanceof Number && ((Number) value).doubleValue() < threshold, style);
    }
    
    /**
     * Create a conditional style for string values that contain substring.
     * 
     * @param substring the substring to search for
     * @param style the style to apply
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle contains(String substring, ColumnStyle style) {
        return when(value -> value instanceof String && ((String) value).contains(substring), style);
    }
    
    /**
     * Create a conditional style for values equal to target.
     * 
     * @param target the target value to compare
     * @param style the style to apply
     * @return ConditionalStyle instance
     */
    public static ConditionalStyle equals(Object target, ColumnStyle style) {
        return when(value -> value != null && value.equals(target), style);
    }
}
