package com.ps13.occasion.common;

import com.ps13.occasion.occasion.LanguageCode;
import com.ps13.occasion.occasion.OccasionType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component("langHelper")
public class MessageLocalizationHelper {

    public Map<String, String> getLabels(LanguageCode language, OccasionType type) {
        if (language == LanguageCode.HI) {
            return Map.of(
                    "badge", type == OccasionType.ANNIVERSARY ? "वर्षगांठ की शुभकामनाएँ" : "जन्मदिन की शुभकामनाएँ",
                    "greetingPrefix", type == OccasionType.ANNIVERSARY ? "शुभ वर्षगांठ" : "जन्मदिन मुबारक",
                    "forLabel", "प्रिय",
                    "fromLabel", "सप्रेम भेंट",
                    "galleryTitle", "यादगार पल",
                    "messageTitle", "आपके लिए एक खास संदेश",
                    "shareLabel", "इस पेज को शेयर करें",
                    "madeWith", "विशेष रूप से तैयार किया गया"
            );
        }
        if (language == LanguageCode.HINGLISH) {
            return Map.of(
                    "badge", type == OccasionType.ANNIVERSARY ? "Happy Anniversary Celebration" : "Happy Birthday Celebration",
                    "greetingPrefix", type == OccasionType.ANNIVERSARY ? "Happy Anniversary" : "Janamdin Mubarak",
                    "forLabel", "Dil Se For",
                    "fromLabel", "Pyar Se",
                    "galleryTitle", "Yaadgaar Moments",
                    "messageTitle", "Aapke Liye Ek Khaas Message",
                    "shareLabel", "Is Page Ko Share Karein",
                    "madeWith", "Pyar Se Banaya Gaya"
            );
        }
        return Map.of(
                "badge", type == OccasionType.ANNIVERSARY ? "Happy Anniversary" : "Happy Birthday",
                "greetingPrefix", type == OccasionType.ANNIVERSARY ? "Happy Anniversary" : "Happy Birthday",
                "forLabel", "Dedicated To",
                "fromLabel", "With Love From",
                "galleryTitle", "Cherished Memories",
                "messageTitle", "A Special Message For You",
                "shareLabel", "Share This Page",
                "madeWith", "Crafted With Care"
        );
    }
}
