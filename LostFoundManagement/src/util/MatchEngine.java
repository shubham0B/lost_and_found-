package util;

import dao.ItemDAO;
import model.Item;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rule-based Automatic Matching Engine to suggest possible matches
 * between reported LOST items and reported FOUND items.
 */
public class MatchEngine {

    public static class MatchResult implements Comparable<MatchResult> {
        private final Item item;
        private final int score;
        private final String reason;

        public MatchResult(Item item, int score, String reason) {
            this.item = item;
            this.score = score;
            this.reason = reason;
        }

        public Item getItem() { return item; }
        public int getScore() { return score; }
        public String getReason() { return reason; }

        @Override
        public int compareTo(MatchResult o) {
            return Integer.compare(o.score, this.score); // Highest score first
        }
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "a", "an", "and", "or", "in", "on", "at", "to", "for", "of", "with",
            "my", "lost", "found", "item", "color", "please", "help", "near"
    ));

    /**
     * Finds potential matches for a given item among items of the opposite type.
     */
    public static List<MatchResult> findMatches(Item targetItem) {
        List<MatchResult> results = new ArrayList<>();
        if (targetItem == null) return results;

        String targetOppositeType = targetItem.isLost() ? "FOUND" : "LOST";
        ItemDAO itemDAO = new ItemDAO();

        try {
            // Retrieve all available / approved items of the opposite type
            List<Item> candidates = itemDAO.searchItems(null, null, null, targetOppositeType, null, "AVAILABLE");

            for (Item candidate : candidates) {
                int score = 0;
                List<String> reasons = new ArrayList<>();

                // 1. Category Match (40 pts)
                if (targetItem.getCategory() != null && targetItem.getCategory().equalsIgnoreCase(candidate.getCategory())) {
                    score += 40;
                    reasons.add("Category Match (" + targetItem.getCategory() + ")");
                }

                // 2. Name & Description Keyword Overlap (Up to 35 pts)
                Set<String> targetTokens = tokenize(targetItem.getItemName() + " " + targetItem.getDescription());
                Set<String> candidateTokens = tokenize(candidate.getItemName() + " " + candidate.getDescription());

                Set<String> overlap = new HashSet<>(targetTokens);
                overlap.retainAll(candidateTokens);

                if (!overlap.isEmpty()) {
                    int overlapPoints = Math.min(35, overlap.size() * 12);
                    score += overlapPoints;
                    reasons.add("Matching keywords: " + String.join(", ", overlap));
                }

                // 3. Location Similarity (Up to 15 pts)
                Set<String> targetLoc = tokenize(targetItem.getLocation());
                Set<String> candLoc = tokenize(candidate.getLocation());
                Set<String> locOverlap = new HashSet<>(targetLoc);
                locOverlap.retainAll(candLoc);

                if (!locOverlap.isEmpty()) {
                    score += 15;
                    reasons.add("Similar Location: " + String.join(", ", locOverlap));
                }

                // 4. Date Proximity (Up to 10 pts)
                if (targetItem.getItemDate() != null && candidate.getItemDate() != null) {
                    LocalDate d1 = targetItem.getItemDate().toLocalDate();
                    LocalDate d2 = candidate.getItemDate().toLocalDate();
                    long daysBetween = Math.abs(ChronoUnit.DAYS.between(d1, d2));

                    if (daysBetween <= 2) {
                        score += 10;
                        reasons.add("Date within 2 days (" + daysBetween + " days apart)");
                    } else if (daysBetween <= 7) {
                        score += 5;
                        reasons.add("Date within 1 week");
                    }
                }

                // Cap maximum score at 100%
                int finalScore = Math.min(100, score);

                // Threshold of 30% for inclusion as a suggested match
                if (finalScore >= 30) {
                    String reasonStr = String.join(" • ", reasons);
                    results.add(new MatchResult(candidate, finalScore, reasonStr));
                }
            }

            Collections.sort(results);

        } catch (SQLException e) {
            System.err.println("[MatchEngine] Error running match query: " + e.getMessage());
        }

        return results;
    }

    private static Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null) return tokens;

        String[] words = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
        for (String w : words) {
            if (w.length() >= 3 && !STOP_WORDS.contains(w)) {
                tokens.add(w);
            }
        }
        return tokens;
    }
}
