from pathlib import Path
r=Path('/home/user/rebuild184/source');tests=r/'app/src/test/java/com/rabie/tv2'
p=tests/'StalkerSessionCoordinatorTest.kt';s=p.read_text().replace('assertEquals(5000, p.requests.single().timeout)','assertEquals(15000, p.requests.single().timeout)').replace('assertEquals(300000, p.requests.last().timeout)','assertEquals(15000, p.requests.last().timeout)');a=s.index('    @Test fun profileFailureTriesThreePathsThenStillLoadsSettings()');b=s.index('    @Test fun settingsSuccessAndFailureBothCompleteOriginalContext()',a);s=s[:a]+'''    @Test fun profileFailureRetriesSameEndpointThenFailsWithoutFalseCompletion() {
        val p = Port(); p.coordinator().profile("h", "m", 0)
        p.requests.last().failure(); p.retry(); p.requests.last().failure()
        assertEquals(listOf("h/server/load.php", "h/server/load.php"), p.requests.map { it.url.substringBefore('?') })
        assertEquals(1, p.failures); assertTrue(p.completed.isEmpty())
    }
    @Test fun successfulProfileLoadsAccountInfoOnSameEndpoint() {
        val p = Port(); p.coordinator().profile("h", "m", 0); p.requests.last().success("ignored")
        assertTrue(p.requests.last().url.contains("type=account_info&action=get_main_info"))
    }
'''+s[b:];p.write_text(s)
p=tests/'StalkerPageRepositoryTest.kt';s=p.read_text().replace('fun urlKeepsRawCategoryAndRequestedPage()', 'fun urlEncodesCategoryAndKeepsRequestedPage()').replace('&action=get_ordered_list&genre=a:b&p=7','&action=get_ordered_list&category=a%3Ab&genre=a%3Ab&p=7');p.write_text(s)
p=r/'domain/src/test/kotlin/com/rabie/tv2/StalkerRequestCandidatesTest.kt';s=p.read_text().replace('legacy.stalkerBasePath = base','legacy.stalkerBasePath = base.trimEnd(\'/\')').replace('fun treeKeepsLegacyBaseConcatenation()','fun treeNormalizesTrailingSlashWithoutChangingCandidates()').replace('fun episodeBaseAndColonPositionAreNotNormalized()','fun episodeNormalizesBaseButPreservesColonPosition()');i=s.rfind('\n}');s=s[:i]+'''
    @Test fun selectedPortalEndpointIsNotTreatedAsDirectory() {
        val candidates = StalkerRequestCandidates { it }
        assertTrue(candidates.seriesTree("https://host/portal.php", "42").all { it.startsWith("https://host/portal.php?") })
        assertTrue(candidates.episodes("https://host/portal.php", "42", "2").all { it.startsWith("https://host/portal.php?") })
    }
'''+s[i:];p.write_text(s)
p=r/'domain/src/test/kotlin/com/rabie/tv2/domain/sources/StalkerSessionValidityTest.kt';s=p.read_text().replace('listOf(5000,300000,300000)','listOf(15000,15000,15000)').replace('f.urls[2].contains("action=get_settings")','f.urls[2].contains("type=account_info&action=get_main_info")');p.write_text(s)
p=tests/'SmartCacheRepositoryTest.kt';s=p.read_text();i=s.rfind('\n}');s=s[:i]+'''
    @Test fun failedWriteKeepsPreviousSnapshotAndRemovesTemporaryFile() = withFixture { f ->
        f.seed()
        val bad = object : SmartCacheCodec<String> {
            override fun read(source: Reader, onReadError: (Throwable) -> Unit): SmartCacheSnapshot<String> = throw IOException()
            override fun write(target: Writer, nextChunk: (Int, Int) -> MutableList<String>, categories: SmartCacheSnapshot<String>, timestamp: Long, serverId: String) {
                target.use { it.write("partial"); throw IOException("disk/codec failure") }
            }
        }
        try { FileSmartCacheRepository(f.directory, bad) { f.now }.save("s", { _, _ -> arrayListOf() }, SmartCacheSnapshot()); fail() }
        catch (_: IOException) {}
        assertEquals("old-data", f.file().readText())
        assertEquals(1, f.directory.listFiles()!!.size)
    }
'''+s[i:];p.write_text(s)
