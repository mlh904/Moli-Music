package com.songguomusic.app

import android.app.Activity
import android.app.UiAutomation
import android.graphics.Rect
import android.os.*
import android.view.*
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Collections
import kotlin.math.abs
import kotlin.random.Random

/** Requires a prepared real device: onboarding complete, a working account and an actual library. */
@RunWith(AndroidJUnit4::class)
class Round9DevicePropertiesTest {
    private val instrumentation=InstrumentationRegistry.getInstrumentation()
    private val ui: UiAutomation get()=instrumentation.uiAutomation
    private fun shell(command:String):String = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand(command))
        .bufferedReader().use { it.readText() }
    private fun nodes(node:AccessibilityNodeInfo?=ui.rootInActiveWindow):List<AccessibilityNodeInfo> =
        if(node==null) emptyList() else listOf(node)+(0 until node.childCount).flatMap { nodes(node.getChild(it)) }
    private fun tag(name:String)=nodes().firstOrNull { it.viewIdResourceName?.substringAfterLast('/')==name }
    private fun click(name:String) {
        val deadline=SystemClock.uptimeMillis()+3000
        var node=tag(name)
        while(node==null&&SystemClock.uptimeMillis()<deadline){SystemClock.sleep(40);node=tag(name)}
        assertNotNull("Missing prepared UI control: $name",node)
        var target=node
        while(target!=null&&!target.isClickable)target=target.parent
        assertTrue("Cannot click $name",target?.performAction(AccessibilityNodeInfo.ACTION_CLICK)==true)
        instrumentation.waitForIdleSync()
        SystemClock.sleep(650) // Observe the complete existing spring; no production timing changes.
    }
    private fun swipe(bounds:Rect,down:Boolean,random:Random) {
        val x=bounds.centerX().toFloat()+random.nextInt(-10,11)
        val top=bounds.top+bounds.height()*.25f;val bottom=bounds.top+bounds.height()*.80f
        val start=if(down)top else bottom;val end=if(down)bottom else top
        val at=SystemClock.uptimeMillis()
        for(step in 0..24){
            val action=when(step){0->MotionEvent.ACTION_DOWN;24->MotionEvent.ACTION_UP;else->MotionEvent.ACTION_MOVE}
            val event=MotionEvent.obtain(at,at+step*12L,action,x,start+(end-start)*step/24f,0)
            event.source=android.view.InputDevice.SOURCE_TOUCHSCREEN
            assertTrue(ui.injectInputEvent(event,true));event.recycle()
            SystemClock.sleep(12)
        }
    }
    private fun alive(scenario:ActivityScenario<MainActivity>) {
        scenario.onActivity { assertFalse(it.isDestroyed);assertFalse(it.isFinishing) }
        assertNotNull("App window disappeared",ui.rootInActiveWindow)
    }

    @Test fun randomModeReversalsKeepActivityAndSampledFramesNonWhite() {
        val before=shell("cmd uimode night").trim().substringAfterLast(' ').lowercase()
        assertTrue("Cannot preserve system night setting: $before",before in listOf("auto","yes","no","custom"))
        val random=Random(9017)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                SystemClock.sleep(1500)
                var original:Activity?=null
                scenario.onActivity { original=it }
                repeat(24){iteration ->
                    shell("cmd uimode night ${if(random.nextBoolean())"yes" else "no"}")
                    // Screenshots are sampled frames, not proof that every submitted GPU frame is nonwhite.
                    repeat(20){sample ->
                        val bitmap=ui.takeScreenshot() ?: error("Screenshot unavailable")
                        try {
                            var white=0;var total=0
                            for(y in bitmap.height/10 until bitmap.height*9/10 step maxOf(1,bitmap.height/80))
                                for(x in bitmap.width/10 until bitmap.width*9/10 step maxOf(1,bitmap.width/80)){
                                    val c=bitmap.getPixel(x,y)
                                    if((c ushr 16 and 255)>248&&(c ushr 8 and 255)>248&&(c and 255)>248)white++
                                    total++
                                }
                            assertTrue("seed=9017 iteration=$iteration sample=$sample white=$white/$total",white<total*.985)
                        } finally { bitmap.recycle() }
                        SystemClock.sleep(20)
                    }
                    scenario.onActivity { assertSame("uiMode recreated Activity",original,it) }
                    alive(scenario)
                }
            }
        } finally { shell("cmd uimode night $before") }
    }

    @Test fun randomAccountSourceSwitchFoldAndSwipeSequenceDoesNotCrash() {
        val random=Random(9018)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            SystemClock.sleep(1500)
            click("chrome_account_button")
            // Quick rows represent prepared accounts; do not drive logout/add/login controls.
            val accounts=nodes().mapNotNull { it.viewIdResourceName?.substringAfterLast('/') }
                .filter { it.startsWith("source_quick_")&&!it.endsWith("_artwork")&&!it.endsWith("_actions") }.distinct()
            assumeTrue("Need at least two signed-in account/source rows for switching regression",accounts.size>=2)
            repeat(40){iteration ->
                if(tag("music_source_switcher")==null)click("chrome_account_button")
                if(tag("source_back_quick")!=null)click("source_back_quick")
                val account=accounts.random(random)
                if(tag(account)!=null)click(account)
                if(tag("music_source_switcher")==null)click("chrome_account_button")
                if(tag("source_expand_hint")!=null)click("source_expand_hint")
                click("source_back_quick") // The reported top ^ action, through the actual UI.
                alive(scenario)
                if(tag("music_source_switcher")!=null){
                    val bounds=Rect();tag("music_source_switcher")!!.getBoundsInScreen(bounds)
                    swipe(bounds,true,random);SystemClock.sleep(650)
                }
                alive(scenario)
                assertTrue("seed=9018 iteration=$iteration drawer did not dismiss",tag("music_source_switcher")==null)
            }
        }
    }

    /** Launch first, then let the operator open a real list. Instrumentation can restart the app. */
    @Test fun measurePreparedListContinuousScroll() {
        val args=InstrumentationRegistry.getArguments()
        assumeTrue("Explicit measurement opt-in required",args.getString("measure")=="true")
        val expected=requireNotNull(args.getString("refreshHz")).toFloat()
        require(expected in listOf(60f,90f,120f)) { "Select a requested system rate of 60, 90 or 120 Hz" }
        val preparationSeconds=args.getString("prepareSeconds")?.toLong() ?: 30L
        require(preparationSeconds in 0L..300L) { "prepareSeconds must be between 0 and 300" }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            instrumentation.sendStatus(0,Bundle().apply {
                putString("moliPreparation","Open the real ${args.getString("scene")} list within $preparationSeconds seconds")
            })
            SystemClock.sleep(preparationSeconds*1000)
            alive(scenario)
            var activity:MainActivity?=null
            scenario.onActivity { activity=it }
            measureList(requireNotNull(activity),expected,args)
        }
    }

    private fun measureList(live:MainActivity,expected:Float,args:Bundle) {
        val durations=Collections.synchronizedList(mutableListOf<Long>())
        val rates=Collections.synchronizedList(mutableListOf<Float>())
        var callbackDrops=0
        val thread=HandlerThread("moli-frame-metrics").apply{start()}
        val listener=Window.OnFrameMetricsAvailableListener { _,metrics,dropped ->
            if(metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME)==0L){
                durations+=metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                rates+=live.window.decorView.display?.refreshRate ?: 0f
                callbackDrops+=dropped
            }
        }
        try {
            instrumentation.runOnMainSync { live.window.addOnFrameMetricsAvailableListener(listener,Handler(thread.looper)) }
            val scrollable=nodes().firstOrNull { it.isScrollable } ?: error("Prepared scene has no real scrollable list")
            val bounds=Rect();scrollable.getBoundsInScreen(bounds)
            val random=Random(9019)
            repeat(36){swipe(bounds,it%6>=3,random)}
            SystemClock.sleep(400)
            instrumentation.runOnMainSync { live.window.removeOnFrameMetricsAvailableListener(listener) }
            // Drain callbacks before interpreting a sample, then reject any system-mode changes.
            thread.quitSafely();thread.join(3000)
            val data=durations.toList();val observed=rates.toList()
            assertTrue("Insufficient frames",data.size>=120)
            assertTrue("Requested $expected Hz, observed ${observed.distinct()}",observed.all{abs(it-expected)<1f})
            assertEquals("FrameMetrics callbacks were dropped; reject incomplete data",0,callbackDrops)
            val budget=1_000_000_000.0/expected
            val sorted=data.sorted()
            val report=JSONObject().put("label",args.getString("label")).put("scene",args.getString("scene"))
                .put("hz",expected).put("frames",data.size).put("meanMs",data.average()/1e6)
                .put("p95Ms",sorted[(sorted.lastIndex*.95).toInt()]/1e6)
                .put("overBudgetPercent",data.count{it>budget}*100.0/data.size)
                .put("callbackDrops",callbackDrops).put("device",Build.MODEL).put("sdk",Build.VERSION.SDK_INT)
            val file=File(live.getExternalFilesDir(null),"round9-${args.getString("label")}-${args.getString("scene")}-${expected.toInt()}hz.json")
            file.writeText(report.toString(2))
            instrumentation.sendStatus(0,Bundle().apply{putString("moliFrameReport",file.absolutePath)})
        } finally {
            instrumentation.runOnMainSync { live.window.removeOnFrameMetricsAvailableListener(listener) }
            thread.quitSafely()
        }
    }
}
