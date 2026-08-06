import sys
import re

path = sys.argv[1]

with open(path, 'r') as f:
    content = f.read()

permissions = (
    '    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />\n'
    '    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />\n'
    '    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\n'
)

m = re.search(r'(<manifest[^>]*>)', content)
if m:
    insert_at = m.end()
    content = content[:insert_at] + '\n' + permissions + content[insert_at:]
else:
    print("WARNING: could not find <manifest> tag")

service_decl = '        <service android:name=".SessionTimerService" android:foregroundServiceType="dataSync" android:exported="false" />\n'

if '</application>' in content:
    content = content.replace('</application>', service_decl + '    </application>')
else:
    print("WARNING: could not find </application> tag")

with open(path, 'w') as f:
    f.write(content)

print("AndroidManifest.xml patched successfully.")
