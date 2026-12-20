package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class M3uEpisodeClassifier191Test {
    private val classifier = M3uEpisodeClassifier191

    @Test fun recognizesSeasonEpisodeNotation() {
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("The Show", 2), classifier.classify("The Show S02E07", "Series"))
    }

    @Test fun recognizesCompactNotation() {
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("The Show", 3), classifier.classify("The Show 3x08", "Series"))
    }

    @Test fun recognizesArabicSeasonAndEpisodeNotation() {
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("المسلسل", 4), classifier.classify("المسلسل الموسم 4", "عام"))
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("المسلسل", 6), classifier.classify("المسلسل الحلقة 6", "عام"))
    }

    @Test fun episodeWordDefaultsToSeasonOne() {
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("The Show", 1), classifier.classify("The Show Episode 12", "Series"))
    }

    @Test fun trimsLegacySeparatorsAndFallsBackToGroup() {
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("The Show", 1), classifier.classify("The Show_- S01E01", "Series"))
        assertEquals(M3uEpisodeClassifier191.EpisodeIdentity("Series", 2), classifier.classify("S02E01", "Series"))
    }

    @Test fun nonEpisodeTitlesAreNotClassified() {
        assertNull(classifier.classify("The Show - Special", "Series"))
        assertNull(classifier.classify(null, "Series"))
    }
}
