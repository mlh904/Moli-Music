package com.songguomusic.app.data.sources

import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class Round9DataPropertiesTest {
    @Test fun retryIsBoundedAndNeverRetriesCancellationOrAuth() = runBlocking {
        val random = Random(9001)
        repeat(500) { iteration ->
            val category = random.nextInt(5)
            val failures = random.nextInt(3)
            var attempts = 0
            val error: Exception = when(category) {
                0 -> SourceConnectionException("连接或读取超时")
                1 -> java.io.IOException("offline fixture")
                2 -> CancellationException("cancelled")
                3 -> SourceConnectionException("鉴权失败，错误码 40")
                else -> SourceConnectionException("Subsonic 响应缺少 artists 数据")
            }
            val result = runCatching { withNavidromeRetry(retryDelayMs = 0) {
                if (++attempts <= failures) throw error
                iteration
            } }
            val retryable = category < 2
            assertEquals("seed=9001 iteration=$iteration", if (failures == 0) 1 else if(retryable) 2 else 1, attempts)
            assertEquals(failures == 0 || (retryable && failures == 1), result.isSuccess)
            if(result.isFailure) assertSame(error,result.exceptionOrNull())
        }
    }

    @Test fun concurrentSameDayColdLoadsPublishOnceAndNeverMixOwners() = runBlocking {
        val random = Random(9002)
        repeat(100) { iteration ->
            val cache = DailyRecommendationCache<Int>()
            val disk = mutableMapOf<String,Pair<String,List<Int>>>()
            val key = "owner-$iteration:daily"
            val expected = List(random.nextInt(1,35)) { random.nextInt() }
            var requests = 0
            var writes = 0
            suspend fun load(owner: String,day: String,force: Boolean=false) = cache.load(owner,day,force,
                read={ disk[owner] }, write={ date,songs -> disk[owner]=date to songs; writes++ },
                fetch={ requests++; yield(); expected })
            val results = coroutineScope { List(random.nextInt(2,30)) { async { load(key,"2026-12-10") } }.awaitAll() }
            assertTrue(results.all { it == expected }); assertEquals(1,requests); assertEquals(1,writes)
            assertEquals(expected,load(key,"2026-12-10")); assertEquals(1,requests)
            load(key,"2026-12-11"); assertEquals(2,requests)
            load("other-$key","2026-12-11"); assertEquals(3,requests)
            load(key,"2026-12-11",true); assertEquals(4,requests)
        }
    }

    @Test fun failuresEmptyLibrariesAndCancellationLeaveNoDailyAnswer() = runBlocking {
        val random = Random(9003)
        repeat(300) { iteration ->
            val cache = DailyRecommendationCache<Int>()
            var disk: Pair<String,List<Int>>? = null
            val failure = random.nextInt(3)
            val result = runCatching { cache.load("$iteration","today",read={disk},write={ d,s -> disk=d to s }) {
                when(failure) { 0 -> emptyList(); 1 -> throw java.io.IOException(); else -> throw CancellationException() }
            } }
            assertEquals(failure == 0,result.isSuccess); assertNull(disk)
            val recovered = cache.load("$iteration","today",read={disk},write={d,s -> disk=d to s}) { listOf(iteration) }
            assertEquals(listOf(iteration),recovered); assertEquals(recovered,disk!!.second)
        }
    }

    @Test fun randomServerRecordsRemainOrderedBoundedUniqueAndReal() = runBlocking {
        val random=Random(9004)
        repeat(200) { iteration ->
            val kind=NavidromeRecommendation.entries.random(random)
            val starred=List(random.nextInt(10)) { random.nextInt(30).toString() }
            val albums=List(5) { List(random.nextInt(20)) { random.nextInt(60).toString() } }
            val discovery=List(random.nextInt(45)) { random.nextInt(60).toString() }
            fun rows(ids:List<String>)=JsonArray(ids.map { buildJsonObject { put("id",it) } } + buildJsonObject { put("title","missing id") })
            fun response(key:String,rowKey:String,ids:List<String>)=buildJsonObject { put(key,buildJsonObject { put(rowKey,rows(ids)) }) }
            val output=navidromeRecommendationRecords(kind) { method,params ->
                when(method) {
                    "getStarred2" -> response("starred2","song",starred)
                    "getAlbumList2" -> response("albumList2","album",(0..4).map(Int::toString))
                    "getAlbum" -> { val index=params.getValue("id").toInt(); repeat(5-index) { yield() }; response("album","song",albums[index]) }
                    "getRandomSongs" -> response("randomSongs","song",discovery)
                    else -> error(method)
                }
            }.map { it.getValue("id").jsonPrimitive.content }
            val expected=((if(kind==NavidromeRecommendation.RADAR) starred else emptyList())+albums.flatten()+discovery)
                .distinct().take(if(kind==NavidromeRecommendation.DAILY)30 else 35)
            assertEquals("seed=9004 iteration=$iteration",expected,output)
        }
    }

    @Test fun artistsAlwaysUseId3AndPreserveEveryServerId() = runBlocking {
        val random=Random(9005)
        repeat(300) {
            val folder=if(random.nextBoolean()) null else "folder-${random.nextLong()}"
            val groups=List(random.nextInt(8)) { group -> List(random.nextInt(12)) { "艺人.$group/${random.nextLong()}" } }
            var calls=0
            val output=navidromeArtistRecords(folder) { endpoint,params ->
                calls++; assertEquals("getArtists",endpoint)
                assertEquals(folder?.let { mapOf("musicFolderId" to it) }.orEmpty(),params)
                buildJsonObject { put("artists",buildJsonObject { put("index",JsonArray(groups.map { ids ->
                    buildJsonObject { put("artist",JsonArray(ids.map { id -> buildJsonObject { put("id",id); put("name","名字") } })) }
                })) }) }
            }
            assertEquals(1,calls); assertEquals(groups.flatten(),output.map { it.getValue("id").jsonPrimitive.content })
        }
    }

    @Test fun catalogIdsRoundTripUnicodeAndStayScoped() {
        val random=Random(9006)
        repeat(1000) {
            val fields=List(3) { "服/务.茉莉+${random.nextLong()}" }
            val id=navidromeCatalogId(fields[0],fields[1],fields[2])
            assertEquals(fields,decodeNavidromeCatalogId(id))
            assertNotEquals(id,navidromeCatalogId(fields[0]+"x",fields[1],fields[2]))
            assertNotEquals(id,navidromeCatalogId(fields[0],fields[1]+"x",fields[2]))
        }
    }
}
