p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf8').read()
names = ('SCHEDULE_EXACT_ALARM USE_EXACT_ALARM USE_FULL_SCREEN_INTENT POST_NOTIFICATIONS FOREGROUND_SERVICE '
         'FOREGROUND_SERVICE_MEDIA_PLAYBACK FOREGROUND_SERVICE_SPECIAL_USE WAKE_LOCK VIBRATE RECEIVE_BOOT_COMPLETED RECORD_AUDIO '
         'MODIFY_AUDIO_SETTINGS SYSTEM_ALERT_WINDOW REQUEST_IGNORE_BATTERY_OPTIMIZATIONS').split()
perms = ''.join('<uses-permission android:name="android.permission.%s"/>' % n for n in names)
comp = '''<receiver android:name=".AlarmReceiver" android:exported="false"/>
<receiver android:name=".BootReceiver" android:exported="true"><intent-filter><action android:name="android.intent.action.BOOT_COMPLETED"/></intent-filter></receiver>
<service android:name=".AlarmService" android:exported="false" android:foregroundServiceType="mediaPlayback"/>
<service android:name=".KeepAliveService" android:exported="false" android:foregroundServiceType="specialUse"><property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE" android:value="task_reminders"/></service>
<activity android:name=".AlarmActivity" android:exported="false" android:showWhenLocked="true" android:turnScreenOn="true" android:excludeFromRecents="true" android:launchMode="singleTask" android:taskAffinity="" android:theme="@android:style/Theme.Material.NoActionBar"/>
'''
s = s.replace('<application', perms + '<application', 1).replace('</application>', comp + '</application>')
open(p, 'w', encoding='utf8').write(s)
