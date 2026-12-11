package com.promptflow.app

import android.app.*
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import kotlin.math.roundToInt

class OverlayService : Service() {
 private val handler=Handler(Looper.getMainLooper())
 private lateinit var wm: WindowManager
 private var root: LinearLayout?=null
 private var params: WindowManager.LayoutParams?=null
 private var scroll: ScrollView?=null
 private var running=false
 private var speed=42f
 private var last=0L
 private var carry=0.0
 private var play: TextView?=null
 private var requestedHeight=210f
 private fun dp(n:Float)= (n*resources.displayMetrics.density).roundToInt()
 private fun dp(n:Int)=dp(n.toFloat())
 private val tick=object:Runnable {
  override fun run() {
   if(!running)return
   val now=SystemClock.uptimeMillis(); carry+=ScrollMath.distance(speed,resources.displayMetrics.density,now-last);last=now
   val amount=carry.toInt();carry-=amount
   val v=scroll ?: return
   if(amount>0)v.scrollBy(0,amount)
   if(!v.canScrollVertically(1)){pause();return}
   handler.postDelayed(this,16)
  }
 }
 override fun onBind(intent:Intent?)=null
 override fun onCreate(){super.onCreate();wm=getSystemService(WINDOW_SERVICE) as WindowManager}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
  if(intent?.action=="STOP"){stopSelf();return START_NOT_STICKY}
  if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY}
  val store=Store(this); val script=store.scripts().firstOrNull{it.id==intent?.getStringExtra("scriptId")}
  if(script==null){stopSelf();return START_NOT_STICKY}
  val channel=NotificationChannel("prompt", "Floating teleprompter",NotificationManager.IMPORTANCE_LOW)
  getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
  val stop=PendingIntent.getService(this,1,Intent(this,OverlayService::class.java).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
  val open=PendingIntent.getActivity(this,2,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
  startForeground(10,Notification.Builder(this,"prompt").setSmallIcon(R.drawable.ic_prompt).setContentTitle("Floating prompt is active").setContentText("Tap Stop to close it.").setContentIntent(open).setOngoing(true).addAction(Notification.Action.Builder(null,"Stop",stop).build()).build())
  removeWindow()
  try { show(script,store.settings()) } catch(e:Exception){Toast.makeText(this,"Floating window unavailable",Toast.LENGTH_SHORT).show();stopSelf()}
  return START_NOT_STICKY
 }
 private fun shape(color:Int,radius:Int=14)=GradientDrawable().apply{setColor(color);cornerRadius=dp(radius).toFloat()}
 private fun bounds(): Pair<Int,Int> = if(Build.VERSION.SDK_INT>=30){val b=wm.currentWindowMetrics.bounds; b.width() to b.height()}else{val m=resources.displayMetrics;m.widthPixels to m.heightPixels}
 private fun show(script:Script,s:PromptSettings){
  speed=s.speed;requestedHeight=s.height
  val panel=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(8),dp(6),dp(8),dp(8));background=shape(Color.argb((255*s.opacity).toInt().coerceIn(0,255),20,22,25));elevation=dp(6).toFloat()}
  val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  val handle=TextView(this).apply{text="⋮⋮  Move";textSize=13f;setTextColor(Color.WHITE);gravity=Gravity.CENTER_VERTICAL;contentDescription="Drag to move prompt";setPadding(dp(5),0,0,0)}
  bar.addView(handle,LinearLayout.LayoutParams(0,dp(48),1f))
  fun control(label:String,description:String,click:()->Unit):TextView=TextView(this).apply{text=label;textSize=13f;setTextColor(Color.WHITE);gravity=Gravity.CENTER;contentDescription=description;setPadding(dp(5),0,dp(5),0);minWidth=dp(40);minHeight=dp(48);isClickable=true;setOnClickListener{click()}}
  play=control("Play","Play or pause scrolling"){if(running)pause() else resume()};bar.addView(play)
  bar.addView(control("↺","Restart script"){pause();scroll?.scrollTo(0,0);carry=0.0})
  bar.addView(control("−","Slow down"){speed=(speed-8).coerceAtLeast(10f)})
  bar.addView(control("+","Speed up"){speed=(speed+8).coerceAtMost(160f)})
  bar.addView(control("×","Close prompt"){stopSelf()})
  panel.addView(bar)
  val text=TextView(this).apply{text=script.body;textSize=s.font;setTextColor(Color.WHITE);typeface=Typeface.create("sans-serif",Typeface.NORMAL);textDirection=View.TEXT_DIRECTION_FIRST_STRONG;gravity=Gravity.START;setLineSpacing(dp(6).toFloat(),1.12f);setPadding(dp(8),dp(4),dp(8),dp(30))}
  val sv=ScrollView(this).apply{isFillViewport=true;isVerticalScrollBarEnabled=false;addView(text,FrameLayout.LayoutParams(-1,-2));setOnTouchListener{_,event->if(event.actionMasked==MotionEvent.ACTION_DOWN)pause();false}}
  scroll=sv
  val (w,h)=bounds();panel.addView(sv,LinearLayout.LayoutParams(-1,dp(s.height).coerceAtMost((h-dp(125)).coerceAtLeast(dp(60)))))
  val p=WindowManager.LayoutParams((w-dp(20)).coerceAtMost(dp(480)).coerceAtLeast(dp(180)),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.LEFT;x=dp(10);y=dp(45)}
  var startX=0;var startY=0;var touchX=0f;var touchY=0f
  handle.setOnTouchListener{v,e->when(e.actionMasked){MotionEvent.ACTION_DOWN->{startX=p.x;startY=p.y;touchX=e.rawX;touchY=e.rawY;true};MotionEvent.ACTION_MOVE->{val (width,height)=bounds();p.x=ScrollMath.position(startX+(e.rawX-touchX).roundToInt(),panel.width,width);p.y=ScrollMath.position(startY+(e.rawY-touchY).roundToInt(),panel.height,height);runCatching{wm.updateViewLayout(panel,p)};true};MotionEvent.ACTION_UP->{v.performClick();true};else->false}}
  root=panel;params=p;wm.addView(panel,p)
 }
 private fun resume(){if(scroll?.canScrollVertically(1)!=true)return;running=true;play?.text="Pause";last=SystemClock.uptimeMillis();handler.removeCallbacks(tick);handler.post(tick)}
 private fun pause(){running=false;handler.removeCallbacks(tick);play?.text="Play"}
 private fun removeWindow(){pause();root?.let{runCatching{wm.removeView(it)}};root=null;params=null;scroll=null;play=null;carry=0.0}
 override fun onConfigurationChanged(newConfig:Configuration){super.onConfigurationChanged(newConfig);val panel=root?:return;val p=params?:return;val (w,h)=bounds();p.width=(w-dp(20)).coerceAtMost(dp(480)).coerceAtLeast(dp(180));val newHeight=dp(requestedHeight).coerceAtMost((h-dp(125)).coerceAtLeast(dp(60)));scroll?.let{it.layoutParams=LinearLayout.LayoutParams(-1,newHeight)};p.x=ScrollMath.position(p.x,p.width,w);p.y=ScrollMath.position(p.y,newHeight+dp(65),h);runCatching{wm.updateViewLayout(panel,p)}}
 override fun onDestroy(){removeWindow();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy()}
}
