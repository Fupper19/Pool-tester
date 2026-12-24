package dk.hduus.pooltester;

import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.Calendar;

public class Reminder extends BroadcastReceiver {
    static final String CHANNEL="water-test";
    static final String ACTION="dk.hduus.pooltester.v11.TEST";
    static int minute(Context c){
        return c.getSharedPreferences("pool",0).getInt("minute",-1);
    }
    static boolean allowed(Context c){
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(Build.VERSION.SDK_INT>=26){
            nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Vandtest",NotificationManager.IMPORTANCE_DEFAULT));
            if(nm.getNotificationChannel(CHANNEL).getImportance()==0)return false;
        }
        return Build.VERSION.SDK_INT<24||nm.areNotificationsEnabled();
    }
    static void schedule(Context c,int minute){
        AlarmManager alarms=c.getSystemService(AlarmManager.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1,new Intent(c,Reminder.class).setAction(ACTION),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        alarms.cancel(pi);
        c.getSharedPreferences("pool",0).edit().putInt("minute",minute).apply();
        if(minute<0)return;
        Calendar next=Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY,minute/60);
        next.set(Calendar.MINUTE,minute%60);
        next.set(Calendar.SECOND,0);
        next.set(Calendar.MILLISECOND,0);
        if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DATE,1);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
    }
    public void onReceive(Context c,Intent intent){
        int at=minute(c);
        if(at<0)return;
        schedule(c,at);
        if(!ACTION.equals(intent.getAction())||!allowed(c))return;
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,CHANNEL):new Notification.Builder(c);
        PendingIntent open=PendingIntent.getActivity(c,2,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(NotificationManager.class).notify(1,b.setSmallIcon(android.R.drawable.ic_popup_reminder)
          .setContentTitle("Tid til vandtest").setContentText("Mål poolens vand, og gem dagens værdier.")
          .setAutoCancel(true).setContentIntent(open).build());
    }
}
