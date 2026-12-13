package com.rabie.tv2.features.guide;

import java.text.Normalizer;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.sources.m3u.*;

/** Match presentation policy only. No player, portal, credentials or networking. */
public final class MatchPolicy153 {
    private MatchPolicy153() {}
    public static final TimeZone ALGIERS = TimeZone.getTimeZone("Africa/Algiers");
    public static final String[] LEAGUES = {"الدوري الإنجليزي الممتاز", "الدوري الإسباني", "الدوري الإيطالي", "الدوري الفرنسي", "دوري أبطال أوروبا"};
    public static String league365(int id) {
        switch(id) {case 7:return LEAGUES[0];case 11:return LEAGUES[1];case 17:return LEAGUES[2];case 35:return LEAGUES[3];case 572:return LEAGUES[4];default:return "";}
    }
    public static String leagueSportsDb(int id) {
        switch(id) {case 4328:return LEAGUES[0];case 4335:return LEAGUES[1];case 4332:return LEAGUES[2];case 4334:return LEAGUES[3];case 4480:return LEAGUES[4];default:return "";}
    }
    private static String format(Date date, String pattern) {
        SimpleDateFormat f=new SimpleDateFormat(pattern,Locale.US);f.setTimeZone(ALGIERS);return f.format(date);
    }
    public static String day(long millis) {return format(new Date(millis),"yyyy-MM-dd");}
    public static String previousDay(long millis) { Calendar c=Calendar.getInstance(ALGIERS,Locale.US);c.setTimeInMillis(millis);c.add(Calendar.DATE,-1);return day(c.getTimeInMillis()); }
    public static String requestDay(long millis) {return format(new Date(millis),"dd/MM/yyyy");}
    public static Date parseInstant(String raw) {
        if(raw==null || raw.trim().isEmpty())return null;
        String s=raw.trim().replaceFirst("Z$","+0000").replaceFirst("([+-]\\d{2}):(\\d{2})$","$1$2");
        // Providers occasionally return sub-second precision; seconds suffice for fixtures.
        s=s.replaceFirst("\\.\\d+(?=[+-]\\d{4}$)","");
        boolean zone=s.matches(".*[+-]\\d{4}$");
        for(String pattern: zone ? new String[]{"yyyy-MM-dd'T'HH:mm:ssZ","yyyy-MM-dd'T'HH:mmZ"}:new String[]{"yyyy-MM-dd'T'HH:mm:ss","yyyy-MM-dd HH:mm:ss"}) {
            SimpleDateFormat f=new SimpleDateFormat(pattern,Locale.US);f.setLenient(false);f.setTimeZone(TimeZone.getTimeZone("UTC"));
            ParsePosition p=new ParsePosition(0);Date d=f.parse(s,p);if(d!=null && p.getIndex()==s.length())return d;
        }
        return null;
    }
    public static boolean isToday(String timestamp,long now) {Date d=parseInstant(timestamp);return d!=null && day(d.getTime()).equals(day(now));}
    public static String time(String timestamp) {Date d=parseInstant(timestamp);return d==null ? "غير محدد":format(d,"HH:mm");}
    public static String sportsDbTimestamp(String timestamp,String date,String time) {
        if(timestamp!=null && !timestamp.trim().isEmpty())return timestamp;
        if(date==null || date.isEmpty() || time==null || time.isEmpty())return "";
        String t=time.trim();if(t.matches("\\d{2}:\\d{2}"))t+=":00";
        return date+"T"+t+"Z"; // SportsDB date/time fields are UTC.
    }
    public static String status(int group,String source) {
        String s=source==null?"":source.trim();String k=s.toLowerCase(Locale.ROOT);
        if(k.contains("postpon") || k.equals("post") || s.contains("مؤجل"))return "مؤجلة";
        if(k.contains("cancel") || k.equals("canc") || s.contains("ملغا"))return "ملغاة";
        if(k.contains("abandon") || s.contains("متوقف"))return "متوقفة";
        if(k.equals("ht") || k.contains("half time") || k.contains("halftime") || s.contains("استراحة") || s.contains("بين الشوطين"))return "استراحة";
        if(k.equals("1h") || k.contains("1st") || s.contains("الشوط الأول"))return "الشوط الأول";
        if(k.equals("2h") || k.contains("2nd") || s.contains("الشوط الثاني"))return "الشوط الثاني";
        if(k.equals("pen") || k.contains("penalt") || s.contains("ترجيح"))return "ركلات الترجيح";
        if(k.equals("aet") || k.contains("extra time"))return "وقت إضافي";
        if(group==3 || k.equals("live"))return "مباشرة";
        if(group==4 || k.equals("ft") || k.contains("ended") || k.contains("finished") || s.equals("انتهت"))return "انتهت";
        if(group==2 || k.equals("ns") || k.contains("not started") || k.contains("scheduled") || s.contains("لم تبدأ"))return "لم تبدأ";
        return hasArabic(s)?s:"الحالة غير متاحة";
    }
    private static final Map<String,String> TEAMS=new HashMap<>();
    private static void names(String arabic,String... aliases){for(String x:aliases)TEAMS.put(key(x),arabic);}
    private static String key(String s){return Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");}
    private static boolean hasArabic(String s){return s.matches(".*[\\u0621-\\u064A].*");}
    static {
        names("مانشستر سيتي","Manchester City","Man City");names("مانشستر يونايتد","Manchester United","Man Utd");names("أرسنال","Arsenal");names("تشيلسي","Chelsea");names("ليفربول","Liverpool");names("توتنهام","Tottenham","Tottenham Hotspur");names("نيوكاسل","Newcastle","Newcastle United");names("أستون فيلا","Aston Villa");names("برايتون","Brighton","Brighton & Hove Albion");names("إيفرتون","Everton");names("برينتفورد","Brentford");names("فولهام","Fulham");names("كريستال بالاس","Crystal Palace");names("بورنموث","Bournemouth","AFC Bournemouth");names("وست هام","West Ham","West Ham United");names("وولفرهامبتون","Wolves","Wolverhampton Wanderers");names("نوتنغهام فورست","Nottingham Forest");names("ليدز يونايتد","Leeds","Leeds United");names("بيرنلي","Burnley");names("سندرلاند","Sunderland");names("ليستر سيتي","Leicester City");names("ساوثهامبتون","Southampton");names("إيبسويتش تاون","Ipswich Town");
        names("ريال مدريد","Real Madrid");names("برشلونة","Barcelona","FC Barcelona");names("أتلتيكو مدريد","Atletico Madrid","Atletico de Madrid");names("أتلتيك بلباو","Athletic Club","Athletic Bilbao");names("ريال سوسيداد","Real Sociedad");names("ريال بيتيس","Real Betis");names("إشبيلية","Sevilla");names("فالنسيا","Valencia");names("فياريال","Villarreal");names("جيرونا","Girona");names("سيلتا فيغو","Celta Vigo","Celta");names("أوساسونا","Osasuna");names("رايو فاييكانو","Rayo Vallecano");names("خيتافي","Getafe");names("مايوركا","Mallorca");names("إسبانيول","Espanyol");names("ألافيس","Alaves","Deportivo Alaves");names("أوفييدو","Real Oviedo","Oviedo");names("ليفانتي","Levante");names("إلتشي","Elche");names("لاس بالماس","Las Palmas");names("ليغانيس","Leganes");names("بلد الوليد","Real Valladolid","Valladolid");
        names("إنتر ميلان","Inter","Inter Milan","Internazionale");names("ميلان","AC Milan","Milan");names("يوفنتوس","Juventus");names("نابولي","Napoli");names("روما","Roma","AS Roma");names("لاتسيو","Lazio");names("أتالانتا","Atalanta");names("فيورنتينا","Fiorentina");names("بولونيا","Bologna");names("تورينو","Torino");names("أودينيزي","Udinese");names("جنوى","Genoa");names("كالياري","Cagliari");names("ليتشي","Lecce");names("بارما","Parma");names("كومو","Como");names("ساسولو","Sassuolo");names("كريمونيزي","Cremonese");names("بيزا","Pisa");names("هيلاس فيرونا","Hellas Verona","Verona");names("مونزا","Monza");names("إمبولي","Empoli");names("فينيسيا","Venezia");
        names("باريس سان جيرمان","Paris Saint-Germain","Paris Saint Germain","PSG");names("مارسيليا","Marseille","Olympique Marseille");names("ليون","Lyon","Olympique Lyonnais");names("موناكو","Monaco","AS Monaco");names("ليل","Lille");names("نيس","Nice");names("رين","Rennes","Stade Rennais");names("لانس","Lens");names("ستراسبورغ","Strasbourg");names("بريست","Brest");names("تولوز","Toulouse");names("نانت","Nantes");names("أوكسير","Auxerre");names("أنجيه","Angers");names("لوهافر","Le Havre");names("لوريان","Lorient");names("ميتز","Metz");names("باريس إف سي","Paris FC");names("مونبلييه","Montpellier");names("ريمس","Reims");names("سانت إيتيان","Saint-Etienne","Saint Etienne");
        names("بايرن ميونخ","Bayern Munich","Bayern Munchen","Bayern München");names("بوروسيا دورتموند","Borussia Dortmund","Dortmund");names("باير ليفركوزن","Bayer Leverkusen","Leverkusen");names("بنفيكا","Benfica");names("بورتو","Porto","FC Porto");names("سبورتينغ لشبونة","Sporting CP","Sporting Lisbon");names("أياكس","Ajax");names("آيندهوفن","PSV","PSV Eindhoven");names("فينورد","Feyenoord");names("سلتيك","Celtic");names("غلطة سراي","Galatasaray");names("فنربخشة","Fenerbahce");names("كلوب بروج","Club Brugge");names("أولمبياكوس","Olympiacos","Olympiakos");names("آينتراخت فرانكفورت","Eintracht Frankfurt");names("لايبزيغ","RB Leipzig","Leipzig");names("سالزبورغ","Salzburg","Red Bull Salzburg");
    }
    /** Arabic from provider is preferred; dictionary handles known English fallback names. */
    public static String team(String source) {
        String s=source==null?"":source.trim();if(s.isEmpty())return "فريق غير محدد";
        if(hasArabic(s))return s;String known=TEAMS.get(key(s));
        // Never invent an identity for a team not covered by the dictionary.
        return known==null?s:known;
    }
}
