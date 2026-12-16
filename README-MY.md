# MyPocket AI v0.1 (Prototype)

ဒီ project က Android 11+ အတွက် စမ်းသပ် Prototype ဖြစ်ပါတယ်။

## လက်ရှိပါဝင်သောအရာများ
- Bot token နှင့် ကိုယ့် Telegram Chat ID ထည့်ရန် Android screen
- Foreground service ဖြင့် Telegram Bot API polling
- `/photos`, `/search keyword`, `/get ID`, `/status`, `/help`
- Android MediaStore မှ ဓာတ်ပုံအမည်နှင့် ID ရှာဖွေခြင်း
- ရွေးထားသောဓာတ်ပုံကို Telegram သို့ ပို့ခြင်း

## လုံခြုံရေး
- Bot token ကို APK ထဲ hard-code မလုပ်ထားပါ။ App ထဲတွင် ကိုယ်တိုင်ထည့်ပါ။
- Bot ကို ကိုယ်တိုင်ပိုင်ဆိုင်ပြီး private အဖြစ်ထားပါ။
- Chat ID ကို ကိုယ့်အကောင့်၏ numeric ID သာထည့်ပါ။ အခြားသူကို မမျှဝေပါနှင့်။
- Prototype ဖြစ်သောကြောင့် Token ကို Android app local preferences ထဲတွင် သိမ်းထားသည်။ ဖုန်းပျောက်ဆုံးခြင်း/မလုံခြုံသော device ဖြစ်ပါက BotFather မှ token revoke လုပ်ပါ။
- Android က background service ကို ရပ်တန့်နိုင်သည်။ Bot အမြဲ online ဖြစ်မည်ဟု အာမမခံပါ။
- ပထမ Version သည် ဓာတ်ပုံများသာ ဖတ်နိုင်သည်။ Notes နှင့် Documents မပါသေးပါ။

## ဖုန်းတစ်လုံးတည်းဖြင့် APK Build လုပ်ရန်
1. ZIP ကို download လုပ်ပြီး extract လုပ်ပါ။
2. GitHub account တစ်ခုတွင် repository အသစ်ဖန်တီးပါ။
3. Project ဖိုင်များအားလုံးကို repository ထဲ upload လုပ်ပါ။
4. GitHub repository > Actions > `Build MyPocket AI APK` ကိုဖွင့်ပါ။
5. `Run workflow` ကိုနှိပ်ပါ။
6. Build ပြီးလျှင် workflow run ထဲက Artifacts မှ `MyPocketAI-debug-apk` ကို download လုပ်ပါ။
7. ZIP ကို extract လုပ်ပြီး `app-debug.apk` ကို Install လုပ်ပါ။

## Telegram ချိတ်ဆက်ရန်
1. Telegram တွင် @BotFather ကိုဖွင့်ပြီး `/newbot` ဖြင့် Bot အသစ်ဖန်တီးပါ။
2. BotFather ပေးသော token ကို လျှို့ဝှက်ထားပါ။
3. Bot ကိုဖွင့်ပြီး `/start` ပို့ပါ။
4. ကိုယ့် numeric Telegram Chat ID ကို @userinfobot မှ စစ်ပါ။
5. App ထဲတွင် Bot Token နှင့် Chat ID ထည့်ပြီး Connect ကိုနှိပ်ပါ။
6. Bot ထဲ `/photos` ပို့ပြီး စမ်းပါ။

မှတ်ချက်: ဒီ prototype သည် စမ်းသပ်အသုံးပြုရန်သာဖြစ်ပြီး public release မတိုင်မီ stronger credential storage, retry handling, file pagination, SAF/Notes integrations နှင့် security review လိုအပ်ပါသည်။
