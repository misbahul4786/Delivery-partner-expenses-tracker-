package com.example.ui.i18n

fun aiStringsForLanguage(code: String): AiFeatureStrings = when (code) {
    "hi" -> HindiAiStrings
    "bn" -> BengaliAiStrings
    "te" -> TeluguAiStrings
    "mr" -> MarathiAiStrings
    "ta" -> TamilAiStrings
    "ur" -> UrduAiStrings
    "gu" -> GujaratiAiStrings
    "kn" -> KannadaAiStrings
    "ml" -> MalayalamAiStrings
    "or" -> OdiaAiStrings
    "pa" -> PunjabiAiStrings
    "as" -> AssameseAiStrings
    "mai" -> HindiAiStrings.copy(navAiCoach = "एआई राइडर कोच", sendLabel = "पठाउ", retryLabel = "फेर सँ कोशिश करू")
    "ne" -> NepaliAiStrings
    "kok" -> MarathiAiStrings.copy(navAiCoach = "एआय रायडर कोच", sendLabel = "धाड")
    "doi" -> HindiAiStrings.copy(navAiCoach = "एआई राइडर कोच", sendLabel = "भेजो")
    "brx" -> HindiAiStrings
    "ks" -> UrduAiStrings
    "mni" -> EnglishAiStrings
    "sa" -> HindiAiStrings.copy(navAiCoach = "एआई सहायकः", sendLabel = "प्रेषयतु", retryLabel = "पुनः प्रयतताम्")
    "sat" -> HindiAiStrings
    "sd" -> UrduAiStrings.copy(navAiCoach = "اي آءِ رائيڊر ڪوچ", sendLabel = "موڪليو", retryLabel = "ٻيهر ڪوشش ڪريو")
    else -> EnglishAiStrings
}

private val HindiAiStrings = AiFeatureStrings(
    navAiCoach = "एआई पार्टनर कोच",
    navMapsHub = "गूगल मैप्स हब",
    navMusicStudio = "राइड म्यूजिक स्टूडियो",
    aiCoachSubtitle = "मुनाफा, शिफ्ट और त्वरित मदद के लिए मल्टी-टर्न जेमिनी चैट",
    mapsHubSubtitle = "Google Maps पर हॉटस्पॉट, पेट्रोल/ईवी चार्जर और रिपेयर स्टॉप",
    musicStudioSubtitle = "लिरिया के साथ राइड और ब्रेक के लिए एआई संगीत",
    roleGeneralLabel = "सामान्य सहायक",
    roleDeepLabel = "गहन लाभ विश्लेषक",
    roleInteractiveLabel = "शिफ्ट रणनीतिकार",
    roleFastLabel = "त्वरित सहायक",
    chatInputPlaceholder = "कमाई, ईंधन खर्च, रूट या बचत के बारे में पूछें...",
    sendLabel = "भेजें",
    clearChatLabel = "नई चैट",
    thinkingLabel = "सोच रहा है...",
    chatEmptyTitle = "मल्टी-टर्न राइडर एआई",
    chatEmptySubtitle = "सामान्य, गहन विश्लेषण, शिफ्ट रणनीति या तेज़ मॉडल चुनें।",
    quickPromptProfit = "मेरी कमाई और ईंधन दक्षता का विश्लेषण करें",
    quickPromptShift = "ब्लिंकिट और ज़ोमैटो के पीक आवर्स की योजना बनाएं",
    quickPromptFuel = "प्रति किमी वाहन खर्च कैसे कम करें?",
    quickPromptTax = "ईएमआई और बिलों के लिए हर महीने कितना बचाना चाहिए?",
    mapsSearchPlaceholder = "हॉटस्पॉट, पेट्रोल पंप, ईवी चार्जर या रिपेयर शॉप खोजें...",
    mapsUseGpsLabel = "GPS उपयोग करें",
    mapsSearchBtn = "स्थान खोजें",
    mapsChipHotspots = "ऑर्डर हॉटस्पॉट",
    mapsChipFuelOrEv = "पेट्रोल / ईवी चार्जर",
    mapsChipRepair = "बाइक व ईवी मरम्मत",
    mapsChipRestStop = "चाय व विश्राम स्थल",
    mapsPlacesFoundLabel = "सत्यापित स्थान",
    mapsOpenInMapsLabel = "खोलें",
    mapsNavigateLabel = "नेविगेट करें",
    mapsCityLabel = "सक्रिय क्षेत्र",
    mapsEmptyTitle = "राइडर स्थान खोजें",
    mapsEmptySubtitle = "अपने शहर या GPS के पास स्थान देखने के लिए श्रेणी चुनें या खोजें।",
    musicClipModeLabel = "30 सेकंड क्लिप",
    musicFullModeLabel = "पूरा ट्रैक",
    musicPromptLabel = "अपनी राइड का मूड लिखें",
    musicPromptPlaceholder = "जैसे: शाम की डिलीवरी के लिए हल्का तबला लो-फाई बीट",
    musicGenerateBtn = "संगीत बनाएं",
    musicGeneratingLabel = "आपका राइड ट्रैक बन रहा है...",
    musicPlayLabel = "चलाएं",
    musicPauseLabel = "रोकें",
    musicReplayLabel = "दोबारा",
    musicGeneratedTracksLabel = "आपके राइड ट्रैक",
    musicEmptyTitle = "कस्टम राइड साउंडट्रैक",
    musicEmptySubtitle = "30 सेकंड क्लिप या पूरा ट्रैक बनाने के लिए प्रीसेट चुनें या प्रॉम्प्ट लिखें।",
    musicPresetMonsoon = "मानसून लो-फाई",
    musicPresetPeak = "पीक ऑवर बूस्ट",
    musicPresetMorning = "सुबह की ताज़गी",
    musicPresetChai = "चाय ब्रेक एकॉस्टिक",
    retryLabel = "पुनः प्रयास"
)

private val BengaliAiStrings = AiFeatureStrings(
    navAiCoach = "এআই পার্টনার কোচ",
    navMapsHub = "গুগল ম্যাপস হাব",
    navMusicStudio = "রাইড মিউজিক স্টুডিও",
    aiCoachSubtitle = "লাভ, শিফট ও দ্রুত সাহায্যের জন্য মাল্টি-টার্ন জেমিনি চ্যাট",
    mapsHubSubtitle = "Google Maps-এ হটস্পট, ফুয়েল/ইভি চার্জার ও মেরামত কেন্দ্র",
    musicStudioSubtitle = "লিরিয়া দিয়ে রাইড ও বিরতির এআই মিউজিক",
    roleGeneralLabel = "সাধারণ সহায়ক",
    roleDeepLabel = "গভীর লাভ বিশ্লেষক",
    roleInteractiveLabel = "শিফট কৌশলবিদ",
    roleFastLabel = "দ্রুত সহায়ক",
    chatInputPlaceholder = "আয়, জ্বালানি খরচ, রুট বা সঞ্চয় সম্পর্কে জিজ্ঞাসা করুন...",
    sendLabel = "পাঠান",
    clearChatLabel = "নতুন চ্যাট",
    thinkingLabel = "চিন্তা করছে...",
    chatEmptyTitle = "মাল্টি-টার্ন রাইডার এআই",
    chatEmptySubtitle = "সাধারণ, গভীর বিশ্লেষণ, শিফট বা দ্রুত মডেল বেছে নিন।",
    quickPromptProfit = "আমার লাভ ও জ্বালানি দক্ষতা বিশ্লেষণ করুন",
    quickPromptShift = "ব্লিঙ্কিট ও জোম্যাটোর পিক আওয়ার প্ল্যান করুন",
    quickPromptFuel = "প্রতি কিমি গাড়ির খরচ কীভাবে কমাব?",
    quickPromptTax = "ইএমআই ও বিলের জন্য মাসে কত সঞ্চয় করা উচিত?",
    mapsSearchPlaceholder = "হটস্পট, পেট্রোল পাম্প, ইভি চার্জার বা গ্যারেজ খুঁজুন...",
    mapsUseGpsLabel = "GPS ব্যবহার করুন",
    mapsSearchBtn = "স্থান খুঁজুন",
    mapsChipHotspots = "অর্ডার হটস্পট",
    mapsChipFuelOrEv = "ফুয়েল / ইভি চার্জার",
    mapsChipRepair = "বাইক ও ইভি মেরামত",
    mapsChipRestStop = "চা ও বিশ্রাম স্থান",
    mapsPlacesFoundLabel = "যাচাইকৃত স্থান",
    mapsOpenInMapsLabel = "খুলুন",
    mapsNavigateLabel = "নেভিগেট",
    mapsCityLabel = "সক্রিয় এলাকা",
    mapsEmptyTitle = "রাইডার স্থান খুঁজুন",
    mapsEmptySubtitle = "আপনার শহর বা GPS-এর কাছাকাছি খুঁজতে বিভাগ বাছুন।",
    musicClipModeLabel = "৩০ সেকেন্ড ক্লিপ",
    musicFullModeLabel = "পূর্ণ ট্র্যাক",
    musicPromptLabel = "আপনার রাইডের মুড লিখুন",
    musicPromptPlaceholder = "যেমন: বৃষ্টির সন্ধ্যায় ডেলিভারির জন্য লো-ফাই বিট",
    musicGenerateBtn = "মিউজিক তৈরি করুন",
    musicGeneratingLabel = "আপনার রাইড ট্র্যাক তৈরি হচ্ছে...",
    musicPlayLabel = "চালান",
    musicPauseLabel = "বিরতি",
    musicReplayLabel = "আবার",
    musicGeneratedTracksLabel = "আপনার রাইড ট্র্যাকসমূহ",
    musicEmptyTitle = "কাস্টম রাইড সাউন্ডট্র্যাক",
    musicEmptySubtitle = "৩০ সেকেন্ড ক্লিপ বা পূর্ণ ট্র্যাক তৈরি করতে প্রিসেট বা প্রম্পট দিন।",
    musicPresetMonsoon = "বর্ষা লো-ফাই",
    musicPresetPeak = "পিক আওয়ার বুস্ট",
    musicPresetMorning = "সকালের সতেজতা",
    musicPresetChai = "চা বিরতি অ্যাকোস্টিক",
    retryLabel = "আবার চেষ্টা করুন"
)

private val MarathiAiStrings = HindiAiStrings.copy(
    navAiCoach = "एआय पार्टनर कोच",
    navMapsHub = "गुगल मॅप्स हब",
    navMusicStudio = "राइड म्युझिक स्टुडिओ",
    sendLabel = "पाठवा",
    clearChatLabel = "नवीन चॅट",
    thinkingLabel = "विचार करत आहे...",
    mapsUseGpsLabel = "GPS वापरा",
    mapsSearchBtn = "ठिकाणे शोधा",
    mapsOpenInMapsLabel = "उघडा",
    mapsNavigateLabel = "नेव्हिगेट",
    musicGenerateBtn = "संगीत तयार करा",
    musicPlayLabel = "चालवा",
    musicPauseLabel = "थांबवा",
    retryLabel = "पुन्हा प्रयत्न करा"
)

private val GujaratiAiStrings = HindiAiStrings.copy(
    navAiCoach = "એઆઈ પાર્ટનર કોચ",
    navMapsHub = "ગૂગલ મેપ્સ હબ",
    navMusicStudio = "રાઇડ મ્યુઝિક સ્ટુડિયો",
    sendLabel = "મોકલો",
    clearChatLabel = "નવી ચેટ",
    thinkingLabel = "વિચારી રહ્યું છે...",
    mapsUseGpsLabel = "GPS વાપરો",
    mapsSearchBtn = "સ્થળો શોધો",
    mapsOpenInMapsLabel = "ખોલો",
    mapsNavigateLabel = "નેવિગેટ",
    musicGenerateBtn = "સંગીત બનાવો",
    musicPlayLabel = "ચલાવો",
    musicPauseLabel = "થોભો",
    retryLabel = "ફરી પ્રયાસ કરો"
)

private val PunjabiAiStrings = HindiAiStrings.copy(
    navAiCoach = "ਏਆਈ ਪਾਰਟਨਰ ਕੋਚ",
    navMapsHub = "ਗੂਗਲ ਮੈਪਸ ਹੱਬ",
    navMusicStudio = "ਰਾਈਡ ਮਿਊਜ਼ਿਕ ਸਟੂਡੀਓ",
    sendLabel = "ਭੇਜੋ",
    clearChatLabel = "ਨਵੀਂ ਚੈਟ",
    thinkingLabel = "ਸੋਚ ਰਿਹਾ ਹੈ...",
    mapsUseGpsLabel = "GPS ਵਰਤੋ",
    mapsSearchBtn = "ਥਾਵਾਂ ਲੱਭੋ",
    mapsOpenInMapsLabel = "ਖੋਲ੍ਹੋ",
    mapsNavigateLabel = "ਨੈਵੀਗੇਟ",
    musicGenerateBtn = "ਸੰਗੀਤ ਬਣਾਓ",
    musicPlayLabel = "ਚਲਾਓ",
    musicPauseLabel = "ਰੋਕੋ",
    retryLabel = "ਦੁਬਾਰਾ ਕੋਸ਼ਿਸ਼ ਕਰੋ"
)

private val TamilAiStrings = EnglishAiStrings.copy(
    navAiCoach = "ஏஐ பார்ட்னர் கோச்",
    navMapsHub = "கூகுள் மேப்ஸ் ஹப்",
    navMusicStudio = "ரைடு மியூசிக் ஸ்டுடியோ",
    aiCoachSubtitle = "லாபம், ஷிப்ட் மற்றும் விரைவு உதவிக்கான ஜெமினி அரட்டை",
    mapsHubSubtitle = "Google Maps வழியாக ஹாட்ஸ்பாட்கள், எரிபொருள்/EV & பழுதுபார்ப்பு",
    musicStudioSubtitle = "லிரியா மூலம் பயண இசை உருவாக்கம்",
    roleGeneralLabel = "பொது உதவியாளர்",
    roleDeepLabel = "ஆழமான லாப ஆய்வாளர்",
    roleInteractiveLabel = "ஷிப்ட் திட்டமிடுபவர்",
    roleFastLabel = "விரைவு உதவியாளர்",
    sendLabel = "அனுப்பு",
    clearChatLabel = "புதிய அரட்டை",
    thinkingLabel = "யோசிக்கிறது...",
    mapsUseGpsLabel = "GPS பயன்படுத்து",
    mapsSearchBtn = "இடங்களை தேடு",
    mapsOpenInMapsLabel = "திற",
    mapsNavigateLabel = "வழிசெலுத்து",
    musicGenerateBtn = "இசை உருவாக்கு",
    musicPlayLabel = "இயக்கு",
    musicPauseLabel = "இடைநிறுத்து",
    retryLabel = "மீண்டும் முயற்சி"
)

private val TeluguAiStrings = EnglishAiStrings.copy(
    navAiCoach = "ఏఐ పార్ట్‌నర్ కోచ్",
    navMapsHub = "గూగుల్ మ్యాప్స్ హబ్",
    navMusicStudio = "రైడ్ మ్యూజిక్ స్టూడియో",
    aiCoachSubtitle = "లాభం, షిఫ్ట్ & త్వరిత సహాయం కోసం జెమిని చాట్",
    mapsHubSubtitle = "Google Maps ద్వారా హాట్‌స్పాట్‌లు, పెట్రోల్/EV & రిపేర్ కేంద్రాలు",
    musicStudioSubtitle = "లిరియాతో రైడ్ & బ్రేక్ మ్యూజిక్",
    roleGeneralLabel = "సాధారణ సహాయకుడు",
    roleDeepLabel = "లోతైన లాభ విశ్లేషకుడు",
    roleInteractiveLabel = "షిఫ్ట్ వ్యూహకర్త",
    roleFastLabel = "త్వరిత సహాయకుడు",
    sendLabel = "పంపు",
    clearChatLabel = "కొత్త చాట్",
    thinkingLabel = "ఆలోచిస్తోంది...",
    mapsUseGpsLabel = "GPS వాడండి",
    mapsSearchBtn = "స్థలాలు వెతకండి",
    mapsOpenInMapsLabel = "తెరువు",
    mapsNavigateLabel = "నావిగేట్",
    musicGenerateBtn = "సంగీతం రూపొందించు",
    musicPlayLabel = "ప్లే",
    musicPauseLabel = "పాజ్",
    retryLabel = "మళ్లీ ప్రయత్నించండి"
)

private val KannadaAiStrings = EnglishAiStrings.copy(
    navAiCoach = "ಎಐ ಪಾರ್ಟ್‌ನರ್ ಕೋಚ್",
    navMapsHub = "ಗೂಗಲ್ ಮ್ಯಾಪ್ಸ್ ಹಬ್",
    navMusicStudio = "ರೈಡ್ ಮ್ಯೂಸಿಕ್ ಸ್ಟುಡಿಯೋ",
    sendLabel = "ಕಳುಹಿಸಿ",
    clearChatLabel = "ಹೊಸ ಚಾಟ್",
    thinkingLabel = "ಯೋಚಿಸುತ್ತಿದೆ...",
    mapsUseGpsLabel = "GPS ಬಳಸಿ",
    mapsSearchBtn = "ಸ್ಥಳ ಹುಡುಕಿ",
    mapsOpenInMapsLabel = "ತೆರೆಯಿರಿ",
    mapsNavigateLabel = "ನ್ಯಾವಿಗೇಟ್",
    musicGenerateBtn = "ಸಂಗೀತ ರಚಿಸಿ",
    musicPlayLabel = "ಪ್ಲೇ",
    musicPauseLabel = "ವಿರಾಮ",
    retryLabel = "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ"
)

private val MalayalamAiStrings = EnglishAiStrings.copy(
    navAiCoach = "എഐ പാർട്ണർ കോച്ച്",
    navMapsHub = "ഗൂഗിൾ മാപ്സ് ഹബ്",
    navMusicStudio = "റൈഡ് മ്യൂസിക് സ്റ്റുഡിയോ",
    sendLabel = "അയയ്ക്കുക",
    clearChatLabel = "പുതിയ ചാറ്റ്",
    thinkingLabel = "ചിന്തിക്കുന്നു...",
    mapsUseGpsLabel = "GPS ഉപയോഗിക്കുക",
    mapsSearchBtn = "സ്ഥലങ്ങൾ തിരയുക",
    mapsOpenInMapsLabel = "തുറക്കുക",
    mapsNavigateLabel = "നാവിഗേറ്റ്",
    musicGenerateBtn = "സംഗീതം സൃഷ്ടിക്കുക",
    musicPlayLabel = "പ്ലേ",
    musicPauseLabel = "താൽക്കാലികമായി നിർത്തുക",
    retryLabel = "വീണ്ടും ശ്രമിക്കുക"
)

private val OdiaAiStrings = EnglishAiStrings.copy(
    navAiCoach = "ଏଆଇ ପାର୍ଟନର କୋଚ୍",
    navMapsHub = "ଗୁଗଲ୍ ମ୍ୟାପ୍ସ ହବ୍",
    navMusicStudio = "ରାଇଡ୍ ମ୍ୟୁଜିକ୍ ଷ୍ଟୁଡିଓ",
    sendLabel = "ପଠାନ୍ତୁ",
    clearChatLabel = "ନୂଆ ଚାଟ୍",
    thinkingLabel = "ଭାବୁଛି...",
    mapsUseGpsLabel = "GPS ବ୍ୟବହାର କରନ୍ତୁ",
    mapsSearchBtn = "ସ୍ଥାନ ଖୋଜନ୍ତୁ",
    mapsOpenInMapsLabel = "ଖୋଲନ୍ତୁ",
    mapsNavigateLabel = "ନେଭିଗେଟ୍",
    musicGenerateBtn = "ସଙ୍ଗୀତ ତିଆରି କରନ୍ତୁ",
    musicPlayLabel = "ଚଲାନ୍ତୁ",
    musicPauseLabel = "ଅଟକାନ୍ତୁ",
    retryLabel = "ପୁଣି ଚେଷ୍ଟା କରନ୍ତୁ"
)

private val AssameseAiStrings = BengaliAiStrings.copy(
    navAiCoach = "এআই পাৰ্টনাৰ কোচ",
    navMapsHub = "গুগল মেপছ হাব",
    navMusicStudio = "ৰাইড মিউজিক ষ্টুডিঅ'",
    sendLabel = "পঠিয়াওক",
    clearChatLabel = "নতুন চেট",
    mapsUseGpsLabel = "GPS ব্যৱহাৰ কৰক",
    mapsSearchBtn = "ঠাই বিচাৰক",
    mapsOpenInMapsLabel = "খোলক",
    musicGenerateBtn = "সংগীত বনাওক",
    musicPlayLabel = "চলাওক",
    retryLabel = "পুনৰ চেষ্টা কৰক"
)

private val NepaliAiStrings = HindiAiStrings.copy(
    navAiCoach = "एआई पार्टनर कोच",
    navMapsHub = "गुगल म्याप्स हब",
    navMusicStudio = "राइड म्युजिक स्टुडियो",
    sendLabel = "पठाउनुहोस्",
    clearChatLabel = "नयाँ च्याट",
    thinkingLabel = "सोच्दै छ...",
    mapsUseGpsLabel = "GPS प्रयोग गर्नुहोस्",
    mapsSearchBtn = "स्थान खोज्नुहोस्",
    mapsOpenInMapsLabel = "खोल्नुहोस्",
    musicGenerateBtn = "संगीत बनाउनुहोस्",
    musicPlayLabel = "बजाउनुहोस्",
    retryLabel = "पुनः प्रयास गर्नुहोस्"
)

private val UrduAiStrings = AiFeatureStrings(
    navAiCoach = "اے آئی پارٹنر کوچ",
    navMapsHub = "گوگل میپس ہب",
    navMusicStudio = "رائیڈ میوزک اسٹوڈیو",
    aiCoachSubtitle = "منافع، شفٹ اور فوری مدد کے لیے ملٹی ٹرن جیمنائی چیٹ",
    mapsHubSubtitle = "Google Maps پر ہاٹ اسپاٹس، پیٹرول/ای وی چارجر اور مرمت کے مراکز",
    musicStudioSubtitle = "لیریا کے ساتھ رائیڈ اور بریک موسیقی",
    roleGeneralLabel = "عمومی معاون",
    roleDeepLabel = "گہرا منافع تجزیہ کار",
    roleInteractiveLabel = "شفٹ حکمت کار",
    roleFastLabel = "فوری مددگار",
    chatInputPlaceholder = "آمدنی، ایندھن، روٹ یا بچت کے بارے میں پوچھیں...",
    sendLabel = "بھیجیں",
    clearChatLabel = "نئی چیٹ",
    thinkingLabel = "سوچ رہا ہے...",
    chatEmptyTitle = "ملٹی ٹرن رائیڈر اے آئی",
    chatEmptySubtitle = "عمومی، گہرا تجزیہ، شفٹ یا تیز ماڈل منتخب کریں۔",
    quickPromptProfit = "میرے منافع اور ایندھن کی کارکردگی کا تجزیہ کریں",
    quickPromptShift = "بلنکٹ اور زوماٹو کے پیک اوقات کا پلان بنائیں",
    quickPromptFuel = "فی کلومیٹر گاڑی کا خرچ کیسے کم کریں؟",
    quickPromptTax = "ای ایم آئی اور بلوں کے لیے ماہانہ کتنی بچت کریں؟",
    mapsSearchPlaceholder = "ہاٹ اسپاٹس، پیٹرول پمپ، ای وی چارجر یا ورکشاپ تلاش کریں...",
    mapsUseGpsLabel = "GPS استعمال کریں",
    mapsSearchBtn = "مقامات تلاش کریں",
    mapsChipHotspots = "آرڈر ہاٹ اسپاٹس",
    mapsChipFuelOrEv = "پیٹرول / ای وی چارجر",
    mapsChipRepair = "بائیک اور ای وی مرمت",
    mapsChipRestStop = "چائے اور آرام گاہ",
    mapsPlacesFoundLabel = "تصدیق شدہ مقامات",
    mapsOpenInMapsLabel = "کھولیں",
    mapsNavigateLabel = "نیویگیٹ",
    mapsCityLabel = "فعال علاقہ",
    mapsEmptyTitle = "رائیڈر مقامات تلاش کریں",
    mapsEmptySubtitle = "اپنے شہر یا GPS کے قریب مقامات کے لیے زمرہ منتخب کریں۔",
    musicClipModeLabel = "30 سیکنڈ کلپ",
    musicFullModeLabel = "مکمل ٹریک",
    musicPromptLabel = "اپنی رائیڈ کا موڈ لکھیں",
    musicPromptPlaceholder = "مثلاً: شام کی ڈیلیوری کے لیے ہلکی لو-فائی بیٹ",
    musicGenerateBtn = "موسیقی بنائیں",
    musicGeneratingLabel = "آپ کا رائیڈ ٹریک بن رہا ہے...",
    musicPlayLabel = "چلائیں",
    musicPauseLabel = "روکیں",
    musicReplayLabel = "دوبارہ",
    musicGeneratedTracksLabel = "آپ کے رائیڈ ٹریکس",
    musicEmptyTitle = "حسبِ منشا رائیڈ ساؤنڈ ٹریک",
    musicEmptySubtitle = "30 سیکنڈ کلپ یا مکمل ٹریک بنانے کے لیے پری سیٹ یا پرامپٹ لکھیں۔",
    musicPresetMonsoon = "مانسون لو-فائی",
    musicPresetPeak = "پیک آور بوسٹ",
    musicPresetMorning = "صبح کی تازگی",
    musicPresetChai = "چائے بریک اکوسٹک",
    retryLabel = "دوبارہ کوشش کریں"
)
