package com.carmanagement.agentic;

/**
 * Strips chain-of-thought so {@code CLEANING_NOT_REQUIRED} quoted inside
 * {@code <think>} is not treated as the agent's verdict.
 */
public final class FeedbackVerdict {

    private FeedbackVerdict() {
    }

    public static String withoutThinking(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String stripped = text.replaceAll("(?is)<think>.*?</think>", "").trim();
        int close = stripped.toLowerCase().lastIndexOf("</think>");
        if (close >= 0) {
            stripped = stripped.substring(close + "</think>".length()).trim();
        }
        return stripped.replaceAll("(?is)</?think>", "").trim();
    }

    public static boolean required(String analysis, String notRequiredToken) {
        String text = withoutThinking(analysis);
        if (text.isEmpty()) {
            return false;
        }
        return !text.toUpperCase().contains(notRequiredToken.toUpperCase());
    }


    public static String extractDispositionAction(String... texts) {
        StringBuilder combined = new StringBuilder();
        for (String text : texts) {
            combined.append(' ').append(withoutThinking(text));
        }
        String upper = combined.toString().toUpperCase();
        java.util.regex.Matcher marker = java.util.regex.Pattern.compile("__(SCRAP|SELL|DONATE|KEEP)__").matcher(upper);
        if (marker.find()) {
            return marker.group(1);
        }
        String last = "";
        java.util.regex.Matcher word = java.util.regex.Pattern.compile("\\b(SCRAP|SELL|DONATE|KEEP)\\b").matcher(upper);
        while (word.find()) {
            last = word.group(1);
        }
        return last;
    }

    public static String dispositionActionOrScrap(String supervisorDecision, String dispositionAnalysis) {
        String extracted = extractDispositionAction(supervisorDecision, dispositionAnalysis);
        String analysis = withoutThinking(dispositionAnalysis).toUpperCase();
        if ((analysis.contains("WRECK") || analysis.contains("TOTAL") || analysis.contains("DESTROY")
                || analysis.contains("FRAME") || analysis.contains("AIRBAG")
                || analysis.contains("COMPROMISED") || analysis.contains("IN PIECES"))
                && !"KEEP".equals(extracted)) {
            return "SCRAP";
        }
        return extracted.isBlank() ? "SCRAP" : extracted;
    }

    public static boolean notRequired(String analysis, String notRequiredToken) {
        return !required(analysis, notRequiredToken);
    }
}
