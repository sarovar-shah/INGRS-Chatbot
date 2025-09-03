import java.util.*;
import java.util.regex.*;

public class Parser {
    private final List<String> STATES = Arrays.asList(
            "punjab","haryana","rajasthan","uttar pradesh","bihar","maharashtra","gujarat","delhi"
    );

    private final Map<String, List<String>> BLOCKS_BY_STATE = new HashMap<>();
    private final List<String> allBlocks = new ArrayList<>();
    private final Map<String, String> blockToState = new HashMap<>();
    private final Map<String, String> statusSynonyms = new HashMap<>();

    public Parser() {
        // populate blocks (add more if required)
        BLOCKS_BY_STATE.put("punjab", Arrays.asList("patiala","ludhiana","amritsar"));
        BLOCKS_BY_STATE.put("haryana", Arrays.asList("hisar","gurugram","rohtak"));
        BLOCKS_BY_STATE.put("rajasthan", Arrays.asList("jaipur","jodhpur","bikaner"));
        BLOCKS_BY_STATE.put("uttar pradesh", Arrays.asList("kanpur nagar","agra","lucknow"));
        BLOCKS_BY_STATE.put("bihar", Arrays.asList("patna","gaya","darbhanga"));
        BLOCKS_BY_STATE.put("maharashtra", Arrays.asList("pune","nagpur","nashik"));
        BLOCKS_BY_STATE.put("gujarat", Arrays.asList("ahmedabad","surat","rajkot"));
        BLOCKS_BY_STATE.put("delhi", Arrays.asList("north","south","east","west"));

        // flatten block lists and map to state
        for (Map.Entry<String, List<String>> e : BLOCKS_BY_STATE.entrySet()) {
            String state = e.getKey();
            for (String b : e.getValue()) {
                String low = b.toLowerCase(Locale.ROOT);
                allBlocks.add(low);
                blockToState.put(low, state);
            }
        }

        // sort by length desc so multi-word/long names match first
        allBlocks.sort((a,b)->Integer.compare(b.length(), a.length()));

        // status synonyms -> canonical
        statusSynonyms.put("safe","safe");
        statusSynonyms.put("ok","safe");
        statusSynonyms.put("critical","critical");
        statusSynonyms.put("semi-critical","semi-critical");
        statusSynonyms.put("semicritical","semi-critical");
        statusSynonyms.put("over-exploited","over-exploited");
        statusSynonyms.put("over exploited","over-exploited");
        statusSynonyms.put("overexploited","over-exploited");
        statusSynonyms.put("over","over-exploited");
        statusSynonyms.put("unsafe","unsafe");
        statusSynonyms.put("depleted","over-exploited");
        statusSynonyms.put("dry","over-exploited");
    }

    /**
     * Parse free-text query and return params map.
     * Keys: state, block, year, year_from, year_to, status
     */
    public Map<String, String> parse(String input) {
        Map<String, String> params = new LinkedHashMap<>();
        if (input == null) return params;

        String q = input.toLowerCase(Locale.ROOT).trim();
        // normalize punctuation and hyphens -> spaces
        q = q.replaceAll("[,;:\\.\\(\\)\\?\\!\"']", " ");
        q = q.replaceAll("[\\-_/]", " ");
        q = q.replaceAll("\\s+", " ").trim();

        // 1) year detection (single or multiple)
        Pattern yearPat = Pattern.compile("\\b(19|20)\\d{2}\\b");
        Matcher ym = yearPat.matcher(q);
        List<Integer> years = new ArrayList<>();
        while (ym.find()) {
            try {
                years.add(Integer.parseInt(ym.group()));
            } catch (NumberFormatException ignore) {}
        }
        if (years.size() == 1) {
            params.put("year", String.valueOf(years.get(0)));
        } else if (years.size() >= 2) {
            params.put("year_from", String.valueOf(Collections.min(years)));
            params.put("year_to", String.valueOf(Collections.max(years)));
        } else {
            // "last N years"
            Pattern lastN = Pattern.compile("last\\s+(\\d+)\\s+years?");
            Matcher lm = lastN.matcher(q);
            if (lm.find()) {
                try {
                    int n = Integer.parseInt(lm.group(1));
                    int thisYear = Calendar.getInstance().get(Calendar.YEAR);
                    params.put("year_from", String.valueOf(thisYear - n + 1));
                    params.put("year_to", String.valueOf(thisYear));
                } catch (NumberFormatException ignore) {}
            }
        }

        // 2) status detection (synonyms using word boundaries)
        for (String syn : statusSynonyms.keySet()) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(syn) + "\\b");
            if (p.matcher(q).find()) {
                params.put("status", statusSynonyms.get(syn));
                break;
            }
        }

        // 3) state detection
        for (String s : STATES) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(s) + "\\b");
            if (p.matcher(q).find()) {
                params.put("state", s);
                break;
            }
        }

        // 4) block detection (longest-first)
        for (String b : allBlocks) {
            Pattern p = Pattern.compile("\\b" + Pattern.quote(b) + "\\b");
            if (p.matcher(q).find()) {
                params.put("block", b);
                // infer state from block if state not found
                if (!params.containsKey("state")) {
                    String inferred = blockToState.get(b);
                    if (inferred != null) params.put("state", inferred);
                }
                break;
            }
        }

        return params;
    }
}
