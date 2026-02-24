package com.health.health.common.constants;

/**
 * 应用常量定义
 */
public class Constants {

    /**
     * HTTP Headers
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USERNAME_HEADER = "X-Username";

    /**
     * JWT Claims
     */
    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_USERNAME = "username";

    /**
     * Token Types
     */
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    /**
     * User Status
     */
    public static final Integer USER_STATUS_ACTIVE = 1;
    public static final Integer USER_STATUS_INACTIVE = 0;
    public static final Integer USER_STATUS_LOCKED = -1;

    /**
     * Health Record Data Types
     */
    public static final String DATA_TYPE_VITAL_SIGNS = "vital_signs";
    public static final String DATA_TYPE_SYMPTOMS = "symptoms";
    public static final String DATA_TYPE_LAB_RESULTS = "lab_results";
    public static final String DATA_TYPE_MEDICATION = "medication";

    /**
     * Health Record Sources
     */
    public static final String SOURCE_MANUAL = "manual";
    public static final String SOURCE_AI_COLLECTED = "ai_collected";
    public static final String SOURCE_DEVICE = "device";

    /**
     * Questionnaire Status
     */
    public static final String QUESTIONNAIRE_STATUS_PENDING = "pending";
    public static final String QUESTIONNAIRE_STATUS_IN_PROGRESS = "in_progress";
    public static final String QUESTIONNAIRE_STATUS_COMPLETED = "completed";

    /**
     * AI Analysis Types
     */
    public static final String ANALYSIS_TYPE_RISK_ASSESSMENT = "risk_assessment";
    public static final String ANALYSIS_TYPE_DIAGNOSIS_SUGGESTION = "diagnosis_suggestion";
    public static final String ANALYSIS_TYPE_QUESTIONNAIRE = "questionnaire_analysis";
    public static final String ANALYSIS_TYPE_HEALTH_ADVICE = "health_advice";

    /**
     * Disease Categories
     */
    public static final String DISEASE_CATEGORY_CHRONIC = "chronic";
    public static final String DISEASE_CATEGORY_INFECTIOUS = "infectious";
    public static final String DISEASE_CATEGORY_GENETIC = "genetic";
    public static final String DISEASE_CATEGORY_RESPIRATORY = "respiratory";
    public static final String DISEASE_CATEGORY_CARDIOVASCULAR = "cardiovascular";

    /**
     * Pagination Defaults
     */
    public static final Integer DEFAULT_PAGE = 1;
    public static final Integer DEFAULT_SIZE = 10;
    public static final Integer MAX_SIZE = 100;

    /**
     * DateTime Format
     */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * Locale
     */
    public static final String LOCALE_ZH_CN = "zh-CN";
    public static final String LOCALE_EN_US = "en-US";

    private Constants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
