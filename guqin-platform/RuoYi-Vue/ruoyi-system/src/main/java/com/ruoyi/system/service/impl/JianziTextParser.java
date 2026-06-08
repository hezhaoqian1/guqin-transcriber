package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.ruoyi.system.domain.vo.GuqinRecognitionCharVo;
import com.ruoyi.system.domain.vo.GuqinRecognitionComponentVo;
import com.ruoyi.system.domain.vo.GuqinRecognitionPitchVo;

/**
 * 减字谱文本解析器
 * 从PDF提取的文本中通过正则匹配识别减字谱符号
 * 支持9种匹配模式，覆盖散音、按音、泛音及多种简写变体
 */
public class JianziTextParser
{
    // 右手指法
    private static final String RIGHT_HAND = "\u64d8|\u6258|\u62b9|\u6311|\u52fe|\u5254|\u6253|\u6458|\u5386|\u64ae|\u6eda|\u62c2|\u8f6e";
    // 左手指法
    private static final String LEFT_HAND = "\u5927|\u98df|\u4e2d|\u540d";
    // 弦序中文数字
    private static final String STRING_NUM = "\u4e00|\u4e8c|\u4e09|\u56db|\u4e94|\u516d|\u4e03";
    // 徽位中文数字 (longer strings first for correct matching)
    private static final String HUI_NUM = "\u5341\u4e09|\u5341\u4e8c|\u5341\u4e00|\u4e00|\u4e8c|\u4e09|\u56db|\u4e94|\u516d|\u4e03|\u516b|\u4e5d|\u5341";
    // 阿拉伯数字弦号
    private static final String ARABIC_STRING_NUM = "[1-7]";
    // 阿拉伯数字徽位
    private static final String ARABIC_HUI_NUM = "1[0-3]|[1-9]";

    // 中文数字→int映射
    private static final Map<String, Integer> CN_NUM_MAP = new HashMap<String, Integer>();
    static
    {
        CN_NUM_MAP.put("\u4e00", 1);
        CN_NUM_MAP.put("\u4e8c", 2);
        CN_NUM_MAP.put("\u4e09", 3);
        CN_NUM_MAP.put("\u56db", 4);
        CN_NUM_MAP.put("\u4e94", 5);
        CN_NUM_MAP.put("\u516d", 6);
        CN_NUM_MAP.put("\u4e03", 7);
        CN_NUM_MAP.put("\u516b", 8);
        CN_NUM_MAP.put("\u4e5d", 9);
        CN_NUM_MAP.put("\u5341", 10);
        CN_NUM_MAP.put("\u5341\u4e00", 11);
        CN_NUM_MAP.put("\u5341\u4e8c", 12);
        CN_NUM_MAP.put("\u5341\u4e09", 13);
    }

    // Unicode/特殊形式的减字谱字符映射 → 标准右手指法
    private static final Map<String, String> SPECIAL_CHAR_MAP = new HashMap<String, String>();
    static
    {
        // Common variant forms and Unicode CJK compatibility characters
        SPECIAL_CHAR_MAP.put("\uf9b2", "\u52fe");  // 勾 variant
        SPECIAL_CHAR_MAP.put("\u2f42", "\u5f13");  // ⽂ bow radical (sometimes used)
        // Simplified/traditional variants
        SPECIAL_CHAR_MAP.put("\u6316", "\u62b9");  // 挖 → 抹 (common OCR confusion)
        SPECIAL_CHAR_MAP.put("\u8ce3", "\u6311");  // variant
        // Additional jianzipu-specific characters that appear in some digital texts
        SPECIAL_CHAR_MAP.put("\u4e86", "\u6253");  // 了 used as shorthand for 打 in some scores
    }

    // 正调散音MIDI值 (弦1-7)
    private static final int[] OPEN_STRING_MIDI = { 0, 48, 50, 53, 55, 57, 60, 62 };

    // 按音徽位→半音数
    private static final Map<Integer, Integer> PRESSED_INTERVALS = new HashMap<Integer, Integer>();
    static
    {
        PRESSED_INTERVALS.put(1, 24);
        PRESSED_INTERVALS.put(2, 19);
        PRESSED_INTERVALS.put(3, 17);
        PRESSED_INTERVALS.put(4, 12);
        PRESSED_INTERVALS.put(5, 7);
        PRESSED_INTERVALS.put(6, 5);
        PRESSED_INTERVALS.put(7, 0);
        PRESSED_INTERVALS.put(8, 5);
        PRESSED_INTERVALS.put(9, 7);
        PRESSED_INTERVALS.put(10, 12);
        PRESSED_INTERVALS.put(11, 17);
        PRESSED_INTERVALS.put(12, 19);
        PRESSED_INTERVALS.put(13, 24);
    }

    // 泛音徽位→半音数
    private static final Map<Integer, Integer> HARMONIC_INTERVALS = new HashMap<Integer, Integer>();
    static
    {
        HARMONIC_INTERVALS.put(1, 36);
        HARMONIC_INTERVALS.put(2, 31);
        HARMONIC_INTERVALS.put(3, 28);
        HARMONIC_INTERVALS.put(4, 24);
        HARMONIC_INTERVALS.put(5, 19);
        HARMONIC_INTERVALS.put(6, 17);
        HARMONIC_INTERVALS.put(7, 12);
        HARMONIC_INTERVALS.put(8, 17);
        HARMONIC_INTERVALS.put(9, 19);
        HARMONIC_INTERVALS.put(10, 24);
        HARMONIC_INTERVALS.put(11, 28);
        HARMONIC_INTERVALS.put(12, 31);
        HARMONIC_INTERVALS.put(13, 36);
    }

    private static final String[] NOTE_NAMES = { "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B" };
    // 正调唱名映射 (F=1)
    private static final Map<Integer, String> SOLFEGE_MAP = new HashMap<Integer, String>();
    static
    {
        SOLFEGE_MAP.put(0, "5");
        SOLFEGE_MAP.put(1, "#5");
        SOLFEGE_MAP.put(2, "6");
        SOLFEGE_MAP.put(3, "b7");
        SOLFEGE_MAP.put(4, "7");
        SOLFEGE_MAP.put(5, "1");
        SOLFEGE_MAP.put(6, "#1");
        SOLFEGE_MAP.put(7, "2");
        SOLFEGE_MAP.put(8, "b3");
        SOLFEGE_MAP.put(9, "3");
        SOLFEGE_MAP.put(10, "4");
        SOLFEGE_MAP.put(11, "#4");
    }

    /**
     * 从文本中解析减字谱符号
     * 使用9种匹配模式覆盖各种记谱格式
     */
    public List<GuqinRecognitionCharVo> parse(String text)
    {
        List<GuqinRecognitionCharVo> results = new ArrayList<GuqinRecognitionCharVo>();
        if (text == null || text.trim().isEmpty())
        {
            return results;
        }

        // Pre-process: replace special/Unicode variant characters with standard forms
        String processedText = normalizeSpecialChars(text);

        // Track matched positions to avoid duplicates
        Set<String> matchedPositions = new HashSet<String>();

        long idCounter = 1;

        // ========== Pattern 1: 散音 — "散" + 右手指法 + 弦号(中文) ==========
        Pattern p1 = Pattern.compile("\u6563(" + RIGHT_HAND + ")(" + STRING_NUM + ")");
        Matcher m1 = p1.matcher(processedText);
        while (m1.find())
        {
            String posKey = m1.start() + ":" + m1.end();
            if (matchedPositions.contains(posKey)) continue;
            matchedPositions.add(posKey);
            String rightHand = m1.group(1);
            int stringNum = cnToInt(m1.group(2));
            results.add(buildChar(idCounter++, "\u6563" + rightHand + m1.group(2), rightHand, null, stringNum, null, "open", 0.88));
        }

        // ========== Pattern 2: 按音 — 左手指法 + 徽位 + "徽" + 右手指法 + 弦号(中文) ==========
        Pattern p2 = Pattern.compile("(" + LEFT_HAND + ")(" + HUI_NUM + ")\u5fbd(" + RIGHT_HAND + ")(" + STRING_NUM + ")");
        Matcher m2 = p2.matcher(processedText);
        while (m2.find())
        {
            String posKey = m2.start() + ":" + m2.end();
            if (matchedPositions.contains(posKey)) continue;
            matchedPositions.add(posKey);
            String leftHand = m2.group(1);
            int hui = cnToInt(m2.group(2));
            String rightHand = m2.group(3);
            int stringNum = cnToInt(m2.group(4));
            String charName = leftHand + m2.group(2) + "\u5fbd" + rightHand + m2.group(4);
            results.add(buildChar(idCounter++, charName, rightHand, leftHand, stringNum, hui, "pressed", 0.82));
        }

        // ========== Pattern 3: 泛音 — "泛" + 徽位 + "徽" + 右手指法 + 弦号(中文) ==========
        Pattern p3 = Pattern.compile("\u6cdb(" + HUI_NUM + ")\u5fbd(" + RIGHT_HAND + ")(" + STRING_NUM + ")");
        Matcher m3 = p3.matcher(processedText);
        while (m3.find())
        {
            String posKey = m3.start() + ":" + m3.end();
            if (matchedPositions.contains(posKey)) continue;
            matchedPositions.add(posKey);
            int hui = cnToInt(m3.group(1));
            String rightHand = m3.group(2);
            int stringNum = cnToInt(m3.group(3));
            String charName = "\u6cdb" + m3.group(1) + "\u5fbd" + rightHand + m3.group(3);
            results.add(buildChar(idCounter++, charName, rightHand, "\u6cdb", stringNum, hui, "harmonic", 0.84));
        }

        // ========== Pattern 4: 简写散音 — 右手指法 + 弦号(中文) (无左手指法/徽位) ==========
        Pattern p4 = Pattern.compile("(?<!\u6563)(?<![" + LEFT_HAND.replace("|", "") + "])(?<!\u6cdb.{0,4})(" + RIGHT_HAND + ")(" + STRING_NUM + ")(?!\u5fbd)");
        Matcher m4 = p4.matcher(processedText);
        while (m4.find())
        {
            String posKey = m4.start() + ":" + m4.end();
            if (matchedPositions.contains(posKey)) continue;
            // Check if this position is contained within a previously matched range
            if (isPositionCovered(matchedPositions, m4.start(), m4.end())) continue;
            matchedPositions.add(posKey);
            String rightHand = m4.group(1);
            int stringNum = cnToInt(m4.group(2));
            String charName = rightHand + m4.group(2);
            // Check for duplicates by char name
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().contains(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, rightHand, null, stringNum, null, "open", 0.75));
            }
        }

        // ========== Pattern 5: 阿拉伯数字弦号 — 右手指法 + 阿拉伯数字 (e.g. "勾4", "挑7") ==========
        Pattern p5 = Pattern.compile("(" + RIGHT_HAND + ")(" + ARABIC_STRING_NUM + ")");
        Matcher m5 = p5.matcher(processedText);
        while (m5.find())
        {
            String posKey = m5.start() + ":" + m5.end();
            if (matchedPositions.contains(posKey)) continue;
            matchedPositions.add(posKey);
            String rightHand = m5.group(1);
            int stringNum = Integer.parseInt(m5.group(2));
            String charName = rightHand + m5.group(2);
            // Check for duplicates
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, rightHand, null, stringNum, null, "open", 0.72));
            }
        }

        // ========== Pattern 6: 按音without 徽 suffix — 左手指法 + 徽位(中文) + 右手指法 + 弦号(中文) ==========
        // e.g. "大九勾三" (no 徽 character between hui number and right-hand technique)
        Pattern p6 = Pattern.compile("(" + LEFT_HAND + ")(" + HUI_NUM + ")(?!\u5fbd)(" + RIGHT_HAND + ")(" + STRING_NUM + ")");
        Matcher m6 = p6.matcher(processedText);
        while (m6.find())
        {
            String posKey = m6.start() + ":" + m6.end();
            if (matchedPositions.contains(posKey)) continue;
            if (isPositionCovered(matchedPositions, m6.start(), m6.end())) continue;
            matchedPositions.add(posKey);
            String leftHand = m6.group(1);
            int hui = cnToInt(m6.group(2));
            String rightHand = m6.group(3);
            int stringNum = cnToInt(m6.group(4));
            String charName = leftHand + m6.group(2) + rightHand + m6.group(4);
            // Check for duplicates (might already exist from pattern 2 with 徽)
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, rightHand, leftHand, stringNum, hui, "pressed", 0.76));
            }
        }

        // ========== Pattern 7: 泛音 without 徽 suffix — "泛" + 徽位(中文) + 右手指法 + 弦号(中文) ==========
        // e.g. "泛七勾一" (no 徽 character)
        Pattern p7 = Pattern.compile("\u6cdb(" + HUI_NUM + ")(?!\u5fbd)(" + RIGHT_HAND + ")(" + STRING_NUM + ")");
        Matcher m7 = p7.matcher(processedText);
        while (m7.find())
        {
            String posKey = m7.start() + ":" + m7.end();
            if (matchedPositions.contains(posKey)) continue;
            if (isPositionCovered(matchedPositions, m7.start(), m7.end())) continue;
            matchedPositions.add(posKey);
            int hui = cnToInt(m7.group(1));
            String rightHand = m7.group(2);
            int stringNum = cnToInt(m7.group(3));
            String charName = "\u6cdb" + m7.group(1) + rightHand + m7.group(3);
            // Check for duplicates (might already exist from pattern 3 with 徽)
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, rightHand, "\u6cdb", stringNum, hui, "harmonic", 0.78));
            }
        }

        // ========== Pattern 8: Single character technique + number — "散" + 弦号(中文/阿拉伯) ==========
        // e.g. "散一", "散3"
        Pattern p8cn = Pattern.compile("\u6563(" + STRING_NUM + ")");
        Matcher m8cn = p8cn.matcher(processedText);
        while (m8cn.find())
        {
            String posKey = m8cn.start() + ":" + m8cn.end();
            if (matchedPositions.contains(posKey)) continue;
            if (isPositionCovered(matchedPositions, m8cn.start(), m8cn.end())) continue;
            matchedPositions.add(posKey);
            int stringNum = cnToInt(m8cn.group(1));
            String charName = "\u6563" + m8cn.group(1);
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                // "散" alone means open string pluck, default to 托 (tuo) as right-hand technique
                results.add(buildChar(idCounter++, charName, "\u6258", null, stringNum, null, "open", 0.70));
            }
        }

        Pattern p8ar = Pattern.compile("\u6563(" + ARABIC_STRING_NUM + ")");
        Matcher m8ar = p8ar.matcher(processedText);
        while (m8ar.find())
        {
            String posKey = m8ar.start() + ":" + m8ar.end();
            if (matchedPositions.contains(posKey)) continue;
            if (isPositionCovered(matchedPositions, m8ar.start(), m8ar.end())) continue;
            matchedPositions.add(posKey);
            int stringNum = Integer.parseInt(m8ar.group(1));
            String charName = "\u6563" + m8ar.group(1);
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, "\u6258", null, stringNum, null, "open", 0.68));
            }
        }

        // ========== Pattern 9: 按音 with Arabic numbers — 左手指法 + 阿拉伯徽位 + "徽" + 右手指法 + 阿拉伯弦号 ==========
        // e.g. "大9徽勾3", "食10徽挑5"
        Pattern p9 = Pattern.compile("(" + LEFT_HAND + ")(" + ARABIC_HUI_NUM + ")\u5fbd(" + RIGHT_HAND + ")(" + ARABIC_STRING_NUM + ")");
        Matcher m9 = p9.matcher(processedText);
        while (m9.find())
        {
            String posKey = m9.start() + ":" + m9.end();
            if (matchedPositions.contains(posKey)) continue;
            matchedPositions.add(posKey);
            String leftHand = m9.group(1);
            int hui = Integer.parseInt(m9.group(2));
            String rightHand = m9.group(3);
            int stringNum = Integer.parseInt(m9.group(4));
            if (hui < 1 || hui > 13 || stringNum < 1 || stringNum > 7) continue;
            String charName = leftHand + m9.group(2) + "\u5fbd" + rightHand + m9.group(4);
            boolean duplicate = false;
            for (GuqinRecognitionCharVo existing : results)
            {
                if (existing.getChar().equals(charName))
                {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate)
            {
                results.add(buildChar(idCounter++, charName, rightHand, leftHand, stringNum, hui, "pressed", 0.74));
            }
        }

        return results;
    }

    /**
     * Pre-process text by replacing known Unicode/special variant characters
     * with their standard jianzipu equivalents.
     */
    private String normalizeSpecialChars(String text)
    {
        String result = text;
        for (Map.Entry<String, String> entry : SPECIAL_CHAR_MAP.entrySet())
        {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        return result;
    }

    /**
     * Check if a match position is already covered by a previously matched range.
     * This prevents sub-matches from being counted when they fall inside a larger match.
     */
    private boolean isPositionCovered(Set<String> matchedPositions, int start, int end)
    {
        for (String pos : matchedPositions)
        {
            String[] parts = pos.split(":");
            int existingStart = Integer.parseInt(parts[0]);
            int existingEnd = Integer.parseInt(parts[1]);
            // If the new match is contained within or overlaps with an existing match
            if (start >= existingStart && start < existingEnd)
            {
                return true;
            }
            if (end > existingStart && end <= existingEnd)
            {
                return true;
            }
        }
        return false;
    }

    private GuqinRecognitionCharVo buildChar(Long id, String charName, String rightHand, String leftHand,
            Integer stringNum, Integer hui, String type, double confidence)
    {
        GuqinRecognitionComponentVo components = new GuqinRecognitionComponentVo();
        components.setRightHand(rightHand);
        components.setLeftHand(leftHand);
        components.setString(stringNum);
        components.setHui(hui);
        components.setFen(0);
        components.setType(type);

        int midi = calculateMidi(stringNum, hui, type);

        GuqinRecognitionPitchVo pitch = new GuqinRecognitionPitchVo();
        pitch.setSolfege(midiToSolfege(midi));
        pitch.setNoteName(midiToNoteName(midi));
        pitch.setMidi(midi);

        GuqinRecognitionCharVo item = new GuqinRecognitionCharVo();
        item.setId(id);
        item.setChar(charName);
        item.setComponents(components);
        item.setPitch(pitch);
        item.setConfidence(confidence);
        return item;
    }

    private int calculateMidi(int stringNum, Integer hui, String type)
    {
        if (stringNum < 1 || stringNum > 7)
        {
            return 60;
        }
        int baseMidi = OPEN_STRING_MIDI[stringNum];

        if ("open".equals(type) || hui == null)
        {
            return baseMidi;
        }

        Map<Integer, Integer> intervals = "harmonic".equals(type) ? HARMONIC_INTERVALS : PRESSED_INTERVALS;
        Integer interval = intervals.get(hui);
        if (interval == null)
        {
            return baseMidi;
        }
        return baseMidi + interval;
    }

    private String midiToNoteName(int midi)
    {
        int octave = midi / 12 - 1;
        int noteIndex = midi % 12;
        if (noteIndex < 0 || noteIndex >= NOTE_NAMES.length)
        {
            return "C4";
        }
        return NOTE_NAMES[noteIndex] + octave;
    }

    private String midiToSolfege(int midi)
    {
        int noteIndex = midi % 12;
        String s = SOLFEGE_MAP.get(noteIndex);
        return s != null ? s : "?";
    }

    private int cnToInt(String cn)
    {
        Integer val = CN_NUM_MAP.get(cn);
        return val != null ? val : 1;
    }
}
