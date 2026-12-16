package app.tkb;
import android.app.*; import android.content.*; import android.media.*; import android.os.Build;
import org.json.*; import java.util.Calendar;
public class Alarm extends BroadcastReceiver {
  public void onReceive(Context c, Intent i) {
    if ("fire".equals(i.getAction())) {
      SharedPreferences p=c.getSharedPreferences("tkb",0);
      if (System.currentTimeMillis()-i.getLongExtra("at",0) < 600000)
        show(c,i.getStringExtra("text"),p.getBoolean("snd",true),p.getBoolean("vib",true));
    }
    schedule(c);
  }
  static void show(Context c,String text,boolean snd,boolean vib){
    NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    String id="tkb_"+(snd?1:0)+(vib?1:0);
    NotificationChannel ch=new NotificationChannel(id,"Nhắc việc"+(snd?", chuông":"")+(vib?", rung":""),NotificationManager.IMPORTANCE_HIGH);
    ch.setSound(snd?RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM):null,
      new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
    ch.enableVibration(vib); if(vib) ch.setVibrationPattern(new long[]{0,500,300,500});
    n.createNotificationChannel(ch);
    PendingIntent open=PendingIntent.getActivity(c,1,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
    Notification x=new Notification.Builder(c,id).setSmallIcon(R.drawable.icon).setContentTitle("Đến giờ").setContentText(text)
      .setStyle(new Notification.BigTextStyle().bigText(text)).setContentIntent(open).setAutoCancel(true)
      .setCategory(Notification.CATEGORY_ALARM).setTimeoutAfter(600000)
      .addAction(new Notification.Action.Builder(null,"Đã biết",PendingIntent.getActivity(c,2,new Intent(c,Main.class).putExtra("stop",true),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).build()).build();
    if(snd||vib) x.flags|=Notification.FLAG_INSISTENT;
    n.notify(1,x);
  }
  /* Đặt một báo thức cho thời điểm gần nhất; khi nó reo thì đặt tiếp */
  static void schedule(Context c){
    try{
      SharedPreferences p=c.getSharedPreferences("tkb",0);
      JSONObject st=new JSONObject(p.getString("data","{}"));
      JSONArray days=st.optJSONArray("days"); if(days==null)return;
      long now=System.currentTimeMillis(), best=Long.MAX_VALUE; String text="";
      for(int d=0;d<7;d++){ JSONArray L=days.getJSONArray(d);
        for(int j=0;j<L.length();j++){ JSONObject o=L.getJSONObject(j); if(!o.optBoolean("a",true))continue;
          String[] s=o.getString("s").split(":");
          Calendar k=Calendar.getInstance();
          k.add(Calendar.DATE,(d-(k.get(Calendar.DAY_OF_WEEK)+5)%7+7)%7);
          k.set(Calendar.HOUR_OF_DAY,Integer.parseInt(s[0])); k.set(Calendar.MINUTE,Integer.parseInt(s[1]));
          k.set(Calendar.SECOND,0); k.set(Calendar.MILLISECOND,0);
          k.add(Calendar.MINUTE,-st.optInt("before"));
          while(k.getTimeInMillis()<=now+1000)k.add(Calendar.DATE,7);
          long t=k.getTimeInMillis(); String line=o.getString("s")+" "+o.getString("t");
          if(t<best){best=t;text=line;} else if(t==best)text+="; "+line;
        }
      }
      AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
      PendingIntent pi=PendingIntent.getBroadcast(c,0,new Intent(c,Alarm.class).setAction("fire").putExtra("text",text).putExtra("at",best),
        PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
      am.cancel(pi);
      if(best!=Long.MAX_VALUE) am.setAlarmClock(new AlarmManager.AlarmClockInfo(best,pi),pi);
    }catch(Exception e){ android.util.Log.e("tkb","schedule",e); }
  }
}
