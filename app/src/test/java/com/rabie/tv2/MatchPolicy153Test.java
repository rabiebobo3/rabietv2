package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.features.guide.MatchPolicy153;
public class MatchPolicy153Test {
 @Test public void onlyFive365Leagues(){int[] ids={7,11,17,35,572};for(int i=0;i<ids.length;i++)assertEquals(MatchPolicy153.LEAGUES[i],MatchPolicy153.league365(ids[i]));}
 @Test public void rejectsSameNamedForeignLeagues(){for(int id:new int[]{560,42,25,623,627,12,-1})assertEquals("",MatchPolicy153.league365(id));}
 @Test public void onlyFiveFallbackLeagues(){int[] ids={4328,4335,4332,4334,4480};for(int i=0;i<ids.length;i++)assertEquals(MatchPolicy153.LEAGUES[i],MatchPolicy153.leagueSportsDb(ids[i]));assertEquals("",MatchPolicy153.leagueSportsDb(4331));}
 @Test public void convertsUtcToAlgeria(){assertEquals("21:00",MatchPolicy153.time("2026-09-12T20:00:00Z"));}
 @Test public void neverDoubleAddsAnOffset(){assertEquals("21:00",MatchPolicy153.time("2026-09-12T21:00:00+01:00"));assertEquals("21:00",MatchPolicy153.time("2026-09-12T23:00:00+03:00"));}
 @Test public void handlesFractionalAndCompactOffsets(){assertEquals("21:00",MatchPolicy153.time("2026-09-12T20:00:00.123Z"));assertEquals("21:00",MatchPolicy153.time("2026-09-12T21:00:00+0100"));}
 @Test public void localMidnightRollsDate(){long now=MatchPolicy153.parseInstant("2026-09-12T23:30:00Z").getTime();assertEquals("2026-09-13",MatchPolicy153.day(now));assertTrue(MatchPolicy153.isToday("2026-09-12T23:10:00Z",now));assertFalse(MatchPolicy153.isToday("2026-09-12T22:59:00Z",now));assertEquals("2026-09-12",MatchPolicy153.previousDay(now));}
 @Test public void formatsDayForDateSpecificRequest(){assertEquals("13/09/2026",MatchPolicy153.requestDay(MatchPolicy153.parseInstant("2026-09-12T23:30:00Z").getTime()));}
 @Test public void utcFallbackTimestamp(){assertEquals("2026-09-12T20:00:00Z",MatchPolicy153.sportsDbTimestamp("","2026-09-12","20:00"));assertEquals("21:00",MatchPolicy153.time(MatchPolicy153.sportsDbTimestamp("","2026-09-12","20:00:00")));}
 @Test public void invalidDatesDoNotMasqueradeAsToday(){for(String s:new String[]{"","garbage","2026-02-30T20:00:00Z","2026-09-12T25:00:00Z","2026-09-12T20:00:00Zjunk"})assertNull(s,MatchPolicy153.parseInstant(s));}
 @Test public void knownNamesAreArabic(){assertEquals("ريال مدريد",MatchPolicy153.team("Real Madrid"));assertEquals("برينتفورد",MatchPolicy153.team("Brentford"));assertEquals("فيورنتينا",MatchPolicy153.team("Fiorentina"));assertEquals("باريس سان جيرمان",MatchPolicy153.team("Paris Saint-Germain"));}
 @Test public void arabicProviderNamesArePreserved(){assertEquals("إيفرتون",MatchPolicy153.team("إيفرتون"));assertEquals("Example Unknown Club",MatchPolicy153.team("Example Unknown Club"));}
 @Test public void cancellationIsNotFinished(){assertEquals("مؤجلة",MatchPolicy153.status(4,"Postponed"));assertEquals("ملغاة",MatchPolicy153.status(4,"Cancelled"));assertEquals("مؤجلة",MatchPolicy153.status(4,"مؤجلة"));}
 @Test public void statusesAreArabic(){assertEquals("لم تبدأ",MatchPolicy153.status(2,"Scheduled"));assertEquals("مباشرة",MatchPolicy153.status(3,"Live"));assertEquals("استراحة",MatchPolicy153.status(3,"Half Time"));assertEquals("انتهت",MatchPolicy153.status(4,"Ended"));assertEquals("الحالة غير متاحة",MatchPolicy153.status(0,"nonsense"));}
}
