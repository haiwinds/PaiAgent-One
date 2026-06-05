package com.paiagent.engine.context;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves variable references in template strings.
 * Syntax: {{nodeId.outputField}}
 */
public class VariableResolver {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)}}");

    /**
     * Resolve all variable references in the template string using the execution context.
     *
     * @param template the template string with {{nodeId.field}} placeholders
     * @param context  the execution context containing node outputs
     * @return the resolved string
     * @throws IllegalArgumentException if a referenced variable doesn't exist (strict mode)
     */
    public static String resolve(String template, ExecutionContext context) {
        if (template == null || template.isEmpty()) {
            return template;
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String expression = matcher.group(1).trim();
            String[] parts = expression.split("\\.", 2);

            if (parts.length != 2) {
                throw new IllegalArgumentException(
                        "Invalid variable reference: '{{" + expression + "}}'. Expected format: {{nodeId.field}}");
            }

            String nodeId = parts[0].trim();
            String fieldName = parts[1].trim();

            Object value = context.getNodeOutputField(nodeId, fieldName);
            if (value == null) {
                throw new IllegalArgumentException(
                        "Variable reference '{{" + expression + "}}' could not be resolved. " +
                        "Node '" + nodeId + "' output field '" + fieldName + "' not found.");
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(value.toString()));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * Resolve variable references in a map of input mappings.
     */
    public static Map<String, Object> resolveMappings(Map<String, String> inputMappings, ExecutionContext context) {
        Map<String, Object> resolved = new java.util.HashMap<>();
        for (Map.Entry<String, String> entry : inputMappings.entrySet()) {
            String value = entry.getValue();
            // Check if it's a pure variable reference (entire value is {{...}})
            if (value.matches("^\\{\\{[^}]+}}$")) {
                // Return the raw object (not stringified) for non-string types
                String expr = value.substring(2, value.length() - 2).trim();
                String[] parts = expr.split("\\.", 2);
                Object rawValue = context.getNodeOutputField(parts[0].trim(), parts[1].trim());
                resolved.put(entry.getKey(), rawValue);
            } else {
                // Template string: resolve as string
                resolved.put(entry.getKey(), resolve(value, context));
            }
        }
        return resolved;
    }
}
