
# "-d" option allows us to not mention our physical phone device id when it's the single USB connected device (alternative woudl be '-s 4925......')
adb -d install -r app/build/outputs/apk/debug/app-debug.apk
