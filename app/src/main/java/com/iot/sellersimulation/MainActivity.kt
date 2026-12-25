package com.iot.sellersimulation

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(12, 18, 29)
        window.navigationBarColor = android.graphics.Color.rgb(12, 18, 29)
        setContentView(GameView(this))
    }
}

private data class Job(val title: String, val subtitle: String, val reward: Int, val steps: List<String>, val parts: List<String>, val icon: String)

private class GameView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bg = 0xff0c121d.toInt(); private val panel = 0xff151f2d.toInt(); private val panel2 = 0xff1c2939.toInt()
    private val ink = 0xfff2f6fc.toInt(); private val muted = 0xff96a6bb.toInt(); private val teal = 0xff45e0c0.toInt(); private val amber = 0xffffc66d.toInt(); private val blue = 0xff72a8ff.toInt(); private val red = 0xffff7a79.toInt()
    private var page = 0 // 0 shop, 1 bench, 2 upgrades
    private var difficulty = 0
    private var jobIndex = 0
    private var step = 0
    private var coins = 420
    private var reputation = 68
    private var partsLevel = 0
    private var adsLevel = 0
    private var completed = 0
    private var wrong = false
    private var toast = ""
    private val jobs = listOf(
        Job("Pemadam Air Otomatis", "Rumah · deteksi kebocoran", 180, listOf("Pasang ESP32 sebagai otak", "Hubungkan sensor kelembapan", "Sambungkan relay ke pompa", "Uji aliran air"), listOf("ESP32", "Sensor air", "Relay 5V", "Pompa mini"), "💧"),
        Job("Penyiram Tanaman Pintar", "Kebun · rawat tanaman", 145, listOf("Pilih Arduino Uno", "Pasang sensor tanah", "Rangkai modul relay", "Uji pompa penyiram"), listOf("Arduino", "Sensor tanah", "Relay 5V", "Pompa mini"), "🌱"),
        Job("Lampu Pintar Hemat", "Kamar · kontrol otomatis", 130, listOf("Pilih Raspberry Pi Pico", "Pasang sensor cahaya", "Hubungkan LED RGB", "Uji respons cahaya"), listOf("Pico", "Sensor cahaya", "LED RGB", "Kabel jumper"), "💡")
    )
    private val job get() = jobs[jobIndex]
    private val scale get() = min(width / 390f, height / 844f)
    private fun sx(v: Float) = v * width / 390f
    private fun sy(v: Float) = v * height / 844f
    private fun color(c: Int) { p.color = c }
    private fun rr(c: Canvas, x: Float, y: Float, w: Float, h: Float, r: Float, co: Int) { color(co); c.drawRoundRect(sx(x), sy(y), sx(x+w), sy(y+h), sx(r), sy(r), p) }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, co: Int=ink, bold: Boolean=false) { color(co); p.textSize=sy(size); p.typeface=if(bold) Typeface.create("sans-serif",Typeface.BOLD) else Typeface.create("sans-serif",Typeface.NORMAL); c.drawText(s,sx(x),sy(y),p) }
    private fun line(c: Canvas, x1: Float,y1: Float,x2: Float,y2: Float,co: Int,sw: Float=1f) { color(co); p.strokeWidth=sx(sw); c.drawLine(sx(x1),sy(y1),sx(x2),sy(y2),p) }
    private fun center(c: Canvas,s:String,cx:Float,y:Float,size:Float,co:Int=ink,bold:Boolean=false){ color(co);p.textSize=sy(size);p.typeface=if(bold)Typeface.DEFAULT_BOLD else Typeface.DEFAULT; c.drawText(s,sx(cx)-p.measureText(s)/2,sy(y),p) }
    override fun onDraw(c: Canvas) { super.onDraw(c); c.drawColor(bg); if(page==0) drawShop(c) else if(page==1) drawBench(c) else drawUpgrades(c); drawNav(c); if(toast.isNotEmpty()){rr(c,74f,744f,242f,38f,14f,0xff26394a.toInt());center(c,toast,195f,768f,12f,teal,true)} }
    private fun header(c:Canvas, title:String, sub:String){ text(c,"IOT  /  WORKSHOP",22f,35f,10f,teal,true); text(c,title,22f,69f,25f,ink,true); text(c,sub,22f,91f,12f,muted); rr(c,285f,22f,83f,38f,13f,panel);text(c,"◈  $coins",299f,46f,13f,amber,true) }
    private fun drawShop(c:Canvas){
        header(c,"Workshop kamu","Rakit solusi pintar, bangun reputasi.")
        rr(c,20f,111f,350f,116f,20f,panel); text(c,"TOKO HARI INI",36f,137f,10f,muted,true);text(c,"$completed",36f,179f,31f,ink,true);text(c,"pesanan selesai",91f,177f,12f,muted);text(c,"REPUTASI",235f,137f,10f,muted,true);text(c,"$reputation%",235f,179f,24f,teal,true);rr(c,235f,193f,112f,5f,3f,panel2);rr(c,235f,193f,112f*reputation/100f,5f,3f,teal)
        text(c,"Permintaan masuk",22f,261f,17f,ink,true);text(c,"Pilih pesanan untuk mulai merakit",22f,281f,11f,muted)
        jobs.forEachIndexed { i,j ->
            val y=298f+i*111f; rr(c,20f,y,350f,97f,17f,panel);rr(c,32f,y+14,52f,52f,15f,panel2);center(c,j.icon,58f,y+49,24f);text(c,j.title,98f,y+31,14f,ink,true);text(c,j.subtitle,98f,y+50,10f,muted);text(c,"◈ ${j.reward}",98f,y+76,12f,amber,true);rr(c,286f,y+29,68f,34f,12f,teal);center(c,"AMBIL",320f,y+51,10f,bg,true)
        }
        text(c,"TINGKAT KESULITAN",22f,654f,10f,muted,true)
        val labels=listOf("EASY","MEDIUM","HARD"); labels.forEachIndexed{ i,s-> val x=20f+i*118f; val active=difficulty==i;rr(c,x,668f,110f,42f,13f,if(active)teal else panel);center(c,s,x+55,694f,11f,if(active)bg else muted,true) }
        val hint=when(difficulty){0->"Panduan langkah + assist komponen aktif";1->"Ikuti panduan langkah perakitan";else->"Rakit dari ingatan · tanpa petunjuk"}; center(c,hint,195f,727f,10f,muted)
    }
    private fun drawBench(c:Canvas){
        header(c,"Meja perakitan","Pesanan baru · ${job.title}")
        rr(c,20f,110f,350f,86f,18f,panel);text(c,"${job.icon}  ${job.title}",36f,143f,15f,ink,true);text(c,"${job.subtitle}   ·   Reward ${job.reward} koin",36f,169f,11f,muted)
        text(c,"${if(difficulty==2) "RAKIT TANPA PANDUAN" else "LANGKAH ${step+1} DARI ${job.steps.size}"}",22f,226f,10f,teal,true)
        if(difficulty!=2) text(c,job.steps[step],22f,253f,16f,ink,true) else text(c,"Tentukan komponen yang tepat untuk rangkaian.",22f,253f,13f,muted)
        rr(c,20f,270f,350f,213f,20f,0xff101a27.toInt()); drawBoard(c,195f,365f,1f)
        if(difficulty==0) {rr(c,30f,438f,330f,32f,10f,0xff243449.toInt());text(c,"ASSIST",42f,459f,9f,amber,true);text(c,"Pilih komponen bercahaya untuk lanjut",97f,459f,10f,ink)}
        text(c,"KOMPONEN",22f,520f,10f,muted,true)
        job.parts.forEachIndexed{ i,s -> val x=20f+(i%2)*179f; val y=535f+(i/2)*66f; val active=i==step; rr(c,x,y,170f,54f,14f,if(active&&difficulty==0)0xff24483f.toInt() else panel);rr(c,x+12,y+12,31f,31f,9f,if(active&&difficulty==0)0xff28614f.toInt() else panel2);center(c,listOf("▣","◉","⌁","◌")[i],x+27.5f,y+34f,16f,if(active&&difficulty==0)teal else blue,true);text(c,s,x+52,y+33,12f,ink,true);if(step>i){text(c,"✓",x+148,y+34,13f,teal,true)} }
        rr(c,20f,681f,350f,43f,14f,if(difficulty==2)amber else panel2);center(c,if(difficulty==2)"SELESAIKAN RANGKAIAN" else "UJI RANGKAIAN",195f,708f,12f,if(difficulty==2)bg else ink,true)
    }
    private fun drawBoard(c:Canvas,cx:Float,cy:Float,k:Float){
        // Isometric work surface and component cards, drawn as layered polygons for a toy-like 3D feel.
        val pts=listOf(floatArrayOf(cx-126,cy+2),floatArrayOf(cx,cy-63),floatArrayOf(cx+126,cy+2),floatArrayOf(cx,cy+69)); val path=Path();path.moveTo(sx(pts[0][0]),sy(pts[0][1]));pts.drop(1).forEach{path.lineTo(sx(it[0]),sy(it[1]))};path.close();color(0xff24374a.toInt());c.drawPath(path,p)
        val bx=cx-45;val by=cy-32; rr(c,bx,by+12,90f,57f,7f,0xff087e75.toInt());rr(c,bx+5,by+4,90f,57f,7f,0xff13b7a4.toInt());rr(c,bx+20,by+14,46f,35f,4f,0xff163149.toInt());rr(c,bx+27,by+20,32f,22f,3f,0xff263b55.toInt());text(c,"ESP",bx+34,by+35,8f,ink,true)
        for(i in 0..4){rr(c,cx-40+i*17,cy+28,8f,5f,1f,0xffffd379.toInt());rr(c,cx-40+i*17,cy-5,8f,5f,1f,0xffffd379.toInt())}
        line(c,cx+52,cy+10,cx+75,cy+2,amber,3f);line(c,cx+75,cy+2,cx+84,cy+12,amber,3f);rr(c,cx+78,cy+10,12f,13f,2f,red);rr(c,cx-77,cy-7,15f,24f,4f,0xffd5e7f2.toInt());rr(c,cx-75,cy-4,11f,18f,2f,blue)
    }
    private fun drawUpgrades(c:Canvas){
        header(c,"Kembangkan toko","Investasi kecil, pesanan makin besar.")
        rr(c,20f,111f,350f,96f,18f,panel);text(c,"Toko rumahan",36f,146f,17f,ink,true);text(c,"Level ${1+partsLevel+adsLevel}  ·  ${completed} pesanan dirakit",36f,174f,11f,muted);rr(c,298f,133f,48f,48f,14f,0xff27473f.toInt());center(c,"⌂",322f,166f,24f,teal,true)
        text(c,"PERIPHERAL TOKO",22f,251f,10f,teal,true)
        upgradeCard(c,273f,"Meja anti-statis","Ruang kerja lebih rapi.\nPeluang hasil bagus naik.",120,partsLevel,"↑")
        upgradeCard(c,429f,"Rak komponen","Stok modul lebih lengkap.\nBonus reward +20%.",180,adsLevel,"▦")
        text(c,"PROMOSI TOKO",22f,607f,10f,teal,true)
        rr(c,20f,621f,350f,90f,17f,panel);text(c,"Iklan media sosial",36f,652f,14f,ink,true);text(c,"Datangkan lebih banyak pelanggan",36f,674f,10f,muted);text(c,"Level $adsLevel",36f,696f,10f,amber,true);rr(c,286f,646f,68f,36f,11f,teal);center(c,"BELI",320f,670f,10f,bg,true)
    }
    private fun upgradeCard(c:Canvas,y:Float,title:String,desc:String,cost:Int,level:Int,icon:String){rr(c,20f,y,350f,138f,17f,panel);rr(c,34f,y+19,45f,45f,13f,panel2);center(c,icon,56f,y+49,20f,teal,true);text(c,title,94f,y+38,14f,ink,true);text(c,desc.substringBefore('\n'),94f,y+59,10f,muted);text(c,desc.substringAfter('\n'),94f,y+75,10f,muted);text(c,"LV. $level",36f,y+113,10f,amber,true);rr(c,267f,y+91,87f,32f,10f,teal);center(c,"◈ $cost",310f,y+112,11f,bg,true)}
    private fun drawNav(c:Canvas){rr(c,0f,777f,390f,67f,0f,0xff101824.toInt());val names=listOf("TOKO","RAKIT","UPGRADE");val icons=listOf("⌂","⌘","↗");for(i in 0..2){val x=65f+i*130f;val active=page==i;center(c,icons[i],x,807f,19f,if(active)teal else muted,true);center(c,names[i],x,829f,9f,if(active)teal else muted,true)}}
    override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action!=MotionEvent.ACTION_UP)return true;val x=e.x*390f/width;val y=e.y*844f/height
        if(y>=777){page=when{ x<130->0; x<260->1;else->2 }; invalidate();return true}
        if(page==0){if(y in 668f..710f){difficulty=(((x-20f)/118f).toInt()).coerceIn(0,2);invalidate();return true};if(y in 298f..629f){jobIndex=(((y-298f)/111f).toInt()).coerceIn(0,2);step=0;wrong=false;page=1;toast="Pesanan diterima! Ayo rakit.";invalidate();return true}}
        else if(page==1){if(y in 535f..661f){val idx=(((y-535f)/66f).toInt()*2+(x/195f).toInt()).coerceIn(0,3);if(difficulty==2){if(idx==step){step++;if(step>=job.parts.size)finishJob()}else{wrong=true;reputation=(reputation-2).coerceAtLeast(0);toast="Urutan komponen kurang tepat"}}else if(idx==step){step++;wrong=false;if(step>=job.parts.size)finishJob()}else{toast=if(difficulty==0)"Ikuti komponen yang menyala" else "Cek kembali urutan langkah"};invalidate();return true};if(y in 681f..730f){if(step>=job.parts.size)finishJob() else if(difficulty==2){toast="Pasang semua komponen dulu"} else {step++;if(step>=job.parts.size)finishJob()};invalidate();return true}}
        else if(page==2){if(y in 273f..411f){buy(120,true)}else if(y in 429f..567f){buy(180,false)}else if(y in 621f..711f){buy(90,false)}}
        invalidate();return true}
    private fun buy(cost:Int,peripheral:Boolean){if(coins<cost){toast="Koin belum cukup";return};coins-=cost;if(peripheral)partsLevel++ else adsLevel++;toast="Upgrade berhasil dibeli!"}
    private fun finishJob(){coins+=job.reward+(if(adsLevel>0)job.reward/5 else 0);completed++;reputation=(reputation+3).coerceAtMost(100);toast="Pesanan selesai! +${job.reward} koin";page=0;step=0}
}
