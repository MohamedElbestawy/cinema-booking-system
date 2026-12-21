package core;

/**
 * نتيجة أي عملية: نجحت ولا فشلت، والرسالة، وخطوات التنفيذ اللي بتتعرض في لوحة STEPS.
 */

import java.util.ArrayList;
import java.util.List;

public class OperationResult {
    private final String title;
    private final boolean success;
    private final String message;
    private final List<String> steps;

    private OperationResult(String title, boolean success, String message, List<String> steps) {
        this.title = title;
        this.success = success;
        this.message = message;
        this.steps = steps;
    }

    public static OperationResult ok(String title, String message, List<String> steps) {
        return new OperationResult(title, true, message, steps);
    }

    public static OperationResult error(String title, String message, List<String> steps) {
        return new OperationResult(title, false, message, steps);
    }

    public static OperationResult error(String title, String message) {
        return new OperationResult(title, false, message, new ArrayList<String>());
    }

    public String getTitle() { return title; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public List<String> getSteps() { return steps; }
}
