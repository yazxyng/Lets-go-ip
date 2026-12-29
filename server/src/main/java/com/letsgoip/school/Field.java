package com.letsgoip.school;

import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Getter;

/**
 * 학생이 고르는 관심 분야. 학과 이름에 들어 있는 말로 나눈다.
 * 한 학과가 여러 분야에 들어갈 수 있다. 예: 카페경영과는 조리이면서 경영·금융이다.
 */
public enum Field {
    FOOD("식품가공", "식품|식의약|제과|제빵|베이커리|디저트|파티시에|발효|미트|푸드(산업|테크)|K-FOOD"),
    CONSTRUCTION("건설", "건축|건설|토목|공간|지형|인테리어|리모델링|도시(?!농업)|하우징|스마트시티"),
    HEALTH("보건·복지", "간호|보건|의료(?!미용)|메디컬|보육|유아|건강|헬스|라이프케어|(?<!동물)복지|웰빙과"),
    CRAFT("공예", "공예|도예|주얼리|목공|(?<!라)우드|세라믹|조형"),
    ELECTRICITY("전기·전자", "전기|전자|전력|반도체|배터리|이차전지|태양전지|에너지|그리드|계전|전동|메카트로닉스"),
    COOKING("조리", "조리|제과|제빵|베이커리|디저트|카페(?!플랫폼)|커피|외식|푸드|FOOD|식음료|파티시에"),
    CHEMISTRY("화학공업", "화학|화공|바이오(?!팜)|제약|의약|케미컬|나노|플랜트|수소|한방생명|화장품|코스메틱|공정(운전|설비)"),
    AGRICULTURE("농림", "농업|농생명|농산업|원예|동물|펫|말산업|축산|조경|산림|임산|식물|종자|스마트팜|바이오팜|팜모빌리티"
            + "|화훼|플라워|가드닝|정원|자영|곤충|작물|과수|채소|생물자원|그린자원"),
    SAFETY("환경·안전", "(?<!친)환경|안전|소방|경찰|부사관|국방|군사|방산|에코"),
    PRINTING("인쇄·출판", "인쇄|출판|그래픽|일러스트"),
    FISHERY("수산해양", "(?<!특)수산|양식|해양|어선|아쿠아"),
    SHIP("선박", "조선|선박|항해|어선|해양산업운항|스마트운항|^기관과|해군"),
    FASHION("섬유·의류", "섬유|패션|의상|의류"),
    DESIGN("디자인", "디자인|시각|그래픽|비주얼|3D모델링"),
    CONTENTS("문화콘텐츠", "영상|영화|방송|미디어|콘텐츠|컨텐츠|웹툰|만화|애니메이션|크리에이터|캐릭터|사운드|유튜브|게임"
            + "|음악|뮤직|공연|연기|뮤지컬|연예|엔터테인먼트|무용"),
    BEAUTY("미용", "^(?!.*(반려동물|펫)).*(미용|뷰티|헤어|메이크업|화장품|코스메틱)"),
    TOURISM("관광", "관광|호텔|레저|스포츠(?!게임)|체육|골프|컨벤션|MICE|항공(서비스|경영서비스)"),
    BUSINESS("경영·금융", "경영|회계|금융|세무|비즈니스|비즈과|사무|행정|무역|마케팅|유통|물류|창업|커머스|쇼핑|통상|관세"
            + "|스타트업|자산|재무|핀테크|상업|스토어|플랫폼|매니지먼트"),
    MACHINE("기계", "기계|자동차|모빌리티|금형|용접|설비|팩토리|자동화|메카|제어|모터스|엔진(?!터|니어)|승강기|^오토|냉동공조"
            + "|설계가공|제품설계|융합설계|^EV|로봇|로보|드론|항공(?!서비스|경영|비즈니스|호텔|물류|영상)|철도(차량|운전)"),
    MATERIAL("재료", "신소재|소재|재료|금속|제철|철강|금형|용접|세라믹|나노"),
    SOFTWARE("정보·통신", "소프트웨어|SW|프로그래밍|컴퓨터(?!응용|디자인)|인공지능(?!자동|전기|전자|반도체)|^AI(융합|컴퓨터)과"
            + "|보안|보호|해킹|데이터|게임(?!.*디자인)|코딩|네트워크|사물인터넷|IoT과|통신|정보처리|웹크리에이터|소셜미디어개발"
            + "|IT(과|융합컴퓨터|융합정보)"),
    ETC("기타", null); // 다른 분야에 들어가지 않는 학과

    @Getter
    private final String label;
    private final Pattern pattern;

    Field(String label, String words) {
        this.label = label;
        this.pattern = words == null ? null : Pattern.compile(words);
    }

    public boolean matches(String department) {
        if (this == ETC) {
            return Arrays.stream(values()).noneMatch(field -> field != ETC && field.matches(department));
        }
        return lastEnd(department) >= 0;
    }

    /**
     * 학과를 대표하는 분야 하나. 학과 이름은 뒤에 오는 말이 중심이라, 가장 뒤에서 찾은 분야를 고른다.
     * 같은 자리면 아래에 적힌 분야를 고른다. 예: 그래픽과는 인쇄·출판이 아니라 디자인이다.
     * 예: 뉴미디어소프트웨어과는 문화콘텐츠가 아니라 정보·통신이다.
     */
    public static Field mainOf(String department) {
        return Arrays.stream(values())
                .filter(field -> field != ETC && field.matches(department))
                .max(Comparator.<Field>comparingInt(field -> field.lastEnd(department)).thenComparing(field -> field))
                .orElse(ETC);
    }

    /** 이 분야의 말이 학과 이름에서 마지막으로 끝나는 자리. 없으면 -1 */
    private int lastEnd(String department) {
        Matcher matcher = pattern.matcher(department.replace(" ", ""));
        int end = -1;
        while (matcher.find()) {
            end = matcher.end();
        }
        return end;
    }
}
